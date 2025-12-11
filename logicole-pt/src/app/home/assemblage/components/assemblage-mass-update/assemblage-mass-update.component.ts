import {Component, OnInit, ViewChild} from '@angular/core';
import {FacetConfigurationAndOptions} from '../../../../models/facet-configuration-and-options.model';
import {SidePanelService} from '../../../../services/side-panel.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent, LcSearchFiltersComponent} from '@lc-common-components';
import {Subject} from 'rxjs';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {AssemblageService} from '../../services/assemblage.service';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {SearchFilter} from '../../../../models/search-filter.model';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {Assemblage} from '../../models/assemblage.model';
import {InventoryApiService} from '../../../inventory/services/inventory-api.service';
import {InvRecord} from '../../../inventory/models/inv-record.model';
import {NgForm} from '@angular/forms';
import {InvItemLocation} from '../../../inventory/models/inv-item-location.model';
import {InventoryStorageLocationRef} from '../../../inventory/models/inventory-storage-location-ref.model';
import {LocationApiService} from '../../../inventory/services/location-api.service';
import {UtilService} from '../../../../services/util.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {InvStratificationRef} from '../../../inventory/models/inv-stratification-ref.model';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {TextValue} from '../../../../models/text-value.model';
import {BuyerRef} from '../../../order/models/buyer-ref.model';
import {MessageBoxConfiguration} from '@lc-app-models';
import {DmlesDatePipe} from '../../../../pipes/dmles-date.pipe';

@Component({
  selector: 'lc-assemblage-mass-update',
  templateUrl: './assemblage-mass-update.component.html',
  styleUrls: ['./assemblage-mass-update.component.scss']
})
export class AssemblageMassUpdateComponent implements OnInit {

  public searchButtonClicked: boolean = false;
  public inventoryButtonClicked: boolean = false;
  public searchInput: string = '';
  public areResultsLoading: boolean = false;
  public areInventoryResultsLoading: boolean = true;
  public isAllSelected: boolean;
  public isAllInventorySelected: boolean;
  public isAllIncompleteFlags: boolean;
  public loadingCustomer: boolean = false;
  public customer: BuyerRef[];


  public inventoryRecords: InvRecord[];
  public supplyRecords: InvRecord[];
  public equipmentRecords: InvRecord[];
  public locationRecordsForDisplay: InvItemLocation[];
  public allSupplyLocationRecords: InvItemLocation[];
  public allEquipmentLocationRecords: InvItemLocation[];
  public displaySupplyLocationRecords: InvItemLocation[];
  public displayEquipmentLocationRecords: InvItemLocation[];

  public loadingStorageAreaLocations: boolean = false;
  public inventoryStorageLocationRef: InventoryStorageLocationRef[];
  public loadingStratificationRefs: boolean = false;
  public stratificationRef: InvStratificationRef[];
  public customerOptions: TextValue[] = [];
  public selectedCustomer: string;
  public isSupply: boolean = true;
  public today: Date;

  public massLocationRef: InventoryStorageLocationRef;
  public massStratificationRef: InvStratificationRef;
  public massLotNumber: string;
  public massManufacturerName: string;
  public massManufacturerDate: Date;
  public massAuthorityForExtension: string;
  public massEmergencyUseAuthorization: string;
  public massExpirationDate: Date;
  public massRevisedExpirationDate: Date;
  public massMaintenanceActivity: string;
  public massModelNumber: string;
  public massSerialNumber: string;

  public incompleteFlagWarningMessages: string[] = [];

