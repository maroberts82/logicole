import {Component, ElementRef, Injectable, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {NomenclatureSearch} from '../../models/nomenclature-search.model';
import {NomenclatureSearchService} from '../../services/nomenclature-search.service';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {NomenclatureDetail} from '../../models/nomenclature-detail.model';
import {NomenclaturePaginationService} from '../../services/nomenclature-pagination.service';
import {
  LcDataWrapperComponent,
  LcDataWrapperSettings,
  LcHeaderButton,
  LcSearchFiltersComponent,
  LcStatusFilterComponent,
  LcYesNoFilterComponent
} from '@lc-common-components';
import {SidePanelService} from '../../../../../../services/side-panel.service';
import {NomenclatureViewFilterComponent} from '../../components/nomenclature-view-filter/nomenclature-view-filter.component';
import {NomenclatureStatusFilterComponent} from '../../components/nomenclature-status-filter/nomenclature-status-filter.component';
import {AssetClassificationService} from '../../../services/asset-classification.service';
import {SearchCriterion} from '../../../../../../models/search-criterion.model';
import {SearchUtilityService} from '../../../../../../services/search-utility.service';
import {SearchFilter} from '../../../../../../models/search-filter.model';
import {AssetClassificationApiService} from '../../../services/asset-classification-api.service';
import {SearchInput} from '../../../../../../models/search-input.model';
import {FacetConfigurationAndOptions} from '../../../../../../models/facet-configuration-and-options.model';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../../services/util.service';
import {AssetManagementBulkUpdateService} from '../../../../asset-management/services/asset-management-bulk-update.service';

@Component({
  selector: 'lc-nomenclature-search',
  templateUrl: './nomenclature-search.component.html',
})

@Injectable()

export class NomenclatureSearchComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private maxRecordCount: number = 500;
  private totalRecordCount: number;

  public isAllSelected: boolean;
  public isMultiSelectEnabled: boolean;
  public isSearchLoading: boolean = false;
  public recordsLoading: boolean = false;
  public searchButtonClicked: boolean;
  public searchOptionsCollapsed: boolean = false;

  public nomenclatureSearchResultsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  public maxRecordInfoMessage: string = 'Too many items have been found, please refine your search';
  public createElement: string = ElementConstants.ASSET_NOMENCLATURE_CREATE;
  public searchText: string = '';

  public lastRevisionDateFilter: SearchCriterion;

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
        displayLabel: 'Nomenclature Code',
        aggregationIdentifier: 'nomenclatureCode',
        elasticSearchFieldName: 'nomenclatureCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Equipment Nomenclature',
        aggregationIdentifier: 'nomenclatureText',
        elasticSearchFieldName: 'nomenclatureText',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Nomenclature Class Code',
        aggregationIdentifier: 'nomenclatureClassNameCode',
        elasticSearchFieldName: 'nomenclatureClassNameCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Nomenclature Class Name',
        aggregationIdentifier: 'nomenclatureClassNameText',
        elasticSearchFieldName: 'nomenclatureClassNameText',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Specialty Code',
        aggregationIdentifier: 'specialtyRefsCode',
        elasticSearchFieldName: 'specialtyRefsCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Specialty Name',
        aggregationIdentifier: 'specialtyRefsName',
        elasticSearchFieldName: 'specialtyRefsName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Modality',
        aggregationIdentifier: 'modalityRef',
        elasticSearchFieldName: 'modalityRef',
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

  @ViewChild('nomenclatureSearchResultsWrapper', {static: false})
  public nomenclatureSearchResultsWrapperComponent: LcDataWrapperComponent;
  public nomenclatureSearchResultsWrapperSettings: LcDataWrapperSettings = {
    id: 'nomenclatureSearchResultsWrapper',
    title: 'Nomenclature Search Results',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 25},
    headerButtons: [],
    dataFields: [
      {name: 'nomenclatureCode', label: 'Nomenclature Code', sortable: true, filterable: true, exportable: true},
      {name: 'nomenclatureText', label: 'Equipment Nomenclature', sortable: true, filterable: true, exportable: true},
      {name: 'nomenclatureClassNameFormatted', label: 'Nomenclature Class', sortable: true, filterable: true, exportable: true},
      {name: 'modalityRef.name', label: 'Modality', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true},
      {name: 'updatedDateTime', label: 'Revised By Date', sortable: true, filterable: true, exportable: true},
      {name: 'updatedBy', label: 'Revised By', sortable: true, filterable: true, exportable: true},
      {name: 'activeStatusText', label: 'Active', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Nomenclature Code', fieldName: 'nomenclatureCode'},
        {header: 'Equipment Nomenclature', fieldName: 'nomenclatureText'},
        {header: 'Nomenclature Class', fieldName: 'nomenclatureClassNameFormatted'},
        {header: 'Modality', fieldName: 'modalityRef.name'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'},
        {header: 'Revised By Date', fieldName: 'updatedDateTimeFormatForCsv'},
        {header: 'Revised By', fieldName: 'updatedBy'},
        {header: 'Active', fieldName: 'activeStatusText'},
      ],
      generateHeaders: true,
      fileName: 'NomenclatureRecordsSearchResults',
      exportAsExcelCsv: false,
    },
  };

  @Input() public currentNomenclatureDetail: NomenclatureDetail;

  @ViewChild(NomenclatureStatusFilterComponent, { static: true }) public nomenclatureStatusFilterComponent: NomenclatureStatusFilterComponent;
  @ViewChild(NomenclatureViewFilterComponent, { static: true }) public nomenclatureViewFilterComponent: NomenclatureViewFilterComponent;
  @ViewChild(LcSearchFiltersComponent, { static: true }) public lcSearchFiltersComponent: LcSearchFiltersComponent;
  @ViewChild(LcStatusFilterComponent, {static: true}) public lcStatusFilterComponent: LcStatusFilterComponent;
  @ViewChild(LcDataWrapperComponent, {static: true}) public dataWrapperComponent: LcDataWrapperComponent;
  @ViewChild('nomenclatureTable', { static: true })  public nomenclatureTable: ElementRef<HTMLTableElement>;
  @ViewChild('isMaintenanceRequiredFilter', {static: true}) public isMaintenanceRequiredFilter: LcYesNoFilterComponent;

  constructor(private logger: LoggerService,
              private nomenclatureSearchService: NomenclatureSearchService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              public assetClassificationApiService: AssetClassificationApiService,
              public assetClassificationService: AssetClassificationService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService,
              public nomenclaturePaginationService: NomenclaturePaginationService,
              public searchUtilityService: SearchUtilityService,
              public sidePanelService: SidePanelService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.clearSearchInput();
    this.addMultiSelectActionButtons();
    this.subscribeToNomenclatureUpdate();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private subscribeToNomenclatureUpdate(): void {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.nomenclatureSearchService.refreshNomenclatureSearch$,
      this.aggregateSearchNomenclature.bind(this)
    );
  }

  public clearSearchInput(): void {
    this.assetClassificationService.nomenclatureSearchInput = new SearchInput();
    this.assetClassificationService.nomenclatureSearchInput.searchText = '';
    this.isMaintenanceRequiredFilter.reset();
  }

  public createNewNomenclature() {
    this.navigationService.navigateToState(RouteConstants.EQUIPMENT_NOMENCLATURE_NEW);
  }

  public dataDisplayUpdated(data: any): void {
    this.assetClassificationService.nomenclatureSearchRecords = data.length ? data : [];
  }

  public executeSearch(search?: string) {
    if (search) {
      this.assetClassificationService.nomenclatureSearchInput.searchText = search.trim();
    } else {
      this.assetClassificationService.nomenclatureSearchInput.searchText = '';
    }

    if (this.assetClassificationService.nomenclatureSearchInput.searchText && this.assetClassificationService.nomenclatureSearchInput.searchText.length >= 3) {
      this.assetClassificationService.nomenclatureSearchInput.searchText = search;
      this.searchButtonClicked = true;
      this.resetSearchFilters();
      this.aggregateSearchNomenclature();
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
    this.executeSearch(this.assetClassificationService.nomenclatureSearchInput.searchText);
  }

  public onSelectAllSwitchClick(): void {
    this.assetClassificationService.allNomenclatureSearchRecords.forEach(nomenclature => nomenclature['selected'] = this.isAllSelected);
  }

  public resetSearchFilters(): void {
    if (this.lcSearchFiltersComponent) {
      this.lcSearchFiltersComponent.reset();
    }
  }

  public searchFacetsUpdated(): void {
    this.aggregateSearchNomenclature();
  }

  public showMaxRecordInfoMessage(): boolean {
    return this.totalRecordCount > this.maxRecordCount;
  }

  public togglePanel(): void {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  public trackByRecordId(index: number, record: NomenclatureSearch) {
    return record.id;
  }

  public viewRecord(record: NomenclatureSearch) {
    this.assetManagementBulkUpdateService.selectedNomenclatures = [];
    const nomenclatureParams: Array<any> = [];
    const nomenclatureParam = {
      id: record.id,
      nomenclatureCode: record.nomenclatureCode,
    };

    nomenclatureParams.push(nomenclatureParam);
    this.nomenclaturePaginationService.setNomenclatureParams(nomenclatureParams);
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.EQUIPMENT_NOMENCLATURE_DETAILS, {
      'id': record.id,
    });
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    this.nomenclatureSearchResultsWrapperSettings.headerButtons.push(lcHeaderButton);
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

  private aggregateSearchNomenclature(): void {
    this.assetClassificationService.displayedNomenclatureSearchResults = [];
    this.assetClassificationService.nomenclatureSearchInput.searchText =
      (this.assetClassificationService.nomenclatureSearchInput.searchText || '').trim();

    if (!this.assetClassificationService.nomenclatureSearchInput.searchText
      || this.assetClassificationService.nomenclatureSearchInput.searchText.length < 3) {
      this.searchButtonClicked = false;
      return;
    }

    this.isSearchLoading = true;
    this.assetClassificationService.nomenclatureSearchInput.searchCriteria = this.utilService.deepCopy(this.buildSearchCriteria());
    const parsedSearchInputSearchText = new SearchInput(this.assetClassificationService.nomenclatureSearchInput);
    parsedSearchInputSearchText.searchText = parsedSearchInputSearchText.searchText.replace(/-/i, ' ');

    this.assetClassificationApiService.aggregateSearchNomenclature(
      parsedSearchInputSearchText).pipe(takeUntil(this.destroy$), finalize(() => {
        this.isSearchLoading = false;
      }))
      .subscribe(nomenclatures => {
        this.parseSummaryNomenclatureResults(nomenclatures.results);
        if (nomenclatures.aggregations) {
          this.updateSearchFilters(nomenclatures.aggregations);
        }
      });
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

    if (this.lcStatusFilterComponent.isFilterRequired()) {
      searchCriteria.push(this.lcStatusFilterComponent.buildFilter());
    }

    if (this.isMaintenanceRequiredFilter.isFilterRequired()) {
      searchCriteria.push(this.isMaintenanceRequiredFilter.buildFilter());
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
    this.assetManagementBulkUpdateService.selectedNomenclatures = this.nomenclatureSearchResultsWrapperComponent.workingDataList.filter(nomenclature => nomenclature['selected']);
    if (this.assetManagementBulkUpdateService.selectedNomenclatures.length > 0) {
      const position = this.nomenclatureSearchService.currentNomenclaturePosition = 0;
      this.nomenclatureSearchService.gotoNomenclatureDetails(this.assetManagementBulkUpdateService.selectedNomenclatures[position].id);
    } else {
      this.notificationService.errorMsg('At least one Nomenclature Record must be selected.');
    }
  }

  private onMultiSelect(): void {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
    this.addMultiSelectActionButtons();
  }

  private parseSummaryNomenclatureResults(results): void {
    if (results) {
      this.processNomenclatureSearchResults(results);
    } else {
      this.logger.warn('Nomenclature Records - Warning: No data returned');
    }
  }

  private processNomenclatureSearchResults(results: any): void {
    this.assetClassificationService.nomenclatureSearchRecords = [];
    this.assetClassificationService.allNomenclatureSearchRecords = [];

    if (results && results.length) {
      this.totalRecordCount = results.length;
      if (this.totalRecordCount > this.maxRecordCount) {
        this.maxRecordInfoMessage = `${this.totalRecordCount} items found. Only ${this.maxRecordCount} items have been returned. Please refine your search.`;
        this.notificationService.infoMsg(this.maxRecordInfoMessage);
      }
    }

    const nomenclatureSearchResults = results;

    for (let i = 0; i < nomenclatureSearchResults.length; i++) {
      let nomenclatureSearch: NomenclatureSearch = new NomenclatureSearch();
      nomenclatureSearch = nomenclatureSearchResults[i];

      nomenclatureSearch.updatedDateTimeFormatForCsv = !this.utilService.isNullOrEmpty(nomenclatureSearch.updatedDateTime)
        ? new Date(nomenclatureSearch.updatedDateTime).toString() : null;

      if (nomenclatureSearch.nomenclatureClassNameRef && nomenclatureSearch.nomenclatureClassNameRef.id) {
        nomenclatureSearch.nomenclatureClassNameFormatted = nomenclatureSearch.nomenclatureClassNameRef.code + ' - ' + nomenclatureSearch.nomenclatureClassNameRef.text;
      } else {
        nomenclatureSearch.nomenclatureClassNameFormatted = '';
      }

      nomenclatureSearch.activeStatusText = (nomenclatureSearch.isActive !== false) ? 'Active' : 'Inactive';

      this.assetClassificationService.nomenclatureSearchRecords.push(nomenclatureSearch);
      this.assetClassificationService.allNomenclatureSearchRecords.push(nomenclatureSearch);
    }

    this.dataWrapperComponent.populateDataList(this.assetClassificationService.allNomenclatureSearchRecords);
  }

  private removeActionHeaderButtons(){
    this.removeHeaderButton((this.viewSelectedHeaderButton));
    this.removeHeaderButton(this.cancelMultiSelectHeaderButton);
    this.addHeaderButton(this.multiSelectHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.nomenclatureSearchResultsWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private unSelectAll(): void {
    this.isAllSelected = false;
    this.assetClassificationService.allNomenclatureSearchRecords.forEach(nomenclature => nomenclature['selected'] = false);
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.lcSearchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
    this.isAllSelected = false;
  }
}
