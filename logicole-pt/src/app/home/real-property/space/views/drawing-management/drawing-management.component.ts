import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcSearchFiltersComponent} from '@lc-common-components';
import {DrawingService} from '../../../services/drawing.service';
import {InstallationSiteApiService} from 'app/home/real-property/services/installation-site-api.service';
import {FacilityApiService} from 'app/home/real-property/services/facility-api.service';
import {FileManagerService} from 'app/services/file-manager.service';
import {UtilService} from 'app/services/util.service';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {takeUntil} from 'rxjs/operators';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {SearchFilter} from '../../../../../models/search-filter.model';
import {Subject} from 'rxjs';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {DrawingSummary} from '../../models/drawing-summary.model';
import {SearchInput} from '../../../../../models/search-input.model';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {SearchResult} from '../../../../../models/search-result.model';
import {FloorPlanApiService} from '../../../../../services/floor-plan-api.service';
import {DrawingManagementTableComponent} from '../drawing-details/components/drawing-management-table/drawing-management-table.component';
import {NotificationService} from '../../../../../services/core';
import {SearchLength} from '../../../constants/search-length.constants';

@Component({
  selector: 'lc-drawing-management',
  templateUrl: './drawing-management.component.html'
})
export class DrawingManagementComponent implements OnInit, OnDestroy {

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  @ViewChild('drawingManagementTableComponent')
  public drawingManagementTableComponent: DrawingManagementTableComponent;

  public isLoading = false;
  public allDrawingSummaries: Array<DrawingSummary> = [];

  public searchText: string = '';
  public searchButtonClicked: boolean = false;
  public maxRecordInfoMessage: string = '';

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Site Name',
        aggregationIdentifier: 'siteName',
        elasticSearchFieldName: 'siteName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility Name',
        aggregationIdentifier: 'facilityName',
        elasticSearchFieldName: 'facilityName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Floor Number',
        aggregationIdentifier: 'floorNumber',
        elasticSearchFieldName: 'floorNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private drawingService: DrawingService,
              private facilityApiService: FacilityApiService,
              private fileManagerService: FileManagerService,
              private floorPlanApiService: FloorPlanApiService,
              private installationSiteApiService: InstallationSiteApiService,
              private searchUtilityService: SearchUtilityService,
              public sidePanelService: SidePanelService,
              private utilService: UtilService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.subscribeToRefresh();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public clearSearchInput(): void {
    this.searchButtonClicked = false;
    this.searchText = '';
    this.resetSearchFilters();
  }

  public executeSearch(search: string): void {
    if (search) {
      this.searchText = search;
    } else {
      this.searchText = '';
    }

    if (this.searchText && this.searchText.trim().length >= SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM) {
      this.searchButtonClicked = true;
      this.resetSearchFilters();
      this.getDrawingSummarySearchResultsAndAggregations();
    } else {
      this.notificationService.warningMsg('Search criteria must be at least ' + SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM.toString() + ' characters');
    }

  }

  public getDrawingSummarySearchResultsAndAggregations(): void {
    this.isLoading = true;
    this.allDrawingSummaries = [];

    const searchInput = new SearchInput();
    searchInput.searchText = this.searchText;
    searchInput.searchCriteria = this.buildSearchCriteria();

    this.floorPlanApiService.getDrawingSummarySearchResultsAndAggregations(searchInput)
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
          this.processSearchResponse(response);
        }
      );
  }

  public resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  private buildSearchCriteria(): SearchCriterion[] {
    const searchCriteria: SearchCriterion[] = [];

    // get the array of search filters that is output from lc-search-filters common component
    const lcSearchFilters = this.getLcSearchFilters();
    // convert the filters from lc-search-filters format to the new PT/BT request API format
    const convertedFilters = this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters);
    convertedFilters.forEach(convertedFilter => searchCriteria.push(convertedFilter));

    // this.logger.debug(`buildSearchCriteria() returned searchCriteria: ${JSON.stringify(searchCriteria)}`);
    return searchCriteria;
  }

  private getLcSearchFilters(): Array<SearchFilter> {
    const searchFilters = [];

    // retrieve the category and facet filters from the lc-search-filters common component
    const filters = this.searchFiltersComponent.buildFilters();
    filters.forEach(filter => searchFilters.push(filter));

    return searchFilters;
  }

  private processSearchResponse(response: SearchResult<DrawingSummary>) {
    const drawingSummaries: Array<DrawingSummary> = response.results;

    this.allDrawingSummaries = [];
    for (let i = 0; i < drawingSummaries.length; i++) {
      if (drawingSummaries[i] && drawingSummaries[i].drawing && drawingSummaries[i].drawing.fileRef && drawingSummaries[i].drawing.fileRef.fileSize) {
        drawingSummaries[i].fileSizeStr = this.fileManagerService.formatBytes(drawingSummaries[i].drawing.fileRef.fileSize);
      }
      this.allDrawingSummaries.push(new DrawingSummary(drawingSummaries[i]));
    }
    this.drawingManagementTableComponent.isAllSelected = false;
    this.drawingManagementTableComponent.populateDataList();

    this.evaluateRecordLimits(response.total, response.limit);

    if (response.aggregations) {
      this.updateSearchFilters(response.aggregations);
    }
    this.isLoading = false;
  }

  private evaluateRecordLimits(total: number, limit: number): void {
    if (total && limit && total > limit) {
      this.maxRecordInfoMessage = `${total} items found. Only ${limit} items have been returned. Please refine your search.`;
      this.notificationService.infoMsg(this.maxRecordInfoMessage);
    } else {
      this.maxRecordInfoMessage = '';
    }
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.drawingService.refreshDrawingManagement$,
      this.getDrawingSummarySearchResultsAndAggregations.bind(this)
    );
  }
}