  @ViewChild('incompleteFlagWarningMessageBox', {static: true})
  public incompleteFlagWarningMessageBox: LcMessageBoxComponent;
  public incompleteFlagWarningMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showOkCancelButtons: false,
    showCloseButton: true,
  };


  @ViewChild('assemblageSearchWrapper')
  public assemblageSearchWrapperComponent: LcDataWrapperComponent;
  public assemblageSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'assemblageSearchWrapper',
    title: 'Assemblage',
    titleIcon: 'fas fa-syringe',
    dataFields: [
      {name: 'assemblage', label: 'Assemblage', filterable: true, sortable: true, exportable: true},
      {name: 'displayAssociatedOrganization', label: 'Associated Organization', filterable: true, sortable: true, exportable: true},
      {name: 'buildControlNumber', label: 'Build Control Number', filterable: true, sortable: true, exportable: true},
      {name: 'stockNumber', label: 'Stock Number', filterable: true, sortable: true, exportable: true},
      {name: 'description', label: 'Description', filterable: true, sortable: true, exportable: true},
      {name: 'type', label: 'Type', filterable: true, sortable: true, exportable: true},
      {name: 'scope', label: 'Owner', filterable: true, sortable: true, exportable: true},
      {name: 'managed', label: 'Managed By', filterable: true, sortable: true, exportable: true},
    ],
    showRefresh: true,
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Assemblage',
          fieldName: 'assemblage'
        },
        {
          header: 'Associated Organization',
          fieldName: 'displayAssociatedOrganization'
        },
        {
          header: 'Build Control Number',
          fieldName: 'buildControlNumber'
        },
        {
          header: 'Stock Number',
          fieldName: 'stockNumber'
        },
        {
          header: 'Description',
          fieldName: 'description'
        },
        {
          header: 'Type',
          fieldName: 'type'
        },
        {
          header: 'Owner',
          fieldName: 'scope'
        },
        {
          header: 'Managed By',
          fieldName: 'managed'
        }
      ],
      generateHeaders: true,
      fileName: 'assemblages',
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };
  @ViewChild('massUpdateSearchForm') public massUpdateSearchForm: NgForm;
  @ViewChild('assemblageLocationsForm') public assemblageLocationsForm: NgForm;
  @ViewChild('inventorySearchWrapper')
  public inventorySearchWrapperComponent: LcDataWrapperComponent;
  public inventorySearchWrapperSettings: LcDataWrapperSettings = {
    id: 'inventorySearchWrapper',
    title: 'Inventory',
    titleIcon: 'fas fa-boxes',
    dataFields: [
      {name: 'assemblageInventoryRecord.assemblageRef.assemblage', label: 'Assemblage', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageInventoryRecord.catalogRef.catalogItemIdentifier', label: 'Customer Item Identifier', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageInventoryRecord.itemRef.shortItemDescription', label: 'Short Item Description', filterable: true, sortable: true, exportable: true},
      {name: 'locationRef.name', label: 'Location', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.stratificationRef.name', label: 'Stratification', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.lotNumber', label: 'Lot Number', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.manufacturerName', label: 'Manufacturer Name', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.manufacturerDate', label: 'Manufacturer Date', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.expirationDate', label: 'Expiration Date', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.revisedExpirationDate', label: 'Revised Expiration Date', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.authorityForExtension', label: 'Authority For Extension', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.emergencyUseAuthorization', label: 'Emergency Use', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.incompleteFlag', label: 'Incomplete', filterable: false, sortable: true, exportable: true}
    ],
    showRefresh: true,
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Assemblage',
          fieldName: 'assemblageInventoryRecord.assemblageRef.assemblage'
        },
        {
          header: 'Customer Item Identifier',
          fieldName: 'assemblageInventoryRecord.catalogRef.catalogItemIdentifier'
        },
        {
          header: 'Short Item Description',
          fieldName: 'assemblageInventoryRecord.itemRef.shortItemDescription'
        },
        {
          header: 'Allow Quantity',
          fieldName: 'assemblageInventoryRecord.assemblageItemRef.minimumQuantityAllowance'
        },
        {
          header: 'On Hand Quantity',
          fieldName: 'assemblageItemStorageDisplay.onHandQty'
        },
        {
          header: 'Location',
          fieldName: 'locationRef.name'
        },
        {
          header: 'Stratification',
          fieldName: 'assemblageItemStorageDisplay.stratificationRef.name'
        },
        {
          header: 'Lot Number',
          fieldName: 'assemblageItemStorageDisplay.lotNumber'
        },
        {
          header: 'Manufacturer Name',
          fieldName: 'assemblageItemStorageDisplay.manufacturerName'
        },
        {
          header: 'Manufacturer Date',
          fieldName: 'assemblageItemStorageDisplay.csvManufacturerDate'
        },
        {
          header: 'Expiration Date',
          fieldName: 'assemblageItemStorageDisplay.csvExpirationDate'
        },
        {
          header: 'Revised Expiration Date',
          fieldName: 'assemblageItemStorageDisplay.csvRevisedExpirationDate'
        },
        {
          header: 'Authority For Extension',
          fieldName: 'assemblageItemStorageDisplay.authorityForExtension'
        },
        {
          header: 'Emergency Use',
          fieldName: 'assemblageItemStorageDisplay.emergencyUseAuthorization'
        },
        {
          header: 'Incomplete',
          fieldName: 'assemblageItemStorageDisplay.incompleteFlag'
        }
      ],
      generateHeaders: true,
      fileName: 'AssemblageInventory',
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 20
    }
  };

  @ViewChild('inventoryEquipmentSearchWrapper')
  public inventoryEquipmentSearchWrapper: LcDataWrapperComponent;
  public inventorySearchEquipmentWrapperSettings: LcDataWrapperSettings = {
    id: 'assemblageLocationsEquipmentWrapper',
    title: 'Inventory',
    titleIcon: 'fas fa-boxes',
    showRefresh: false,
    dataFields: [
      {name: 'assemblageInventoryRecord.assemblageRef.assemblage', label: 'Assemblage', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageInventoryRecord.catalogRef.catalogItemIdentifier', label: 'Customer Item Identifier', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageInventoryRecord.itemRef.shortItemDescription', label: 'Short Item Description', filterable: true, sortable: true, exportable: true},
      {name: 'locationRef.name', label: 'Location', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.stratificationRef.name', label: 'Stratification', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.maintenanceActivity', label: 'Maintenance Activity', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.equipmentControlNumber', label: 'Equipment Control Number', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.manufacturerName', label: 'Manufacturer Name', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.modelNumber', label: 'Model Number', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.serialNumber', label: 'Serial Number', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.acquisitionDate', label: 'Acquisition Date', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.incompleteFlag', label: 'Incomplete', filterable: false, sortable: true, exportable: true}
    ],
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Assemblage',
          fieldName: 'assemblageInventoryRecord.assemblageRef.assemblage'
        },
        {
          header: 'Customer Item Identifier',
          fieldName: 'assemblageInventoryRecord.catalogRef.catalogItemIdentifier'
        },
        {
          header: 'Short Item Description',
          fieldName: 'assemblageInventoryRecord.itemRef.shortItemDescription'
        },
        {
          header: 'Allow Quantity',
          fieldName: 'assemblageInventoryRecord.assemblageItemRef.minimumQuantityAllowance'
        },
        {
          header: 'On Hand Quantity',
          fieldName: 'assemblageItemStorageDisplay.onHandQty'
        },
        {
          header: 'Location',
          fieldName: 'locationRef.name'
        },
        {
          header: 'Stratification',
          fieldName: 'assemblageItemStorageDisplay.stratificationRef.name'
        },
        {
          header: 'Maintenance Activity',
          fieldName: 'assemblageItemStorageDisplay.maintenanceActivity'
        },
        {
          header: 'Equipment Control Number',
          fieldName: 'assemblageItemStorageDisplay.equipmentControlNumber'
        },
        {
          header: 'Manufacturer Name',
          fieldName: 'assemblageItemStorageDisplay.manufacturerName'
        },
        {
          header: 'Model Number',
          fieldName: 'assemblageItemStorageDisplay.modelNumber'
        },
        {
          header: 'Serial Number',
          fieldName: 'assemblageItemStorageDisplay.serialNumber'
        },
        {
          header: 'Acquisition Date',
          fieldName: 'assemblageItemStorageDisplay.csvAcquisitionDate'
        },
        {
          header: 'Incomplete',
          fieldName: 'assemblageItemStorageDisplay.incompleteFlag'
        }
      ],
      generateHeaders: true,
      fileName: 'AssemblageInventory',
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 20
    }
  };

  public assemblageSearchPagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public inventorySearchPagingSelections: Array<number> = [5, 10, 20];


  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();


  constructor(public sidePanelService: SidePanelService,
              public assemblageService: AssemblageService,
              private assemblageApiService: AssemblageApiService,
              private inventoryApiService: InventoryApiService,
              private locationApiService: LocationApiService,
              public searchUtilityService: SearchUtilityService,
              public utilService: UtilService,
              public loginService: LoginService,
              public notificationService: NotificationService,
              private assemblageLookupApiService: AssemblageLookupApiService,
              private dmlesDatePipe: DmlesDatePipe) {
  }

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Associated Organization',
        aggregationIdentifier: 'associatedOrganizationCode',
        elasticSearchFieldName: 'associatedOrganizationCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Identifier',
        aggregationIdentifier: 'identifier',
        elasticSearchFieldName: 'identifier',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Increment',
        aggregationIdentifier: 'increment',
        elasticSearchFieldName: 'increment',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Sub Assemblage',
        aggregationIdentifier: 'subAssemblage',
        elasticSearchFieldName: 'subAssemblage',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Instance',
        aggregationIdentifier: 'instance',
        elasticSearchFieldName: 'instance',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  public ngOnInit(): void {
    this.loadCustomerData();
    this.getStratificationOptions();
    this.today = new Date();
  }

  public searchFacetsUpdated(): void {
    this.getAssemblageSearchResultsAndAggregations();
  }

  public clearSearchInput(): void {
    this.searchButtonClicked = false;
    this.searchInput = '';
  }

  public executeSearch(search?: string): void {
    if (this.massUpdateSearchForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.massUpdateSearchForm));
    } else {
      this.searchInput = search;
      this.searchButtonClicked = true;
      this.inventoryButtonClicked = false;
      this.resetSearchFilters();
      this.getAssemblageSearchResultsAndAggregations();
      this.getLocationOptions(this.selectedCustomer);
    }
  }

  public resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  public trackActiveSectionSummary(index: number, assemblage: Assemblage) {
    return assemblage.id;
  }

  public trackActiveSectionSummaryLocationRecord(index: number, itemLocation: InvItemLocation) {
    return itemLocation.itemLocationIdentifier;
  }

  public assemblageSearchAllDataUpdated(data: any): void {
    this.assemblageService.allMassUpdateAssemblageSearchSummaries = data.length ? data : [];
  }

  public assemblageSearchDataDisplayUpdated(data: any): void {
    this.assemblageService.displayMassUpdateAssemblageSearchSummaries = data.length ? data : [];
  }

  public inventorySearchAllDataUpdated(data: any): void {
    if (this.isSupply) {
      this.allSupplyLocationRecords = data.length ? data : [];
    } else {
      this.allEquipmentLocationRecords = data.length ? data : [];
    }
  }

  public inventorySearchDataDisplayUpdated(data: any): void {
    if (this.isSupply) {
      this.displaySupplyLocationRecords = data.length ? data : [];
    } else {
      this.displayEquipmentLocationRecords = data.length ? data : [];
    }
  }

  public getAssemblageSearchResultsAndAggregations(): void {
    this.areResultsLoading = true;
    this.assemblageService.allMassUpdateAssemblageSearchSummaries = [];
    this.assemblageApiService.getAssemblageSearchResultsAndAggregations(
      this.searchInput,
      this.buildSearchCriteria(),
      false,
      this.selectedCustomer)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.areResultsLoading = false;
        }))
      .subscribe(response => {
          this.processSearchResponse(response);
        }
      );

  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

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

  private processSearchResponse(response) {
    const assemblages = response.results;
    for (let i = 0; i < assemblages.length; i++) {
      assemblages[i].assemblage = assemblages[i].identifier.concat(' ').concat(assemblages[i].increment).concat(' ')
        .concat(assemblages[i].instance).concat(' ').concat(assemblages[i].subAssemblage);
      assemblages[i].displayAssociatedOrganization = assemblages[i].associatedOrganizationRef.code
        .concat(' - ').concat(assemblages[i].associatedOrganizationRef.name);
      this.assemblageService.allMassUpdateAssemblageSearchSummaries[i] = new Assemblage(assemblages[i]);
    }
    this.assemblageSearchWrapperComponent.populateDataList(this.assemblageService.allMassUpdateAssemblageSearchSummaries);

    if (response.aggregations) {
      this.updateSearchFilters(response.aggregations);
    }
    this.areResultsLoading = false;
  }

  public loadCustomerData() {
    this.loadingCustomer = true;
    this.assemblageApiService.getCustomersForCurrentUserSite('')
      .pipe(tap(() => this.loadingCustomer = false),
        takeUntil(this.destroy$))
      .subscribe((buyer: Array<BuyerRef>) => {
        if (buyer) {
          this.customer = this.utilService.sortByName(buyer, 'name');
          this.customerOptions = this.customer.map(type => {
            return {
              text: type.currentNodeRef.name,
              value: type.currentNodeRef.id
            };
          });
        }
      });
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
  }

  public searchSuppliesInventory() {
    this.isSupply = true;
    this.searchInventory();
  }

  public searchEquipmentInventory() {
    this.isSupply = false;
    this.searchInventory();
  }

  public searchInventory() {
    this.areInventoryResultsLoading = true;
    this.inventoryButtonClicked = true;
    this.isAllInventorySelected = false;
    this.isAllIncompleteFlags = false;
    this.incompleteFlagWarningMessages = [];

    const selectedAssemblages = this.assemblageService.allMassUpdateAssemblageSearchSummaries.filter(assemblage => assemblage.selected);
    this.inventoryApiService.getInventoryRecordsForAssemblages(selectedAssemblages)
      .pipe(finalize(() => {
          this.areInventoryResultsLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe((result) => {
        this.inventoryRecords = result;
        this.processInventoryResults();
      });
  }

  public processInventoryResults() {
    this.locationRecordsForDisplay = [];
    this.inventoryRecords.forEach(invRecord => {
      invRecord.itemLocations.forEach(itemLocation => {

        invRecord.assemblageRef.assemblage = invRecord.assemblageRef.identifier.concat(' ').concat(invRecord.assemblageRef.increment).concat(' ')
          .concat(invRecord.assemblageRef.instance).concat(' ').concat(invRecord.assemblageRef.subAssemblage);

        itemLocation.assemblageInventoryRecord = this.utilService.deepCopy(invRecord);
        itemLocation.assemblageItemStorageDisplay = itemLocation.itemStorage[0];
        // @ts-ignore
        itemLocation.locationRef = this.mapInventoryStorageLocationRefDisplayText(itemLocation.locationRef);
        // @ts-ignore
        itemLocation.itemStorage[0].stratificationRef = this.mapStratificationRefDisplayText(itemLocation.itemStorage[0].stratificationRef);
        this.locationRecordsForDisplay.push(itemLocation);

        itemLocation.itemStorage[0].csvManufacturerDate = this.formatDateForCSV(itemLocation.itemStorage[0].manufacturerDate);
        itemLocation.itemStorage[0].csvExpirationDate = this.formatDateForCSV(itemLocation.itemStorage[0].expirationDate);
        itemLocation.itemStorage[0].csvRevisedExpirationDate = this.formatDateForCSV(itemLocation.itemStorage[0].revisedExpirationDate);
        itemLocation.itemStorage[0].csvAcquisitionDate = this.formatDateForCSV(itemLocation.itemStorage[0].acquisitionDate);


      });
    });

    this.setSupplyOrEquipment();

    if (this.inventorySearchWrapperComponent) {
      this.inventorySearchWrapperComponent.populateDataList(this.allSupplyLocationRecords);
    }

    if (this.inventoryEquipmentSearchWrapper) {
      this.inventoryEquipmentSearchWrapper.populateDataList(this.allEquipmentLocationRecords);
    }
  }

  public onSelectAllSwitchClick(): void {
    this.assemblageService.displayMassUpdateAssemblageSearchSummaries.forEach(group => group['selected'] = this.isAllSelected);
  }

  public onSelectAllInventorySwitchClick(): void {
    if (this.isSupply) {
      this.displaySupplyLocationRecords.forEach(invItemLocation => invItemLocation['selected'] = this.isAllInventorySelected);

    } else {
      this.displayEquipmentLocationRecords.forEach(invItemLocation => invItemLocation['selected'] = this.isAllInventorySelected);
    }
  }

  public onSelectAllIncompleteFlagClick(): void {
    if (this.isSupply) {
      this.displaySupplyLocationRecords.forEach(invItemLocation => invItemLocation.itemStorage[0].incompleteFlag = this.isAllIncompleteFlags);
    } else {
      this.displayEquipmentLocationRecords.forEach(invItemLocation => invItemLocation.itemStorage[0].incompleteFlag = this.isAllIncompleteFlags);
    }
  }

  public getLocationOptions(id: string) {
    this.loadingStorageAreaLocations = true;
    this.locationApiService.getStorageLocationRefsByOrgId(id)
      .pipe(tap(() => this.loadingStorageAreaLocations = false),
        takeUntil(this.destroy$))
      .subscribe(refs => {
        this.inventoryStorageLocationRef = this.utilService.sortByName(refs, 'hierarchy')
          .map(ref => this.mapInventoryStorageLocationRefDisplayText(ref));
      });
  }

  public getStratificationOptions() {
    this.loadingStratificationRefs = true;
    this.assemblageLookupApiService.getStratificationRefs()
      .pipe(tap(() => this.loadingStratificationRefs = false),
        takeUntil(this.destroy$))
      .subscribe(refs => {
        this.stratificationRef = this.utilService.sortByName(refs, 'name')
          .map(ref => this.mapStratificationRefDisplayText(ref));
      });
  }

  private mapStratificationRefDisplayText(ref: InvStratificationRef) {
    if (ref && ref.name) {
      return {
        ...ref,
        displayText: `${ref.name}`
      };
    }
  }

  private mapInventoryStorageLocationRefDisplayText(ref: InventoryStorageLocationRef) {
    return {
      ...ref,
      displayText: `${ref.hierarchy}`
    };
  }

  public setSupplyOrEquipment() {
    if (this.isSupply && this.inventoryRecords) {
      this.supplyRecords = this.inventoryRecords.filter(record => {
        if (this.utilService.isNullOrUndefined(record.assemblageItemRef) || this.utilService.isNullOrUndefined(record.assemblageItemRef.commodityCodeRef.commodityType) || !record.assemblageItemRef.commodityCodeRef.commodityType.includes('Equipment')) {
          return true;
        } else {
          return false;
        }
      });

      this.allSupplyLocationRecords = this.locationRecordsForDisplay.filter(record => {
        if (this.utilService.isNullOrUndefined(record.assemblageInventoryRecord.assemblageItemRef.commodityCodeRef) ||
          this.utilService.isNullOrUndefined(record.assemblageInventoryRecord.assemblageItemRef.commodityCodeRef.commodityType)
          || !record.assemblageInventoryRecord.assemblageItemRef.commodityCodeRef.commodityType.includes('Equipment')) {
          return true;
        } else {
          return false;
        }
      });
    } else if (this.inventoryRecords) {
      this.equipmentRecords = this.inventoryRecords.filter(record => {
        if (this.utilService.isNullOrUndefined(record.assemblageItemRef) || this.utilService.isNullOrUndefined(record.assemblageItemRef.commodityCodeRef.commodityType) || record.assemblageItemRef.commodityCodeRef.commodityType.includes('Equipment')) {
          return true;
        } else {
          return false;
        }
      });

      this.allEquipmentLocationRecords = this.locationRecordsForDisplay.filter(record => {
        if (this.utilService.isNullOrUndefined(record.assemblageInventoryRecord.assemblageItemRef.commodityCodeRef) ||
          this.utilService.isNullOrUndefined(record.assemblageInventoryRecord.assemblageItemRef.commodityCodeRef.commodityType)
          || record.assemblageInventoryRecord.assemblageItemRef.commodityCodeRef.commodityType.includes('Equipment')) {
          return true;
        } else {
          return false;
        }
      });
    }
  }

  public applyChanges() {
    let markedRecords = [];

    if (this.isValidForApplyChanges()) {
      if (this.isSupply) {
        this.supplyRecords.forEach(supplyRecord => {
          markedRecords = markedRecords.concat(supplyRecord.itemLocations.filter(supplyRecord => supplyRecord.selected));
        });

        markedRecords.forEach(record => {

          if (this.massLocationRef && this.massLocationRef.name) {
            record.locationRef = this.massLocationRef;
          }

          if (this.massStratificationRef) {
            record.itemStorage[0].stratificationRef = this.massStratificationRef;
          }

          if (this.massManufacturerName) {
            record.itemStorage[0].manufacturerName = this.massManufacturerName;
          }

          if (this.massManufacturerDate) {
            record.itemStorage[0].manufacturerDate = this.massManufacturerDate;
            record.itemStorage[0].csvManufacturerDate = this.formatDateForCSV(this.massManufacturerDate);
          }

          if (this.massLotNumber) {
            record.itemStorage[0].lotNumber = this.massLotNumber;
          }

          if (this.massAuthorityForExtension) {
            record.itemStorage[0].authorityForExtension = this.massAuthorityForExtension;
          }

          if (this.massEmergencyUseAuthorization) {
            record.itemStorage[0].emergencyUseAuthorization = this.massEmergencyUseAuthorization;
          }

          if (this.massExpirationDate) {
            record.itemStorage[0].expirationDate = this.massExpirationDate;
            record.itemStorage[0].csvExpirationDate = this.formatDateForCSV(this.massExpirationDate);
          }

          if (this.massRevisedExpirationDate) {
            record.itemStorage[0].revisedExpirationDate = this.massRevisedExpirationDate;
            record.itemStorage[0].csvRevisedExpirationDate = this.formatDateForCSV(this.massRevisedExpirationDate);
          }
        });
      } else {
        this.equipmentRecords.forEach(equipmentRecord => {
          markedRecords = markedRecords.concat(equipmentRecord.itemLocations.filter(equipmentRecord => equipmentRecord.selected));
        });

        markedRecords.forEach(record => {
          if (this.massLocationRef && this.massLocationRef.name) {
            record.locationRef = this.massLocationRef;
          }

          if (this.massManufacturerName) {
            record.itemStorage[0].manufacturerName = this.massManufacturerName;
          }

          if (this.massModelNumber) {
            record.itemStorage[0].modelNumber = this.massModelNumber;
          }

          if (this.massMaintenanceActivity) {
            record.itemStorage[0].maintenanceActivity = this.massMaintenanceActivity;
          }

          if (this.massModelNumber) {
            record.itemStorage[0].modelNumber = this.massModelNumber;
          }

          if (this.massSerialNumber) {
            record.itemStorage[0].serialNumber = this.massSerialNumber;
          }
        });
      }

      this.clearFields();
    }
  }

  public isValidForApplyChanges(): boolean {
    let isValid: boolean = true;
    if (this.utilService.isFutureDate(this.massManufacturerDate)) {
      this.notificationService.errorMsg(`Manufacturer Date cannot be a future date.`);
      isValid = false;
    }
    return isValid;
  }

  public saveChanges() {
    this.incompleteFlagWarningMessages = [];

    if (this.isValidMassUpdate()) {
      if (this.isSupply) {
        this.supplyRecords.forEach(invRecord => {
          invRecord.itemLocations.forEach(location => {
            if (!location.itemStorage[0].incompleteFlag
              && !this.assemblageService.allowComplete(location, this.incompleteFlagWarningMessages, false, true, location.assemblageInventoryRecord.assemblageItemRef.expirationType)) {
              location.itemStorage[0].incompleteFlag = true;
            }
          });
        });
      } else {
        this.equipmentRecords.forEach(invRecord => {
          invRecord.itemLocations.forEach(location => {
            if (!location.itemStorage[0].incompleteFlag
              && !this.assemblageService.allowComplete(location, this.incompleteFlagWarningMessages, true, true, location.assemblageInventoryRecord.assemblageItemRef.expirationType)) {
              location.itemStorage[0].incompleteFlag = true;
            }
          });
        });
      }

      this.inventoryApiService.updateInventoryRecords(this.inventoryRecords)
        .pipe(takeUntil(this.destroy$))
        .subscribe((results) => {
          this.notificationService.successMsg(`The Assemblage Records have been updated.`);
        });

      if (!this.utilService.isArrayNullOrEmpty(this.incompleteFlagWarningMessages)) {
        this.incompleteFlagWarningMessageBox.showDialog();
      }
    }
  }

  public onCustomerSelection() {

  }

  private isValidMassUpdate() {
    let valid = true;
    let missingLocationRecords;

    if (this.isSupply) {
      missingLocationRecords = this.displaySupplyLocationRecords.filter(record => this.utilService.isNullOrUndefined(record.locationRef));
    } else {
      missingLocationRecords = this.displayEquipmentLocationRecords.filter(record => this.utilService.isNullOrUndefined(record.locationRef));
    }

    if (!this.utilService.isArrayNullOrEmpty(missingLocationRecords)) {
      valid = false;
      this.notificationService.errorMsg('Location is a mandatory field.');
    }

    if (this.isSupply) {
      if (!this.isValidSupply()) {
        valid = false;
      }
    } else  {
      if (!this.isValidEquipment()) {
        valid = false
      }
    }

    return valid;
  }

  private isValidSupply(): boolean {
    let isValid: boolean = true;
    this.supplyRecords.forEach(invRecord => {
      invRecord.itemLocations.forEach(location => {
        if (this.utilService.isFutureDate(location.itemStorage[0].manufacturerDate)) {
          this.notificationService.errorMsg('Manufacturer Date ' + this.dmlesDatePipe.transform(location.itemStorage[0].manufacturerDate) + ' cannot be a future date.');
          isValid = false;
        }
      });
    });
    return isValid;
  }

  private isValidEquipment(): boolean {
    let isValid: boolean = true;
    this.equipmentRecords.forEach(invRecord => {
      invRecord.itemLocations.forEach(location => {
        if (this.utilService.isFutureDate(location.itemStorage[0].manufacturerDate)) {
          this.notificationService.errorMsg('Manufacturer Date ' + this.dmlesDatePipe.transform(location.itemStorage[0].manufacturerDate) + ' cannot be a future date.');
          isValid = false;
        }
      });
    });
    return isValid;
  }

  private clearFields() {
    this.massLocationRef = null;
    this.massLotNumber = '';
    this.massManufacturerName = '';
    this.massManufacturerDate = null;
    this.massStratificationRef = null;
    this.massAuthorityForExtension = '';
    this.massExpirationDate = null;
    this.massRevisedExpirationDate = null;
    this.massEmergencyUseAuthorization = '';
    this.massMaintenanceActivity = '';
    this.massModelNumber = '';
    this.massSerialNumber = '';
  }

  public getIncompleteFlagWarningMessages(): string {
    return this.assemblageService.getIncompleteFlagWarningMessages(this.incompleteFlagWarningMessages);
  }

  public formatDateForCSV(date: Date): string {
    if (!this.utilService.isNullOrUndefined(date)) {
      const utilDate = new Date(date);
      if (utilDate) {
        const day = String(utilDate.getDate()).padStart(2, '0');
        const month = String(utilDate.getMonth() + 1).padStart(2, '0'); //January is 0!
        const year = utilDate.getFullYear();
        return month + '/' + day + '/' + year;
      }
    }
    return '';
  }
}
