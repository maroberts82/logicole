import {Component, ElementRef, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcSearchFiltersComponent, LcStatusFilterComponent, LcYesNoFilterComponent} from '@lc-common-components';
import {Subject} from 'rxjs';
import {PermissionService} from '../../../../services/permission.service';
import {UtilService} from '../../../../services/util.service';
import {InterceptorService} from '../../../../services/interceptor.service';
import {SidePanelService} from '../../../../services/side-panel.service';
import {ArraySortPipePipe} from '../../../../pipes/array-sort-pipe.pipe';
import {EquipmentStatusFilterComponent} from '../components/equipment-status-filter/equipment-status-filter.component';
import {EquipmentViewFilterComponent} from '../components/equipment-view-filter/equipment-view-filter.component';
import {AcquisitionCostFilterComponent} from '../components/acquisition-cost-filter/acquisition-cost-filter.component';
import {MedicalEquipmentService} from '../services/medical-equipment.service';
import {RouteMedicalEquipmentConstants} from '../constants/route-medical-equipment.constants';
import {takeUntil} from 'rxjs/operators';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {SearchFilter} from '../../../../models/search-filter.model';
import {Asset} from '../../asset-management/models/asset.model';
import {AssetManagementBulkUpdateService} from '../../asset-management/services/asset-management-bulk-update.service';

