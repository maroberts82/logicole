import {Component, ElementRef, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {ModalityApiService} from '../../services/modality-api.service';
import {ModalityService} from '../../services/modality.service';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {ElementModalityConstants} from '../../constants/element-modality.constants';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ModalitySearch} from '../../models/modality-search.model';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {
  LcDataWrapperComponent,
  LcDataWrapperSettings,
  LcSearchFiltersComponent,
  LcStatusFilterComponent
} from '@lc-common-components';
import {SearchInput} from '../../../../../models/search-input.model';
import {ModalityPaginationService} from '../../services/modality-pagination.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {UtilService} from '../../../../../services/util.service';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {SearchFilter} from '../../../../../models/search-filter.model';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {RouteModalityConstants} from '../../constants/route-modality.constants';

@Component({
  selector: 'lc-modality-management',
  templateUrl: './modality-management.component.html',
  styleUrls: []
})
export class ModalityManagementComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private maxRecordCount: number = 500;
  private totalRecordCount: number;

  public isAllSelected: boolean;
  public isMultiSelectEnabled: boolean;
  public isSearchLoading: boolean = false;
  public recordsLoading: boolean = false;
  public searchButtonClicked: boolean;
  public searchOptionsCollapsed: boolean = false;

  public modalitySearchResultsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  public maxRecordInfoMessage: string = 'Too many items have been found, please refine your search';
  public createElement: string = ElementModalityConstants.MODALITY_CREATE;
  public searchInput: string = '';

  public revisedByDateFilter: SearchCriterion;


  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Name',
        aggregationIdentifier: 'name',
        elasticSearchFieldName: 'name',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  @ViewChild('modalitySearchResultsWrapper', {static: false})
  public modalitySearchResultsWrapperComponent: LcDataWrapperComponent;
  public modalitySearchResultsWrapperSettings: LcDataWrapperSettings = {
    id: 'modalitySearchResultsWrapper',
    title: 'Modality Search Results',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 25},
    headerButtons: [],
    dataFields: [
      {name: 'name', label: 'Modality', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true},
      {name: 'revisedByDate', label: 'Revised By Date', sortable: true, filterable: true, exportable: true},
      {name: 'revisedBy', label: 'Revised By', sortable: true, filterable: true, exportable: true},
      {name: 'isActive', label: 'Active', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Modality', fieldName: 'name'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'},
        {header: 'Revised By Date', fieldName: 'revisedByDateFormatForCsv'},
        {header: 'Revised By', fieldName: 'revisedBy'},
        {header: 'Active', fieldName: 'activeStatusText'},
      ],
      generateHeaders: true,
      fileName: 'ModalityRecordsSearchResults',
      exportAsExcelCsv: true,
    },
  };

  @ViewChild(LcDataWrapperComponent, {static: true}) public dataWrapperComponent: LcDataWrapperComponent;
  @ViewChild(LcSearchFiltersComponent, { static: true }) public lcSearchFiltersComponent: LcSearchFiltersComponent;
  @ViewChild(LcStatusFilterComponent, {static: true}) public lcStatusFilterComponent: LcStatusFilterComponent;
  @ViewChild('modalityTable', { static: true })  public modalityTable: ElementRef<HTMLTableElement>;

  constructor(public modalityApiService: ModalityApiService,
              public modalityPaginationService: ModalityPaginationService,
              public modalityService: ModalityService,
              public searchUtilityService: SearchUtilityService,
              public sidePanelService: SidePanelService,
              private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService) { }

  public ngOnInit(): void {
    this.clearSearchInput();
    this.subscribeToModalityAfterUpdate();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public subscribeToModalityAfterUpdate() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.modalityService.refreshModalitySearch$,
      this.aggregateSearchModality.bind(this));
  }

  public clearSearchInput(): void {
    this.modalityService.modalitySearchInput = new SearchInput();
    this.modalityService.modalitySearchInput.searchText = '';

    if (this.dataWrapperComponent) {
      this.dataWrapperComponent.populateDataList([]);
    }
    this.resetSearchFilters();
  }

  public createNewModality() {
    this.navigationService.navigateToState(RouteModalityConstants.NEW_MODALITY);
  }

  public executeSearch(search?: string) {
    if (search) {
      this.modalityService.modalitySearchInput.searchText = search.trim();
    } else {
      this.modalityService.modalitySearchInput.searchText = '';
    }

    if (this.modalityService.modalitySearchInput.searchText && this.modalityService.modalitySearchInput.searchText.length >= 3) {
      this.modalityService.modalitySearchInput.searchText = search;
      this.searchButtonClicked = true;
      this.resetSearchFilters();
      this.aggregateSearchModality();
    } else {
      this.notificationService.warningMsg('Search criteria must be at least 3 characters');
    }
  }

  public onRevisedByDateRangeChange(dateFilter: SearchCriterion): void {
    this.revisedByDateFilter = dateFilter;
    this.executeSearch(this.modalityService.modalitySearchInput.searchText);
  }

  public resetSearchFilters(): void {
    if (this.lcSearchFiltersComponent) {
      this.lcSearchFiltersComponent.reset();
    }
  }

  public searchFacetsUpdated(): void {
    this.aggregateSearchModality();
  }

  public showMaxRecordInfoMessage(): boolean {
    return this.totalRecordCount > this.maxRecordCount;
  }

  public togglePanel(): void {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  public trackByRecordId(index: number, record: ModalitySearch) {
    return record.id;
  }

  public viewRecord(record: ModalitySearch) {
    const modalityParams: Array<any> = [];
    const modalityParam = {
      id: record.id,
      modalityName: record.name,
    };

    modalityParams.push(modalityParam);
    this.modalityPaginationService.setModalityParams(modalityParams);
    this.navigationService.navigateToStateWithDataParameters(RouteModalityConstants.MODALITY_DETAILS, {
      'id': record.id,
    });
  }

  private aggregateSearchModality(): void {
    this.modalityService.displayedModalitySearchResults = [];
    this.modalityService.modalitySearchInput.searchText = (this.modalityService.modalitySearchInput.searchText || '').trim();

    if (!this.modalityService.modalitySearchInput.searchText || this.modalityService.modalitySearchInput.searchText.length < 3) {
      this.searchButtonClicked = false;
      return;
    }

    this.isSearchLoading = true;
    this.modalityService.modalitySearchInput.searchCriteria = this.utilService.deepCopy(this.buildSearchCriteria());
    const parsedSearchInputSearchText = new SearchInput(this.modalityService.modalitySearchInput);
    parsedSearchInputSearchText.searchText = parsedSearchInputSearchText.searchText.replace(/-/i, ' ');

    this.modalityApiService.aggregateSearchModality(
      parsedSearchInputSearchText).pipe(takeUntil(this.destroy$), finalize(() => {
      this.isSearchLoading = false;
    }))
      .subscribe(modalities => {
        this.parseSummaryModalityResults(modalities.results);
        if (modalities.aggregations) {
          this.updateSearchFilters(modalities.aggregations);
        }
      });
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

    if (this.lcStatusFilterComponent.isFilterRequired()) {
      searchCriteria.push(this.lcStatusFilterComponent.buildFilter());
    }

    if (this.revisedByDateFilter) {
      searchCriteria.push(this.revisedByDateFilter);
    }

    const lcSearchFilters = this.getLcSearchFilters();
    const convertedFilters = this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters);
    convertedFilters.forEach(convertedFilter => searchCriteria.push(convertedFilter));

    return searchCriteria;
  }

  private getLcSearchFilters(): Array<SearchFilter> {
    const searchFilters = [];
    const filters = this.lcSearchFiltersComponent.buildFilters();
    filters.forEach(filter => searchFilters.push(filter));

    return searchFilters;
  }

  private parseSummaryModalityResults(results): void {
    if (results) {
      this.processModalitySearchResults(results);
    } else {
      this.logger.warn('Modality Records - Warning: No data returned');
    }
  }

  private processModalitySearchResults(results: any): void {
    this.modalityService.modalitySearchRecords = [];
    this.modalityService.allModalitySearchRecords = [];

    if (results && results.length) {
      this.totalRecordCount = results.length;
      if (this.totalRecordCount > this.maxRecordCount) {
        this.maxRecordInfoMessage = `${this.totalRecordCount} items found. Only ${this.maxRecordCount} items have been returned. Please refine your search.`;
        this.notificationService.infoMsg(this.maxRecordInfoMessage);
      }
    }

    const modalitySearchResults = results;

    for (let i = 0; i < modalitySearchResults.length; i++) {
      let modalitySearch: ModalitySearch = new ModalitySearch();
      modalitySearch = modalitySearchResults[i];

      modalitySearch.activeStatusText = (modalitySearch.isActive !== false) ? 'Active' : 'Inactive';

      modalitySearch.revisedByDateFormatForCsv = !this.utilService.isNullOrEmpty(modalitySearch.revisedByDate)
        ? new Date(modalitySearch.revisedByDate).toString() : null;


      this.modalityService.modalitySearchRecords.push(modalitySearch);
      this.modalityService.allModalitySearchRecords.push(modalitySearch);
    }

    this.dataWrapperComponent.populateDataList(this.modalityService.modalitySearchRecords);
  }

  private updateSearchFilters(aggregations) {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.lcSearchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
    this.isAllSelected = false;
  }
}
