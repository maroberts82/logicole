import {Component, OnDestroy, OnInit, Renderer2, ViewChild} from '@angular/core';
import {LcSearchFiltersComponent} from '@lc-common-components';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {takeUntil} from 'rxjs/operators';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {SearchFilter} from '../../../../../models/search-filter.model';
import {Subject} from 'rxjs';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SearchInput} from '../../../../../models/search-input.model';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {COBieApiService} from '../../../services/cobie-api.service';
import {FileManagerService} from '../../../../../services/file-manager.service';
import {COBieImportComponent} from '../../components/cobie-import/cobie-import.component';
import {COBieExportComponent} from '../../components/cobie-export/cobie-export.component';
import {NotificationService} from '../../../../../services/core';
import {SearchLength} from '../../../constants/search-length.constants';
import {COBieFileImport} from '../../models/cobie-file-import.model';
import {COBieFileExport} from '../../models/cobie-file-export.model';
import {WindowService} from '../../../../../services/window.service';

@Component({
  selector: 'lc-cobie-administration',
  templateUrl: './cobie-administration.component.html'
})
export class COBieAdministrationComponent implements OnInit, OnDestroy {

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  @ViewChild('cobieImportWrapper')
  public cobieImportWrapperComponent: COBieImportComponent;

  @ViewChild('cobieExportWrapper')
  public cobieExportWrapperComponent: COBieExportComponent;

  public isImportLoading: boolean = false;
  public isExportLoading: boolean = false;

  public searchText: string = '';
  public searchButtonClicked: boolean = false;

  public maxRecordInfoMessageImport: string = '';
  public maxRecordInfoMessageExport: string = '';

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
    }
  ];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private cobieApiService: COBieApiService,
              private fileManagerService: FileManagerService,
              private notificationService: NotificationService,
              private searchUtilityService: SearchUtilityService,
              public sidePanelService: SidePanelService,
              private windowService: WindowService,
              private renderer: Renderer2) {
  }

  public ngOnInit() {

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
      this.resetSearchFilters();
      this.getSearchResults();
    } else {
      this.notificationService.warningMsg('Search criteria must be at least ' + SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM.toString() + ' characters');
    }

  }

  public getSearchResults(): void {
    this.getCOBieFileImportSearchResults();
    this.getCOBieFileExportSearchResults();
  }

  public getCOBieFileImportSearchResults(): void {
    this.isImportLoading = true;

    const searchInput = new SearchInput();
    searchInput.searchText = this.searchText;
    searchInput.searchCriteria = this.buildSearchCriteria();

    this.cobieApiService.getCOBieFileImportSearchResults(searchInput)
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
        const results: Array<COBieFileImport> = response.results;
        for (let i = 0; i < results.length; i++) {
          if (results[i] && results[i].fileRef && results[i].fileRef.fileSize) {
            results[i].fileSizeStr = this.fileManagerService.formatBytes(results[i].fileRef.fileSize);
          }
        }

        this.cobieImportWrapperComponent.populateDataList(results);

        this.maxRecordInfoMessageImport = this.evaluateRecordLimits(response.total, response.limit, 'import');

        if (response.aggregations) {
          this.updateSearchFilters(response.aggregations);
        }
        this.isImportLoading = false;
      });
  }

  public getCOBieFileExportSearchResults(): void {
    this.isExportLoading = true;

    const searchInput = new SearchInput();
    searchInput.searchText = this.searchText;
    searchInput.searchCriteria = this.buildSearchCriteria();

    this.cobieApiService.getCOBieFileExportSearchResults(searchInput)
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
        const results: Array<COBieFileExport> = response.results;
        for (let i = 0; i < results.length; i++) {
          if (results[i] && results[i].fileRef && results[i].fileRef.fileSize) {
            results[i].fileSizeStr = this.fileManagerService.formatBytes(results[i].fileRef.fileSize);
          }
        }

        this.cobieExportWrapperComponent.populateDataList(results);

        this.maxRecordInfoMessageExport = this.evaluateRecordLimits(response.total, response.limit, 'export');

        if (response.aggregations) {
          this.updateSearchFilters(response.aggregations);
        }
        this.isExportLoading = false;
      });
  }

  private evaluateRecordLimits(total: number, limit: number, itemType: string): string {
    let message: string = '';
    if (total && limit && total > limit) {
      message = `${total} ${itemType} items found. Only ${limit} items have been returned. Please refine your search.`;
      this.notificationService.infoMsg(message);
    }
    return message;
  }

  public resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  public selectTab(paneName: string) {
    setTimeout(() => {
      this.renderer.selectRootElement('#' + paneName, true).focus();
      this.windowService.scrollToTop();
    }, 100);
    this.windowService.scrollToTop();
  }

  private buildSearchCriteria(): SearchCriterion[] {
    const searchCriteria: SearchCriterion[] = [];

    // get the array of search filters that is output from lc-search-filters common component
    const lcSearchFilters = this.getLcSearchFilters();

    // convert the filters from lc-search-filters format to the new PT/BT request API format
    const convertedFilters = this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters);
    convertedFilters.forEach(convertedFilter => searchCriteria.push(convertedFilter));

    return searchCriteria;
  }

  private getLcSearchFilters(): Array<SearchFilter> {
    const searchFilters = [];

    // retrieve the category and facet filters from the lc-search-filters common component
    const filters = this.searchFiltersComponent.buildFilters();
    filters.forEach(filter => searchFilters.push(filter));

    return searchFilters;
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticSearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticSearch, 0);
  }
}
