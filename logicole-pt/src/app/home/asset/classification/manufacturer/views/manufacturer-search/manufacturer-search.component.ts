import {Component, ElementRef, Injectable, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {ManufacturerSearch} from '../../models/manufacturer-search.model';
import {ManufacturerSearchService} from '../../services/manufacturer-search.service';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {SidePanelService} from '../../../../../../services/side-panel.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {ManufacturerDetail} from '../../models/manufacturer-detail.model';
import {ManufacturerStatusFilterComponent} from '../../components/manufacturer-status-filter/manufacturer-status-filter.component';
import {ManufacturerViewFilterComponent} from '../../components/manufacturer-view-filter/manufacturer-view-filter.component';
import {ManufacturerPaginationService} from '../../services/manufacturer-pagination.service';
import {
  LcDataWrapperComponent,
  LcDataWrapperSettings,
  LcHeaderButton,
  LcSearchFiltersComponent,
  LcStatusFilterComponent
} from '@lc-common-components';
import {AssetClassificationService} from '../../../services/asset-classification.service';
import {FacetConfigurationAndOptions} from '../../../../../../models/facet-configuration-and-options.model';
import {SearchUtilityService} from '../../../../../../services/search-utility.service';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {AssetClassificationApiService} from '../../../services/asset-classification-api.service';
import {SearchInput} from '../../../../../../models/search-input.model';
import {SearchFilter} from '../../../../../../models/search-filter.model';
import {SearchCriterion} from '../../../../../../models/search-criterion.model';
import {UtilService} from '../../../../../../services/util.service';
import {AssetManagementBulkUpdateService} from '../../../../asset-management/services/asset-management-bulk-update.service';
import {LcDateRangeFilterComponent} from '../../../../../../common-components/lc-search/lc-date-range-filter/lc-date-range-filter.component';


@Component({
  selector: 'lc-manufacturer-search',
  templateUrl: './manufacturer-search.component.html',
})

@Injectable()
export class ManufacturerSearchComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private maxRecordCount: number = 500;
  private totalRecordCount: number;

  public isAllSelected: boolean;
  public isMultiSelectEnabled: boolean;
  public isSearchLoading: boolean = false;
  public searchButtonClicked: boolean;
  public searchOptionsCollapsed: boolean = false;

  public maxRecordInfoMessage: string = 'Too many items have been found, please refine your search';
  public searchInput: string = '';

  public lastRevisionDateFilter: SearchCriterion;

  public manufacturerSearchResultsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Revised By',
        aggregationIdentifier: 'lastRevisionBy',
        elasticSearchFieldName: 'lastRevisionBy',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Manufacturer Name',
        aggregationIdentifier: 'manufacturerName',
        elasticSearchFieldName: 'manufacturerName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Manufacturer Code',
        aggregationIdentifier: 'manufacturerCode',
        elasticSearchFieldName: 'manufacturerCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  private cancelMultiSelectHeaderButton: LcHeaderButton = {
    actionId: 'cancelMultiSelect',
    text: 'Cancel',
    icon: 'fas fa-times'
  };

  private multiSelectHeaderButton: LcHeaderButton = {
    actionId: 'multiSelect',
    text: '',
    icon: 'fas fa-tasks',
    tooltipSettings: {
      text: 'Show/Hide Multi-Select',
      placement: 'right',
      ariaLabel: 'Show or Hide Multi-Select'
    }
  };

  private viewSelectedHeaderButton: LcHeaderButton = {
    text: 'View Selected',
    actionId: 'viewSelected',
    icon: 'fas fa-eye'
  };

  @ViewChild('manufacturerSearchResultsWrapper', {static: false})
  public manufacturerSearchResultsWrapperComponent: LcDataWrapperComponent;
  public manufacturerSearchResultsWrapperSettings: LcDataWrapperSettings = {
    id: 'manufacturerSearchResultsWrapper',
    title: 'Manufacturer search results',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 25},
    dataFields: [
      {name: 'manufacturerName', label: 'Manufacturer Name', sortable: true, filterable: true, exportable: true},
      {name: 'manufacturerCode', label: 'Manufacturer Code', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true},
      {name: 'updatedDateTime', label: 'Revised By Date', sortable: true, filterable: true, exportable: true},
      {name: 'updatedBy', label: 'Revised By', sortable: true, filterable: true, exportable: true},
      {name: 'isActive', label: 'Active', sortable: true, filterable: true, exportable: true}
    ],
    headerButtons: [],
    exportSettings: {
      columns: [
        {header: 'Manufacturer Name', fieldName: 'manufacturerName'},
        {header: 'Manufacturer Code', fieldName: 'manufacturerCode'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'},
        {header: 'Revised By Date', fieldName: 'updatedDateTimeFormatForCsv'},
        {header: 'Revised By', fieldName: 'updatedBy'},
        {header: 'Active', fieldName: 'isActive', dataType: 'boolean'}
      ],
      generateHeaders: true,
      fileName: 'manufacturerRecordsSearchResults',
      exportAsExcelCsv: false,
    },
  };

  @Input() public currentManufacturerDetail: ManufacturerDetail;

  @ViewChild(ManufacturerStatusFilterComponent) public manufacturerStatusFilterComponent: ManufacturerStatusFilterComponent;
  @ViewChild(ManufacturerViewFilterComponent) public manufacturerViewFilterComponent: ManufacturerViewFilterComponent;
  @ViewChild(LcSearchFiltersComponent) public lcSearchFiltersComponent: LcSearchFiltersComponent;
  @ViewChild(LcDataWrapperComponent) public dataWrapperComponent: LcDataWrapperComponent;
  @ViewChild(LcStatusFilterComponent) public lcStatusFilterComponent: LcStatusFilterComponent;
  @ViewChild('endDateFilter') public endDateFilter: LcDateRangeFilterComponent;
  @ViewChild('manufacturerTable') public manufacturerTable: ElementRef<HTMLTableElement>;

  public createElement: string = ElementConstants.ASSET_MANUFACTURER_CREATE;

  constructor(private logger: LoggerService,
              private manufacturerSearchService: ManufacturerSearchService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public assetClassificationService: AssetClassificationService,
              public assetClassificationApiService: AssetClassificationApiService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService,
              public manufacturerPaginationService: ManufacturerPaginationService,
              public searchUtilityService: SearchUtilityService,
              public sidePanelService: SidePanelService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.clearSearchInput();
    this.addMultiSelectActionButtons();
    this.subscribeToManufacturerUpdate();
    this.assetClassificationService.checkManufacturerEditPermission();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private subscribeToManufacturerUpdate(): void {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.manufacturerSearchService.refreshManufacturerSearch$,
      this.aggregateSearchManufacturer.bind(this));
  }

  public clearSearchInput(): void {
    this.assetClassificationService.manufacturerSearchInput = new SearchInput();
    this.assetClassificationService.manufacturerSearchInput.searchText = '';
    if (this.dataWrapperComponent) {
      this.dataWrapperComponent.populateDataList([]);
    }
    this.resetSearchFilters();
  }

  public createNewManufacturer() {
    this.navigationService.navigateToState(RouteConstants.EQUIPMENT_MANUFACTURER_NEW);
  }

  public dataDisplayUpdated(data: any): void {
    this.assetClassificationService.manufacturerSearchRecords = data.length ? data : [];
  }

  public executeSearch(search?: string) {
    if (search) {
      this.assetClassificationService.manufacturerSearchInput.searchText = search.trim();
    } else {
      this.assetClassificationService.manufacturerSearchInput.searchText = '';
    }

    if (this.assetClassificationService.manufacturerSearchInput.searchText && this.assetClassificationService.manufacturerSearchInput.searchText.length >= 3) {
      this.assetClassificationService.manufacturerSearchInput.searchText = search;
      this.searchButtonClicked = true;
      this.resetSearchFilters();
      this.aggregateSearchManufacturer();
    } else {
      this.notificationService.warningMsg('Search criteria must be at least 3 characters');
    }
  }

  public onHeaderButtonClick(actionId: string): void {
    if (actionId === 'multiSelect') {
      this.onMultiSelect();
    } else if (actionId === 'cancelMultiSelect') {
      this.onCancelMultiSelect();
    } else if (actionId === 'viewSelected') {
      this.onClickViewSelected();
    }
  }

  public onLastRevisionDateRangeChange(dateFilter: SearchCriterion): void {
    this.lastRevisionDateFilter = dateFilter;
    this.executeSearch(this.assetClassificationService.manufacturerSearchInput.searchText);
  }

  public onSelectAllSwitchClick(): void {
    this.assetClassificationService.allManufacturerSearchRecords.forEach(manufacturer => manufacturer['selected'] = this.isAllSelected);
  }

  public resetSearchFilters(): void {
    if (this.lcSearchFiltersComponent) {
      this.lcSearchFiltersComponent.reset();
    }
  }

  public searchFacetsUpdated(): void {
    this.aggregateSearchManufacturer();
  }

  public showMaxRecordInfoMessage(): boolean {
    return this.totalRecordCount > this.maxRecordCount;
  }

  public togglePanel(): void {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  public trackByRecordId(index: number, record: ManufacturerSearch) {
    return record.id;
  }

  public viewRecord(record: ManufacturerSearch) {
    this.assetManagementBulkUpdateService.selectedManufacturers = [];
    const manufacturerParams: Array<any> = [];
    const manufacturerParam = {
      id: record.id,
    };
    manufacturerParams.push(manufacturerParam);
    this.manufacturerPaginationService.setManufacturerParams(manufacturerParams);
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.EQUIPMENT_MANUFACTURER_DETAILS, {
      'id': record.id,
    });
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    this.manufacturerSearchResultsWrapperSettings.headerButtons.push(lcHeaderButton);
  }

  private addMultiSelectActionButtons(){
    if (this.isMultiSelectEnabled) {
      this.addHeaderButton((this.viewSelectedHeaderButton));
      this.addHeaderButton(this.cancelMultiSelectHeaderButton);
      this.removeHeaderButton(this.multiSelectHeaderButton);
    } else {
      this.addHeaderButton(this.multiSelectHeaderButton);
    }
  }

  private aggregateSearchManufacturer(): void {
    this.assetClassificationService.displayedManufacturerSearchResults = [];
    this.assetClassificationService.manufacturerSearchInput.searchText =
      (this.assetClassificationService.manufacturerSearchInput.searchText || '').trim();

    if (!this.assetClassificationService.manufacturerSearchInput.searchText
      || this.assetClassificationService.manufacturerSearchInput.searchText.length < 3) {
      this.searchButtonClicked = false;
      return;
    }

    this.isSearchLoading = true;
    this.assetClassificationService.manufacturerSearchInput.searchCriteria = this.utilService.deepCopy(this.buildSearchCriteria());
    this.assetClassificationApiService.aggregateSearchManufacturer(
      this.assetClassificationService.manufacturerSearchInput).pipe(takeUntil(this.destroy$), finalize(() => {
      this.isSearchLoading = false;
    }))
      .subscribe(records => {
        this.parseSummaryManufacturerResults(records.results);
        if (records.aggregations) {
          this.updateSearchFilters(records.aggregations);
        }
      });
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

    if (this.lcStatusFilterComponent.isFilterRequired()) {
      searchCriteria.push(this.lcStatusFilterComponent.buildFilter());
    }

    if (this.lastRevisionDateFilter) {
      searchCriteria.push(this.lastRevisionDateFilter);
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

  private onCancelMultiSelect(): void {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
    this.unSelectAll();
    this.removeActionHeaderButtons();
  }

  private onClickViewSelected() {
    this.assetManagementBulkUpdateService.selectedManufacturers = this.manufacturerSearchResultsWrapperComponent.workingDataList.filter(manufacturer => manufacturer['selected']);
    if (this.assetManagementBulkUpdateService.selectedManufacturers.length > 0) {
      const position = this.manufacturerSearchService.currentManufacturerPosition = 0;
      this.manufacturerSearchService.gotoManufacturerDetails(this.assetManagementBulkUpdateService.selectedManufacturers[position].id);
    } else {
      this.notificationService.errorMsg('At least one Equipment Record must be selected.');
    }
  }

  private onMultiSelect(): void {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
    this.addMultiSelectActionButtons();
  }

  private parseSummaryManufacturerResults(results): void {
    if (results) {
      this.processManufacturerSearchResults(results);
    } else {
      this.logger.warn('Manufacturer Records - Warning: No data returned');
    }
  }

  private processManufacturerSearchResults(results: any): void {
    this.assetClassificationService.manufacturerSearchRecords = [];
    this.assetClassificationService.allManufacturerSearchRecords = [];

    if (results && results.length) {
      this.totalRecordCount = results.length;
      if (this.totalRecordCount > this.maxRecordCount) {
        this.maxRecordInfoMessage = `${this.totalRecordCount} items found. Only ${this.maxRecordCount} items have been returned. Please refine your search.`;
        this.notificationService.infoMsg(this.maxRecordInfoMessage);
      }
    }

    const manufacturerSearchResults = results;
    for (let i = 0; i < manufacturerSearchResults.length; i++) {
      let manufacturerSearch: ManufacturerSearch = new ManufacturerSearch();
      manufacturerSearch = manufacturerSearchResults[i];

      manufacturerSearch.updatedDateTimeFormatForCsv = !this.utilService.isNullOrEmpty(manufacturerSearch.updatedDateTime)
        ? new Date(manufacturerSearch.updatedDateTime).toString() : null;

      this.assetClassificationService.manufacturerSearchRecords.push(manufacturerSearch);
      this.assetClassificationService.allManufacturerSearchRecords.push(manufacturerSearch);
    }

    if (this.dataWrapperComponent) {
      this.dataWrapperComponent.populateDataList(this.assetClassificationService.manufacturerSearchRecords);
    }
  }

  private removeActionHeaderButtons(){
    this.removeHeaderButton((this.viewSelectedHeaderButton));
    this.removeHeaderButton(this.cancelMultiSelectHeaderButton);
    this.addHeaderButton(this.multiSelectHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.manufacturerSearchResultsWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private unSelectAll(): void {
    this.isAllSelected = false;
    this.assetClassificationService.allManufacturerSearchRecords.forEach(manufacturer => manufacturer['selected'] = false);
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.lcSearchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
    this.isAllSelected = false;
  }
}