@Component({
  selector: 'lc-medical-equipment-management',
  templateUrl: './medical-equipment-management.component.html',
  providers: [
    SidePanelService,
    ArraySortPipePipe
  ]
})
export class MedicalEquipmentManagementComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private maxRecordCount: number = 500;
  private totalRecordCount: number;

  public aggregations = [];
  public currentViewState: string = 'Table';
  public allRecords: Asset[];
  public maxRecordInfoMessage: string;
  public records: Asset[];
  public searchInput: string = '';

  public isAllSelected: boolean;
  public isMultiSelectEnabled: boolean;
  public isSearchLoading: boolean = false;
  public searchButtonClicked: boolean;
  public searchOptionsCollapsed: boolean = false;

  public searchFacets: Array<any> = [
    {
      config: {
        displayLabel: 'Common Model',
        aggregationIdentifier: 'commonModel',
        elasticSearchFieldName: 'commonModel',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Nomenclature',
        aggregationIdentifier: 'deviceText',
        elasticSearchFieldName: 'deviceText',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Nomenclature Code',
        aggregationIdentifier: 'deviceCode',
        elasticSearchFieldName: 'deviceCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Organization ID',
        aggregationIdentifier: 'organizationIdentifier',
        elasticSearchFieldName: 'organizationIdentifier',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Organization Name',
        aggregationIdentifier: 'name',
        elasticSearchFieldName: 'name',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Manufacturer',
        aggregationIdentifier: 'manufacturer',
        elasticSearchFieldName: 'manufacturer',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },

    {
      config: {
        displayLabel: 'Nameplate Model',
        aggregationIdentifier: 'nameplateModelNumber',
        elasticSearchFieldName: 'nameplateModelNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Manufacturer Serial Number',
        aggregationIdentifier: 'manufacturerSerialNumber',
        elasticSearchFieldName: 'manufacturerSerialNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Customer Organization ID',
        aggregationIdentifier: 'organizationIdentifier',
        elasticSearchFieldName: 'organizationIdentifier',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Customer Name',
        aggregationIdentifier: 'name',
        elasticSearchFieldName: 'name',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Custodian Name',
        aggregationIdentifier: 'custodianLastName',
        elasticSearchFieldName: 'custodianLastName',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    }
  ];

  @ViewChild('medicalEquipmentSearchResultsWrapper')
  public medicalEquipmentSearchResultsWrapperComponent: LcDataWrapperComponent;
  public medicalEquipmentSearchResultsWrapperSettings: LcDataWrapperSettings = {
    id: 'medicalEquipmentSearchResultsWrapper',
    title: 'Equipment Records search results',
    paginationSettings: {itemsPerPage: 200},
    showRefresh: true,
    dataFields: [
      {name: 'identifier', label: 'Equipment Control Number', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Organization ID', sortable: true, filterable: true, exportable: true},
      // {name: 'itemId', label: 'Item ID', sortable: true, filterable: true, exportable: true},
      {name: 'nomenclatureRef.nomenclatureText', label: 'Nomenclature', sortable: true, filterable: true, exportable: true},
      {name: 'medicalEquipmentAsset.generalInformation.manufacturerRef.manufacturerName', label: 'Manufacturer', sortable: true, filterable: true, exportable: true},
      {name: 'itemRef.commonModel', label: 'Common Model', sortable: true, filterable: true, exportable: true},
      {name: 'medicalEquipmentAsset.generalInformation.nameplateModelNumber', label: 'Nameplate Model', sortable: true, filterable: true, exportable: true},
      {name: 'medicalEquipmentAsset.generalInformation.manufacturerSerial', label: 'Manufacturer Serial Number', sortable: true, filterable: true, exportable: true},
      {name: 'medicalEquipmentAsset.customerRef.organizationIdentifier', label: 'Customer Organization ID', sortable: true, filterable: true, exportable: true},
      {name: 'medicalEquipmentAsset.customerRef.name', label: 'Customer Name', sortable: true, filterable: true, exportable: true},
      {name: 'medicalEquipmentAsset.custodianRef.profileRef.fullName', label: 'Custodian Name', sortable: true, filterable: true, exportable: true},
      // {name: 'assmDescrDetail', label: 'Assemblage Description', sortable: true, filterable: true, exportable: true},
      // {name: 'assemblageNumber', label: 'Assemblage Number', sortable: true, filterable: true, exportable: true},
      {name: 'acquisitionInformation.acquisitionCost', label: 'Acquisition Cost', sortable: true, filterable: true, exportable: true},
      {name: 'acquisitionInformation.acquisitionDate', label: 'Acquisition Date', sortable: true, filterable: true, exportable: true},
      // {name: 'maintActivityOrgNm', label: 'Maintenance Activity', sortable: true, filterable: true, exportable: true},
      {name: 'isActive', label: 'Equipment Status', sortable: true, filterable: true, exportable: true}
    ],
    headerButtons: [],
    exportSettings: {
      columns: [
        {header: 'Equipment Control Number', fieldName: 'identifier'},
        {header: 'Organization ID', fieldName: 'managedByNodeRef.name'},
        // {header: 'Item ID', fieldName: 'itemId'},
        {header: 'Nomenclature', fieldName: 'nomenclatureRef.nomenclatureText'},
        {header: 'Manufacturer', fieldName: 'medicalEquipmentAsset.generalInformation.manufacturerRef.manufacturerName'},
        {header: 'Common Model', fieldName: 'itemRef.commonModel'},
        {header: 'Nameplate Model', fieldName: 'medicalEquipmentAsset.generalInformation.nameplateModelNumber'},
        {header: 'Manufacturer Serial Number', fieldName: 'medicalEquipmentAsset.generalInformation.manufacturerSerial'},
        {header: 'Customer Organization ID', fieldName: 'medicalEquipmentAsset.customerRef.organizationIdentifier'},
        {header: 'Customer Name', fieldName: 'medicalEquipmentAsset.customerRef.name'},
        {header: 'Custodian Name', fieldName: 'medicalEquipmentAsset.custodianRef.profileRef.fullName'},
        // {header: 'Assemblage Description', fieldName: 'assmDescrDetail'},
        // {header: 'Assemblage Number', fieldName: 'assemblageNumber'},
        {header: 'Acquisition Cost', fieldName: 'acquisitionInformation.acquisitionCost', dataType: 'money'},
        {header: 'Acquisition Date', fieldName: 'acquisitionInformation.acquisitionDate', dataType: 'date'},
        // {header: 'Maintenance Activity', fieldName: 'maintActivityOrgNm'},
        {header: 'Equipment Status', fieldName: 'isActive', dataType: 'boolean', booleanFalse: 'Inactive', booleanTrue: 'Active'}
      ],
      fileName: 'equipmentRecordsSearchResults',
      generateHeaders: true,
      exportAsExcelCsv: true,
    }
  };

  public medicalEquipmentSearchResultsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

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

  @ViewChild(AcquisitionCostFilterComponent, { static: true }) public acquisitionCostFilterComponent: AcquisitionCostFilterComponent;
  @ViewChild(EquipmentStatusFilterComponent, { static: true }) public equipmentStatusFilterComponent: EquipmentStatusFilterComponent;
  @ViewChild(EquipmentViewFilterComponent, { static: true }) public equipmentViewFilterComponent: EquipmentViewFilterComponent;
  @ViewChild(LcDataWrapperComponent, { static: true }) public dataWrapperComponent: LcDataWrapperComponent;
  @ViewChild(LcSearchFiltersComponent, { static: true }) public searchFiltersComponent: LcSearchFiltersComponent;
  @ViewChild(LcStatusFilterComponent, {static: true}) public statusFilterComponent: LcStatusFilterComponent;

  @ViewChild('isAccountableFilter', {static: true}) public isAccountableFilter: LcYesNoFilterComponent;
  @ViewChild('isMaintenanceRequiredFilter', {static: true}) public isMaintenanceRequiredFilter: LcYesNoFilterComponent;

  @ViewChild('medicalEquipmentTable') public medicalEquipmentTable: ElementRef<HTMLTableElement>;

  constructor(private arraySortPipePipe: ArraySortPipePipe,
              private interceptorService: InterceptorService,
              private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService,
              public medicalEquipmentService: MedicalEquipmentService,
              public searchUtilityService: SearchUtilityService,
              public sidePanelService: SidePanelService) {
  }

  public ngOnInit() {
    this.subscribeToEquipmentManagementAfterUpdate();
    this.addMultiSelectActionButtons();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public clearSearchInput(): void {
    this.searchInput = '';
    this.totalRecordCount = 0;
    this.searchButtonClicked = false;
    this.isAccountableFilter.onAllClick();
    this.isMaintenanceRequiredFilter.onAllClick();
    this.statusFilterComponent.selectActive();
  }

  public dataDisplayUpdated(data: any): void {
    this.medicalEquipmentService.allMESearchResults = data.length ? data : [];
  }

  public executeSearch(search?: string): void {
    if (search) {
      this.searchInput = search;
    }

    if (this.isSearchAllowed()) {
      this.searchButtonClicked = true;
      this.resetSearchFilters();
      this.getEquipmentSearchResultsAndAggregations();
    }
  }

  public getEquipmentSearchResultsAndAggregations(): void {
    this.isSearchLoading = true;
    this.medicalEquipmentService.allMESearchResults = [];
    this.medicalEquipmentService.getMESearchResults(
      this.searchInput,
      this.buildSearchCriteria())
      .pipe(takeUntil(this.destroy$))
      .subscribe((response) => {
        this.medicalEquipmentService.allMESearchResults = response.results;
        this.populateDataList(this.medicalEquipmentService.allMESearchResults);

        if (response.aggregations) {
          this.aggregations = response.aggregations;
          this.updateSearchFilters(response.aggregations);
        }
        this.isSearchLoading = false;
      }, error => {
        this.isSearchLoading = false;
      });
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

  public onSelectAllSwitchClick(): void {
    this.medicalEquipmentService.allMESearchResults.forEach(asset => asset['selected'] = this.isAllSelected);
  }

  public resetSearchOptions(): void {
    this.acquisitionCostFilterComponent.reset();
    this.isAccountableFilter.onAllClick();
    this.isMaintenanceRequiredFilter.onAllClick();
    this.statusFilterComponent.selectActive();
  }

  public searchFacetsUpdated(): void {
    this.getEquipmentSearchResultsAndAggregations();
  }

  public showMaxRecordInfoMessage(): boolean {
    return this.totalRecordCount > this.maxRecordCount;
  }

  public togglePanel(): void {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  public trackByRecordId(index: number, record: Asset) {
    return record.id;
  }

  public viewMEDetails(record: Asset) {
    this.clearSelections();
    const equipmentRecordParams: Array<any> = [];
    const equipmentRecordParam = {
      id: record.id
    };
    equipmentRecordParams.push(equipmentRecordParam);
    this.navigationService.navigateToStateWithDataParameters(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_DETAILS, {
      'id': equipmentRecordParams[0].id
    });
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    this.medicalEquipmentSearchResultsWrapperSettings.headerButtons.push(lcHeaderButton);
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

  private clearSelections() {
    this.assetManagementBulkUpdateService.selectedMEs = [];
    this.medicalEquipmentService.currentMEPosition = 0;
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

    if (this.isAccountableFilter.isFilterRequired()) {
      searchCriteria.push(this.isAccountableFilter.buildFilter());
    }

    if (this.isMaintenanceRequiredFilter.isFilterRequired()) {
      searchCriteria.push(this.isMaintenanceRequiredFilter.buildFilter());
    }


    if (this.acquisitionCostFilterComponent.isRangeSelected()) {
      const costFilter = this.acquisitionCostFilterComponent.buildFilter();
      searchCriteria.push(costFilter);
    }

    if (this.statusFilterComponent.isFilterRequired()) {
      const statusFilter = this.statusFilterComponent.buildFilter();
      searchCriteria.push(statusFilter);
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

  private isSearchAllowed(): boolean {
    let canSearch = true;
    if (!this.acquisitionCostFilterComponent.allowSearch()) {
      canSearch = false;
      this.notificationService.warningMsg('One of the Acquisition Cost values is not valid. Please correct this and try again.');
    } else if (this.searchInput && this.searchInput.length < 3) {
      canSearch = false;
      this.notificationService.warningMsg('The search term you entered is too general. Please enter a better description of the equipment record(s) you would like to see');
    } else if (!this.searchInput) {
      canSearch = false;
      this.notificationService.warningMsg('Please enter equipment record search criteria (ECN, Item ID, Nomenclature, etc) that describes the equipment record(s) you would like to see');
    }
    return canSearch;
  }

  private onCancelMultiSelect(): void {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
    this.unSelectAll();
    this.removeActionHeaderButtons();
    this.clearSelections();
  }

  private onClickViewSelected() {
    this.assetManagementBulkUpdateService.selectedMEs = this.medicalEquipmentService.allMESearchResults.filter(me => me['selected']);
    if (this.assetManagementBulkUpdateService.selectedMEs.length > 0) {
      const position = this.medicalEquipmentService.currentMEPosition = 0;
      this.medicalEquipmentService.gotoMEDetails(this.assetManagementBulkUpdateService.selectedMEs[position].id);
    } else {
      this.notificationService.errorMsg('At least one Equipment Record must be selected.');
    }
  }

  private onMultiSelect(): void {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
    this.addMultiSelectActionButtons();
  }

  private populateDataList(results) {
    return this.medicalEquipmentSearchResultsWrapperComponent ? this.medicalEquipmentSearchResultsWrapperComponent.populateDataList(results) : '';
  }

  private populateEquipmentManagementSearch() {
    this.getEquipmentSearchResultsAndAggregations();
    this.populateDataList(this.medicalEquipmentService.allMESearchResults);
  }

  private removeActionHeaderButtons(){
    this.removeHeaderButton((this.viewSelectedHeaderButton));
    this.removeHeaderButton(this.cancelMultiSelectHeaderButton);
    this.addHeaderButton(this.multiSelectHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.medicalEquipmentSearchResultsWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  private subscribeToEquipmentManagementAfterUpdate() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.medicalEquipmentService.refreshEquipmentList$,
      this.populateEquipmentManagementSearch.bind(this)
    );
  }

  private unSelectAll(): void {
    this.isAllSelected = false;
    this.medicalEquipmentService.allMESearchResults.forEach(asset => asset['selected'] = false);
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticSearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticSearch, 0);
  }
}
