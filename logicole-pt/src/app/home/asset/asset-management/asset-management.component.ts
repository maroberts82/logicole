import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {SidePanelService} from '../../../services/side-panel.service';
import {Asset} from './models/asset.model';
import {AssetService} from './services/asset.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcSearchFiltersComponent, LcStatusFilterComponent, LcYesNoFilterComponent} from '@lc-common-components';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchUtilityService} from '../../../services/search-utility.service';
import {SearchFilter} from '../../../models/search-filter.model';
import {AssetSearchResult} from './models/asset-search-result.model';
import {AssetManagementBulkUpdateService} from './services/asset-management-bulk-update.service';
import {Transition} from '@uirouter/core';
import {UtilService} from '../../../services/util.service';
import {PermissionService} from '../../../services/permission.service';
import {AssetApiService} from './services/asset-api.service';
import {FacetConfigurationAndOptions} from '../../../models/facet-configuration-and-options.model';

@Component({
  selector: 'lc-asset-management',
  templateUrl: './asset-management.component.html'
})
export class AssetManagementComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isAllSelected: boolean;
  public isMultiSelectEnabled: boolean;
  public isSearchLoading: boolean = false;
  public searchButtonClicked: boolean = false;
  public searchInput: string = '';
  public searchOptionsCollapsed: boolean = false;

  public addButtonElement: string = ElementConstants.ASSET_MANAGEMENT_CREATE_RPE;

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Assembly Category',
        aggregationIdentifier: 'assemblyCategory',
        elasticSearchFieldName: 'assemblyCategory',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Assessment Required',
        aggregationIdentifier: 'assessmentRequired',
        elasticSearchFieldName: 'assessmentRequired',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Capacity Unit',
        aggregationIdentifier: 'capacityUnit',
        elasticSearchFieldName: 'capacityUnit',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Capacity Value',
        aggregationIdentifier: 'capacityValue',
        elasticSearchFieldName: 'capacityValue',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility Number',
        aggregationIdentifier: 'facilityNumber',
        elasticSearchFieldName: 'facilityNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility Subsystem',
        aggregationIdentifier: 'facilitySubsystem',
        elasticSearchFieldName: 'facilitySubsystem',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility System',
        aggregationIdentifier: 'facilitySystem',
        elasticSearchFieldName: 'facilitySystem',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Hazards',
        aggregationIdentifier: 'hazards',
        elasticSearchFieldName: 'hazards',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Life Expectancy (Years)',
        aggregationIdentifier: 'lifeExpectancyInYears',
        elasticSearchFieldName: 'lifeExpectancyInYears',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Maintenance Schedule Required',
        aggregationIdentifier: 'maintenanceScheduleRequired',
        elasticSearchFieldName: 'maintenanceScheduleRequired',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Nomenclature',
        aggregationIdentifier: 'nomenclature',
        elasticSearchFieldName: 'nomenclature',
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
        displayLabel: 'Other location',
        aggregationIdentifier: 'otherLocation',
        elasticSearchFieldName: 'otherLocation',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Quality Assurance Inspection Method',
        aggregationIdentifier: 'qaInspectionMethod',
        elasticSearchFieldName: 'qaInspectionMethod',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Quality Control Inspection Method',
        aggregationIdentifier: 'qcInspectionMethod',
        elasticSearchFieldName: 'qcInspectionMethod',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Risk Factor',
        aggregationIdentifier: 'riskFactor',
        elasticSearchFieldName: 'riskFactor',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Room Number',
        aggregationIdentifier: 'roomNumber',
        elasticSearchFieldName: 'roomNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Service Status',
        aggregationIdentifier: 'serviceStatus',
        elasticSearchFieldName: 'serviceStatus',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Specification Unit',
        aggregationIdentifier: 'specificationUnit',
        elasticSearchFieldName: 'specificationUnit',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Specification Value',
        aggregationIdentifier: 'specificationValue',
        elasticSearchFieldName: 'specificationValue',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Tags',
        aggregationIdentifier: 'tags',
        elasticSearchFieldName: 'tags',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  public aggregations = [];

  private multiSelectHeaderButton: LcHeaderButton = {
    actionId: 'multiSelect',
    text: '',
    icon: 'fas fa-tasks',
    tooltipSettings: {
      text: 'Show Advanced Options',
      placement: 'right',
      ariaLabel: 'Show Advanced Options'
    }
  };

  private removeEquipmentHeaderButton: LcHeaderButton = {
    text: 'Remove',
    actionId: 'removeEquipment',
    icon: 'fas fa-trash',
    tooltipSettings: {
      text: 'Remove selected Equipment',
      placement: 'right',
      ariaLabel: 'Remove selected Equipment'
    }
  };

  private viewSelectedHeaderButton: LcHeaderButton = {
    text: 'View Selected',
    actionId: 'viewSelected',
    icon: 'fas fa-eye'
  };

  private graphicalSearchHeaderButton: LcHeaderButton = {
    text: 'Graphical Search',
    actionId: 'graphicalSearch',
    icon: 'fas fa-search'
  };

  private bulkUpdateHeaderButton: LcHeaderButton = {
    text: 'Bulk Update',
    actionId: 'bulkUpdate',
    icon: 'fas fa-edit'
  };

  private cancelMultiSelectHeaderButton: LcHeaderButton = {
    actionId: 'cancelMultiSelect',
    text: 'Cancel',
    icon: 'fas fa-times'
  };

  private setActiveHeaderButton: LcHeaderButton = {
    text: 'Set Active',
    actionId: 'setActive',
    icon: 'fas fa-book-open'
  };

  private setInactiveHeaderButton: LcHeaderButton = {
    text: 'Set Inactive',
    actionId: 'setInactive',
    icon: 'fas fa-book'
  };

  @ViewChild(LcStatusFilterComponent, {static: true})
  public statusFilterComponent: LcStatusFilterComponent;

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  @ViewChild('isMaintenancePerformedOnParentAssetFilter', {static: true})
  public isMaintenancePerformedOnParentAssetFilter: LcYesNoFilterComponent;

  @ViewChild('isConditionAssessmentRequiredFilter', {static: true})
  public isConditionAssessmentRequiredFilter: LcYesNoFilterComponent;

  @ViewChild('assetSearchResultsWrapper')
  public assetSearchResultsWrapperComponent: LcDataWrapperComponent;
  public assetSearchResultsWrapperSettings: LcDataWrapperSettings = {
    id: 'assetSearchResultsWrapper',
    title: 'Equipment Records',
    paginationSettings: {itemsPerPage: 200},
    showRefresh: true,
    dataFields: [
      {name: 'identifier', label: 'Identifier', sortable: true, filterable: true, exportable: true},
      {name: 'nomenclatureFormatted', label: 'Nomenclature', sortable: true, filterable: true, exportable: true},
      {name: 'locationInformation.installationSiteRef.name', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'locationInformation.facilityRef.name', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'locationInformation.facilityRef.facilityNumber', label: 'Facility Number', sortable: true, filterable: true},
      {name: 'locationInformation.spaceRef.identifier', label: 'Room Number', sortable: true, filterable: true, exportable: true},
      {name: 'locationInformation.spaceRef.localName', label: 'Room Name', sortable: true, filterable: true, exportable: true},
      {name: 'locationInformation.otherLocation', label: 'Other Location', sortable: true, filterable: true, exportable: true},
      {name: 'isEquipmentActiveFormatted', label: 'Record Status', sortable: true, filterable: true, exportable: true}
    ],
    headerButtons: [],
    exportSettings: {
      columns: [
        {header: 'Identifier', fieldName: 'identifier'},
        {header: 'Nomenclature', fieldName: 'nomenclatureFormatted'},
        {header: 'Site Name', fieldName: 'locationInformation.installationSiteRef.name'},
        {header: 'Facility Name', fieldName: 'locationInformation.facilityRef.name'},
        {header: 'Facility Number', fieldName: 'locationInformation.facilityRef.facilityNumber'},
        {header: 'Room Number', fieldName: 'locationInformation.spaceRef.identifier'},
        {header: 'Room Name', fieldName: 'locationInformation.spaceRef.localName'},
        {header: 'Other Location', fieldName: 'locationInformation.otherLocation'},
        {header: 'Record Status', fieldName: 'isEquipmentActiveFormatted'}
      ],
      fileName: 'equipmentRecordsSearchResults',
      generateHeaders: true,
      exportAsExcelCsv: false,
    }
  };

  public assetSearchResultsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  private searchRoomId: string;
  private searchRoomNumber: string;
  public maxRecordInfoMessage: string = '';

  public equipmentRecordIdList: Array<string> = [];

  constructor(public assetManagementBulkUpdateService: AssetManagementBulkUpdateService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private logger: LoggerService,
              private transition: Transition,
              private utilService: UtilService,
              public assetApiService: AssetApiService,
              public assetService: AssetService,
              public searchUtilityService: SearchUtilityService,
              public sidePanelService: SidePanelService) {
  }

  public ngOnInit() {
    this.subscribeToAssetManagementAfterUpdate();

    if (this.transition.params()) {
      this.searchRoomId = this.transition.params().searchRoomId;
      this.searchRoomNumber = this.transition.params().searchRoomNumber;

      if (this.searchRoomId && this.searchRoomNumber) {
        this.executeSearch(this.searchRoomNumber);
      }

      this.searchRoomId = '';
      this.searchRoomNumber = '';
    }

    this.addMultiSelectActionButtons();
  }

  public ngOnDestroy() {
    this.searchInput = '';
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public clearSearchInput(): void {
    this.searchInput = '';
    this.isMaintenancePerformedOnParentAssetFilter.reset();
    this.isConditionAssessmentRequiredFilter.reset();
    this.resetSearchFilters();
  }

  public createNewAsset() {
    this.assetService.isFacilityDisabled = true;
    this.assetService.isRoomDisabled = true;
    this.assetService.isSiteDisabled = true;
    this.assetService.isZonesDisabled = true;
    this.assetService.selectedAsset = new Asset();
    this.navigationService.navigateTo(RouteConstants.EQUIPMENT_RECORD_NEW);
  }

  public executeSearch(search?: string): void {
    if (search) {
      this.searchInput = search;
    }
    if (this.isSearchAllowed()) {
      this.searchButtonClicked = true;
      this.assetManagementBulkUpdateService.selectedAssets = [];
      this.resetSearchFilters();
      this.getAssetSearchResultsAndAggregations();
    }
  }

  public getAssetSearchResultsAndAggregations(): void {
    this.isSearchLoading = true;
    this.assetService.allAssetSearchResults = [];
    this.assetService.getAssetSearchResults(
      this.searchInput,
      this.buildSearchCriteria())
      .pipe(takeUntil(this.destroy$))
      .subscribe((response) => {
        this.assetService.allAssetSearchResults = response.results;
        const selectedAssetIds = this.assetManagementBulkUpdateService.getSelectedAssetIds();
        this.assetService.allAssetSearchResults.forEach(result => {
          if (result.nomenclatureRef) {
            result.nomenclatureFormatted = (result.nomenclatureRef.nomenclatureCode + ' - ' + result.nomenclatureRef.nomenclatureText);
          }
          result.isEquipmentActiveFormatted = this.utilService.getActiveFormatted(result.isActive);
          result.selected = (selectedAssetIds.indexOf(result.id) !== -1);
        });

        this.populateDataList(this.assetService.allAssetSearchResults);

        this.evaluateRecordLimits(response.total, response.limit);

        if (response.aggregations) {
          this.aggregations = response.aggregations;
          this.updateSearchFilters(response.aggregations);
        }
        this.isSearchLoading = false;
      }, _ => {
        this.isSearchLoading = false;
      });
  }

  private populateDataList(results){
    return this.assetSearchResultsWrapperComponent ? this.assetSearchResultsWrapperComponent.populateDataList(results) : '';
  }

  private evaluateRecordLimits(total: number, limit: number): void {
    if (total && limit && total > limit) {
      this.maxRecordInfoMessage = `${total} items found. Only ${limit} items have been returned. Please refine your search.`;
      this.notificationService.infoMsg(this.maxRecordInfoMessage);
    } else {
      this.maxRecordInfoMessage = '';
    }
  }

  public onCheckboxChange(selected: boolean, asset: AssetSearchResult) {
    asset['selected'] = selected;
  }

  public onHeaderButtonClick(actionId: string): void {
    if (actionId === 'multiSelect') {
      this.onMultiSelect();
    } else if (actionId === 'cancelMultiSelect') {
      this.onCancelMultiSelect();
    } else if (actionId === 'graphicalSearch') {
      this.goToGraphicalSearch();
    } else if (actionId === 'setActive') {
      this.goToSetRecordStatus(this.assetManagementBulkUpdateService.RECORD_STATUS_ACTIVE);
    } else if (actionId === 'setInactive') {
      this.goToSetRecordStatus(this.assetManagementBulkUpdateService.RECORD_STATUS_INACTIVE);
    } else if (actionId === 'bulkUpdate') {
      this.goToBulkUpdateViewSelectFields();
    } else if (actionId === 'viewSelected') {
      this.goToViewSelectedAssets();
    } else if (actionId === 'removeEquipment') {
      this.onRemoveEquipment();
    }
  }

  public resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  public resetSearchOptions(): void {
    this.statusFilterComponent.reset();
  }

  public searchFacetsUpdated(): void {
    this.getAssetSearchResultsAndAggregations();
  }

  public trackAssetRecords(index: number, assetRecord: Asset) {
    return assetRecord.id;
  }

  public viewAssetRecordDetails(assetRecord: AssetSearchResult): void {
    this.assetService.getAssetRecordById(assetRecord.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(asset => {
        this.assetService.selectedAsset = asset;
        this.assetService.isAcquisitionTabActive = false;
        this.navigationService.navigateTo(RouteConstants.ASSET_DETAILS);
      });
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    this.assetSearchResultsWrapperSettings.headerButtons.push(lcHeaderButton);
  }

  private addMultiSelectActionButtons(){
    if (this.isMultiSelectEnabled) {
      this.addHeaderButton((this.viewSelectedHeaderButton));

      if (this.permissionService.checkElements(ElementConstants.ASSET_MANAGEMENT_CREATE_RPE)){
        this.addHeaderButton(this.removeEquipmentHeaderButton);
      }

      if (this.permissionService.checkElements(ElementConstants.ASSET_MANAGEMENT_GRAPHICAL_SEARCH)){
        this.addHeaderButton(this.graphicalSearchHeaderButton);
      }

      if (this.permissionService.checkElements(ElementConstants.ASSET_MANAGEMENT_BULK_UPDATE)){
        this.addHeaderButton(this.bulkUpdateHeaderButton);
      }

      if (this.permissionService.checkElements(ElementConstants.ASSET_MANAGEMENT_STATUS_UPDATE)){
        this.addHeaderButton(this.setActiveHeaderButton);
        this.addHeaderButton(this.setInactiveHeaderButton);
      }

      this.addHeaderButton(this.cancelMultiSelectHeaderButton);
      this.removeHeaderButton(this.multiSelectHeaderButton);
    } else {
      this.addHeaderButton(this.multiSelectHeaderButton);
    }
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

    if (this.statusFilterComponent.isFilterRequired()) {
      const statusFilter = this.statusFilterComponent.buildFilter();
      searchCriteria.push(statusFilter);
    }

    if (this.isMaintenancePerformedOnParentAssetFilter.isFilterRequired()) {
      searchCriteria.push(this.isMaintenancePerformedOnParentAssetFilter.buildFilter());
    }

    if (this.isConditionAssessmentRequiredFilter.isFilterRequired()) {
      searchCriteria.push(this.isConditionAssessmentRequiredFilter.buildFilter());
    }

    if (this.searchRoomId) {
      searchCriteria.push({
        propName: 'roomId',
        propValues: [this.searchRoomId],
        method: 'in'
      });
    }

    const lcSearchFilters = this.getLcSearchFilters();
    const convertedFilters = this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters);
    convertedFilters.forEach(convertedFilter => searchCriteria.push(convertedFilter));

    return searchCriteria;
  }

  private getLcSearchFilters(): Array<SearchFilter> {
    const searchFilters = [];
    const filters = this.searchFiltersComponent.buildFilters();
    filters.forEach(filter => searchFilters.push(filter));
    return searchFilters;
  }

  private buildEquipmentRecordIDList(selectedEquipmentRecords: AssetSearchResult[]) {
    selectedEquipmentRecords.forEach(equipmentRecord => {
      if (equipmentRecord.id) {
        this.equipmentRecordIdList.push(equipmentRecord.id);
      }
    });
  }

  private getSelectedRoomIds(assetSearchResults: AssetSearchResult[]): string[] {
    const roomIds: string[] = [];

    for (const asset of assetSearchResults) {
      if (asset.locationInformation && asset.locationInformation.spaceRef && asset.locationInformation.spaceRef.id) {
        roomIds.push(asset.locationInformation.spaceRef.id);
      }
    }

    return roomIds;
  }

  public goToBulkUpdateViewSelectFields() {
    this.assetManagementBulkUpdateService.selectedAssets = this.assetService.allAssetSearchResults.filter(asset => asset['selected']);
    if (this.assetManagementBulkUpdateService.hasSelectedAssets()) {
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.navigationService.navigateTo(RouteConstants.EQUIPMENT_RECORDS_BULK_UPDATE_SELECT_FIELDS);
    } else {
      this.notificationService.errorMsg('At least one Equipment Record must be selected.');
    }
  }

  private goToGraphicalSearch(): void {
    const selectedAssets: AssetSearchResult[] = this.assetService.allAssetSearchResults.filter(asset => asset['selected']);
    const roomIds: string[] = this.getSelectedRoomIds(selectedAssets);

    if (roomIds.length > 0) {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.ASSET_GRAPHICAL_SEARCH, {roomIds: roomIds});
    } else {
      this.notificationService.errorMsg('Please select an Equipment Record with at least one room.');
    }
  }

  private goToSetRecordStatus(status: string): void {
    this.assetManagementBulkUpdateService.selectedAssets = this.assetService.allAssetSearchResults.filter(asset => asset['selected']);
    if (this.assetManagementBulkUpdateService.hasSelectedAssets()) {
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetManagementBulkUpdateService.recordStatusUpdatedValue = status;
      this.assetManagementBulkUpdateService.selectedBulkUpdateType = this.assetManagementBulkUpdateService.RECORD_STATUS_TYPE;
      this.assetManagementBulkUpdateService.isRecordStatusFieldSelected = true;
      this.navigationService.navigateTo(RouteConstants.EQUIPMENT_RECORDS_BULK_UPDATE_CONFIRM);
    } else {
      this.notificationService.errorMsg('At least one Equipment Record must be selected.');
    }
  }

  private onRemoveEquipment(): void {
    this.assetManagementBulkUpdateService.selectedAssets = this.assetService.allAssetSearchResults.filter(asset => asset['selected']);
    this.logger.debug(`assetSearchResults.length=${this.assetService.allAssetSearchResults.length}`);
    if (this.assetManagementBulkUpdateService.hasSelectedAssets()) {
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetManagementBulkUpdateService.removeRecordsUpdatedValue = true;
      this.assetManagementBulkUpdateService.selectedBulkUpdateType = this.assetManagementBulkUpdateService.REMOVE_RECORDS_TYPE;
      this.assetManagementBulkUpdateService.isRemoveRecordsFieldSelected = true;
      this.navigationService.navigateTo(RouteConstants.EQUIPMENT_RECORDS_BULK_UPDATE_CONFIRM);
    } else {
      this.notificationService.errorMsg('At least one Equipment Record must be selected.');
    }
  }

  private goToViewSelectedAssets() {
    this.assetManagementBulkUpdateService.selectedAssets = this.assetService.allAssetSearchResults.filter(asset => asset['selected']);
    if (this.assetManagementBulkUpdateService.selectedAssets.length > 0) {
      const position = this.assetService.currentAssetPosition = 0;
      this.assetService.goToAssetDetails(this.assetManagementBulkUpdateService.selectedAssets[position].id);
    } else {
      this.notificationService.errorMsg('At least one Equipment Record must be selected.');
    }
  }

  private isSearchAllowed(): boolean {
    let canSearch = true;
    if (!this.searchInput) {
      canSearch = false;
    }
    return canSearch;
  }

  private onCancelMultiSelect(): void {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
    this.removeActionHeaderButtons();
    this.unSelectAll();
  }

  private onMultiSelect(): void {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
    this.addMultiSelectActionButtons();
  }

  public onSelectAllSwitchClick(): void {
    this.assetService.allAssetSearchResults.forEach(asset => asset['selected'] = this.isAllSelected);
  }

  private populateAssetManagementSearch() {
    if (this.searchButtonClicked) {
      this.getAssetSearchResultsAndAggregations();
      this.populateDataList(this.assetService.allAssetSearchResults);
    }
  }

  private removeActionHeaderButtons(){
    this.removeHeaderButton((this.viewSelectedHeaderButton));
    this.removeHeaderButton(this.graphicalSearchHeaderButton);
    this.removeHeaderButton(this.bulkUpdateHeaderButton);
    this.removeHeaderButton(this.setActiveHeaderButton);
    this.removeHeaderButton(this.setInactiveHeaderButton);
    this.removeHeaderButton(this.cancelMultiSelectHeaderButton);
    this.removeHeaderButton(this.removeEquipmentHeaderButton);
    this.addHeaderButton(this.multiSelectHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.assetSearchResultsWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private subscribeToAssetManagementAfterUpdate() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.assetService.refreshAssetList$,
      this.populateAssetManagementSearch.bind(this)
    );
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticSearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticSearch, 0);
  }

  private unSelectAll(): void {
    this.isAllSelected = false;
    this.assetService.allAssetSearchResults.forEach(asset => asset['selected'] = false);
    this.assetManagementBulkUpdateService.selectedAssets = [];
  }
}
