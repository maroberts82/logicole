import {Component, OnInit, OnDestroy, ViewChild, Input} from '@angular/core';
import {InventoryService} from '../services/inventory.service';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {StateService} from '@uirouter/angular';
import {LoggerService} from 'app/services/logger/logger.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {InvAccountabilityLog} from '../models/inv-accountability-log.model';
import {InvGainType} from '../models/inv-gain-type.model';
import {InvLossType} from '../models/inv-loss-type.model';
import {InvAccountabilityRecord} from '../models/inv-accountability-record.model';
import {InventorySystem} from '../models/inv-system.model';
import {InvDestructionMethod} from '../models/inv-destruction-method.model';
import {InvStratificationRef} from '../models/inv-stratification-ref.model';
import {LoginService, NotificationService} from '@lc-services/*';
import {InvItemStorage} from '../models/inv-item-storage.model';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../services/util.service';
import {InventoryApiService} from '../services/inventory-api.service';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {InvRecord} from '../models/inv-record.model';
import {LcDataWrapperSettings, LcDataWrapperComponent, LcSearchFiltersComponent, LcHeaderButton} from '@lc-common-components';
import {DmlesDatePipe} from '../../../pipes/dmles-date.pipe';
import {InventoryStorageLocation} from '../models/inventory-storage-location.model';
import {InventoryStorageLocationRef} from '../models/inventory-storage-location-ref.model';
import {ItemQuantity} from '../models/item.quantity.model';
import {AccountabilityApiService} from '../services/accountability-api.service';
import {AccountabilityService} from '../services/accountability.service';
import {LocationService} from '../services/location.service';
import {LocationApiService} from '../services/location-api.service';
import {SearchResult} from '../../../models/search-result.model';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchFilter} from '../../../models/search-filter.model';
import {CurrentUserProfile, Customer} from '@lc-app-models';
import {SidePanelService} from '../../../services/side-panel.service';
import {SearchUtilityService} from '../../../services/search-utility.service';
import {FacetConfigurationAndOptions} from '../../../models/facet-configuration-and-options.model';
import {SelectionModel} from '@angular/cdk/collections';
import {PermissionService} from '../../../services/permission.service';
import {InvItemLocation} from '../models/inv-item-location.model';
import {InvRecAccountabilityDetailsComponent} from './inv-rec-accountability-details/inv-rec-accountability-details.component';
import {Section} from '../../real-property/section/models/section.model';
import {SectionSummary} from '../../real-property/section/models/section-summary.model';
import {ProjectSummary} from '../../real-property/project/models/project-summary.model';
import {Project} from '../../real-property/project/models/project.model';
import {InvPlanning} from '../models/inv-planning.model';

@Component({
  selector: 'lc-inv-rec-accountability',
  templateUrl: 'inv-rec-accountability.component.html'
})
export class InvRecAccountabilityComponent implements OnInit, OnDestroy {



  public shortItemDesc: string;
  public searchingForInventoryOwners: boolean = false;
  public selection = new SelectionModel<any>(false, []);
  public isSelected: boolean = false;
  public showLocations: boolean = false;

  public lastAuditDate: Date = null;
  public isPreferredItem: boolean = false;
  public searchButtonClicked: boolean = false;
  public canShowViewSelectedItems: boolean = false;
  public isAdvancedOptionsEnabled: boolean = false;
  public isAllSelected: boolean = false;
  public testingGainRecord: boolean = false;
  public testingLossRecord: boolean = false;
  public testingDestructRecord: boolean = false;
  public testingTransferRecord: boolean = false;
  public testingCustomerReturnRecord: boolean = false;
  public testingCommercialReturnRecord: boolean = false;
  public stratificationRefsWithQuantities: InvStratificationRef[] = [];
  public lotNumbers: string[] = [];
  public selectedstratificationRefFrom: InvStratificationRef;
  public selectedstratificationRefTo: InvStratificationRef;
  public selectedInventoryOwnerOnInventorySearchView: InventorySystem = new InventorySystem();

  public serviceableQty: number;
  public inventoryOwners: InventorySystem[] = [];
  public searchInput: string = '';

  public minDate: Date = new Date('January 1, 1900 00:00:00');
  public gettingInventoryRecords: boolean = false;
  public collapsed: boolean = false;
  public showInventorySystems: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('inventorySearchWrapper', {static: false})
  public dataWrapper: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'inventorySearchWrapper',
    title: 'Inventory Search Results',
    titleIcon: 'fas fa-boxes',
    filterSettings: {
      fields: [
        'itemRef.shortItemDescription',
        'itemRef.enterpriseProductIdentifier',
        'catalogRef.catalogItemIdentifier',
        'itemRef.commodityType',
        'itemRef.manufacturer',
        'movingAverageCost',
        'unitOfInventory.name',
        // 'unitOfInventory.packageBase.qty',
        'isCriticalItem',
        'itemRef.isPreferredItem',
        'isControlledItem',
        'isHazardousMaterial',
        'recordTotalOnHandBalance.onHandQuantity',
        'dueInQuantity',
        'dueOutQuantity',
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'itemRef.shortItemDescription', label: 'Item Description'},
        {name: 'itemRef.enterpriseProductIdentifier', label: 'Enterprise Product ID'},
        {name: 'catalogRef.catalogItemIdentifier', label: 'Customer Item ID'},
        {name: 'itemRef.commodityType', label: 'Commodity Type'},
        {name: 'itemRef.manufacturer', label: 'Manufacturer'},
        {name: 'movingAverageCost', label: 'Price'},
        {name: 'unitOfInventory.name', label: 'Package Description'},
        // {name: 'unitOfInventory.packageBase.qty', label: 'Unit Qty'},
        {name: 'isCriticalItem', label: 'Critical'},
        {name: 'itemRef.isPreferredItem', label: 'Preferred'},
        {name: 'isControlledItem', label: 'Controlled'},
        {name: 'isHazardousMaterial', label: 'Hazardous'},
        {name: 'recordTotalOnHandBalance.onHandQuantity', label: 'On Hand'},
        {name: 'dueInQuantity', label: 'Due In'},
        {name: 'dueOutQuantity', label: 'Due Out'},
      ],
      defaultSortField: 'itemRef.shortItemDescription',
      sortDirection: ''
    },

    dataFields: [
      {label: 'Description', name: 'itemRef.shortItemDescription', sortable: true, filterable: true, exportable: true},
      {label: 'Enterprise Product ID', name: 'itemRef.enterpriseProductIdentifier', sortable: true, filterable: true, exportable: true},
      {label: 'Customer Item ID', name: 'catalogRef.catalogItemIdentifier', sortable: true, filterable: true, exportable: true},
      {label: 'Commodity Type', name: 'itemRef.commodityType', sortable: true, filterable: true, exportable: true},
      {label: 'Manufacturer', name: 'itemRef.manufacturer', sortable: true, filterable: true, exportable: true},
      {label: 'Price', name: 'movingAverageCost', sortable: true, filterable: true, exportable: true},
      {label: 'Package Description', name: 'unitOfInventory.name', sortable: true, filterable: true, exportable: true},
      {label: 'Critical', name: 'isCriticalItem', sortable: true, filterable: true, exportable: true},
      {label: 'Preferred', name: 'itemRef.isPreferredItem', sortable: true, filterable: true, exportable: true},
      {label: 'Controlled', name: 'isControlledItem', sortable: true, filterable: true, exportable: true},
      {label: 'Hazardous', name: 'isHazardousMaterial', sortable: true, filterable: true, exportable: true},
      {label: 'Total On Hand', name: 'recordTotalOnHandBalance.onHandQuantity', sortable: true, filterable: true, exportable: true},
      {label: 'Due In', name: 'dueInQuantity', sortable: true, filterable: true, exportable: true},
      {label: 'Due Out', name: 'dueOutQuantity', sortable: true, filterable: true, exportable: true},

    ],
    headerButtons: [],
    showRefresh: true,
    exportSettings: {
      columns: [
        {
          header: 'Select',
          fieldName: 'checkbox'
        },
        {
          header: 'Description',
          fieldName: 'itemRef.shortItemDescription'
        },
        {
          header: 'Enterprise Product ID',
          fieldName: 'itemRef.enterpriseProductIdentifier'
        },
        {
          header: 'Customer Item ID',
          fieldName: 'catalogRef.catalogItemIdentifier'
        },
        {
          header: 'Commodity Type',
          fieldName: 'itemRef.commodityType'
        },
        {
          header: 'Manufacturer',
          fieldName: 'itemRef.manufacturer'
        },
        {
          header: 'Price',
          fieldName: 'movingAverageCost'
        },
        {
          header: 'Package Description',
          fieldName: 'unitOfInventory.name'
        },
        {
          header: 'Critical',
          fieldName: 'isCriticalItem'
        },
        {
          header: 'Preferred',
          fieldName: 'isPreferredItem'
        },
        {
          header: 'Controlled',
          fieldName: 'isControlledItem'
        },
        {
          header: 'Hazardous',
          fieldName: 'isHazardousMaterial'
        },
        {
          header: 'Total On Hand Balance',
          fieldName: 'recordTotalOnHandBalance.onHandQuantity'
        },
        {
          header: 'Due In',
          fieldName: 'dueInQuantity'
        },
        {
          header: 'Due Out',
          fieldName: 'dueOutQuantity'
        },
      ],
      generateHeaders: true,
      fileName: 'InventorySearch',
      exportAsExcelCsv: true
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };

  private editInventoryItemsHeaderButton: LcHeaderButton = {
    text: 'Accountability Bulk Update',
    actionId: 'viewSelected',
    icon: 'fas fa-eye'
  };

  public inventoryRecordsSearchPagingSelections: Array<number> = [5, 10, 25, 50, 100];

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Price',
        aggregationIdentifier: 'price',
        elasticSearchFieldName: 'price',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Commodity Type',
        aggregationIdentifier: 'commodityType',
        elasticSearchFieldName: 'commodityType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Manufacturer',
        aggregationIdentifier: 'manufacturer',
        elasticSearchFieldName: 'manufacturer',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Package Description',
        aggregationIdentifier: 'packaging',
        elasticSearchFieldName: 'packaging',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },

  ];

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              public sidePanelService: SidePanelService,
              private locationService: LocationService,
              private locationApiService: LocationApiService,
              public notificationService: NotificationService,
              public inventoryService: InventoryService,
              private inventoryApiService: InventoryApiService,
              public utilService: UtilService,
              private permissionService: PermissionService,
              public searchUtilityService: SearchUtilityService,
              private loginService: LoginService) {


  }

  public ngOnInit() {
    const currUser: CurrentUserProfile = this.loginService.getCurrentUser();
    if (currUser.profile.nodeTypeRef.name === 'Site') {
      this.showInventorySystems = true;
    }
    this.inventoryService.statusSelection = this.inventoryService.ACTIVE;
    this.getOwners();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goToViewSelectedItems() {

    const itemIds: string[] = this.inventoryService.currentInventorySearchResults.filter(item => item['selected']).map(item => item.id);
    if (itemIds.length > 0) {
      this.inventoryService.pagedItemIds = itemIds;
    }

    this.inventoryService.selectedInventoryItems = [];
    for (let i: number = 0; i < this.inventoryService.currentInventorySearchResults.length; i++) {
      const inventoryItem: InvRecord = this.inventoryService.currentInventorySearchResults[i];
      if (inventoryItem.selected) {
        this.showLocations = true;
        // TODO: later will need to incorporate proper planning data.
        inventoryItem.inventoryPlanning = new InvPlanning();
        inventoryItem.itemLocations.forEach( location => { location.inventoryPlanning = new InvPlanning(); });
        this.inventoryService.selectedInventoryItems.push(inventoryItem);
      }
    }
    if (this.inventoryService.selectedInventoryItems.length > 0) {
      this.inventoryService.goToInventoryDetails(this.inventoryService.selectedInventoryItems[0].id);
    } else {
      this.notificationService.errorMsg('Please select at least one Inventory Item.');
    }
  }


  private getOwners() {
    this.searchingForInventoryOwners = true;
    this.inventoryService.inventorySystems = [];
    this.locationApiService.getInventorySystems().pipe(
      tap(() => {
        this.searchingForInventoryOwners = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((inventoryOwners: InventorySystem[]) => {
      this.locationService.inventorySystems = this.utilService.sortByName(inventoryOwners, 'name');
      this.locationService.getExportableData();
      // This is to populate the dropdown on the fulfillment pages
      if (this.locationService.selectedInventorySystemId === null || this.locationService.selectedInventorySystemId === undefined) {
        this.locationService.setFirstInventorySystemId();
      }
      this.inventoryOwners = this.locationService.inventorySystems;
      this.selectedInventoryOwnerOnInventorySearchView = this.inventoryOwners[0];
      // this.getInventoryRecords();
    });
  }

  public compareInventoryOwnersById(o1: InventorySystem, o2: InventorySystem) {
    return o1 && o2 ? o1.id === o2.id : o1 === o2;
  }

  public clearSearchInput() {
    this.searchInput = '';
    this.inventoryService.setCurrentSearchInput(this.searchInput);
    this.searchButtonClicked = false;
    this.resetSearchFilters();
  }

  public getInventoryRecords() {
    if (!this.selectedInventoryOwnerOnInventorySearchView) {
      return;
    }
    this.inventoryService.setCurrentSearchOrgId(this.selectedInventoryOwnerOnInventorySearchView.id);
    if (!this.utilService.isNullOrEmpty(this.inventoryService.getCurrentSearchOrgId())) {
      this.locationService.getInventorySystem(this.inventoryService.getCurrentSearchOrgId())
        .subscribe(system => {
          this.inventoryService.canPlanningBeHidden(system.materialOwnershipType);
          this.inventoryService.canPackingBeHidden(system.materialOwnershipType);
        });
    }
    this.gettingInventoryRecords = true;
    this.inventoryService.currentInventorySearchResults = [];
    const itemStatus = this.inventoryService.statusSelection;
    this.inventoryService.getInventoryRecordSearchResultsAndAggregations(
      this.searchInput,
      this.getNodeToSearchFor(),
      this.buildSearchCriteria(),
      itemStatus)
      .pipe(takeUntil(this.destroy$))
      .subscribe((response: SearchResult<InvRecord>) => {
        const result: InvRecord[] = response.results;
        this.inventoryService.processInventorySearchResults(result);
        this.dataWrapper.populateDataList(this.inventoryService.currentInventorySearchResults);
        if (response.aggregations) {
          this.updateSearchFilters(response.aggregations);
        }
        this.gettingInventoryRecords = false;
      });
  }

  public onSubmit(search?: string) {
    this.searchInventoryItems(search);
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'viewSelected':
        this.goToViewSelectedItems();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public trackInventoryItem(index: number, invRecord: InvRecord) {
    return invRecord.id;
  }

  public dataDisplayUpdated(data: any): void {
    this.inventoryService.currentInventorySearchResults = data.length ? data : [];
  }

  public setStatusFilter(status: string) {
    this.inventoryService.statusSelection = status;
    this.searchInventoryItems(this.searchInput);
  }

  private searchInventoryItems(search?: string) {
    if (search) {
      this.searchInput = search;
    } else {
      this.searchInput = '';
    }
    this.inventoryService.setCurrentSearchInput(this.searchInput);
    this.searchButtonClicked = true;
    this.resetSearchFilters();
    this.getInventoryRecords();
    this.canShowViewSelectedItems = this.permissionService.checkElements(ElementConstants.INVENTORY_VIEW);
    this.addHeaderButton(this.editInventoryItemsHeaderButton);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    this.wrapperSettings.headerButtons.push(lcHeaderButton);
  }

  private subscribeToRefreshInventoryRecordsSearchData() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.inventoryService.refreshInventoryRecordsSearchDataRequired$,
      this.getInventoryRecords.bind(this)
    );
  }

  public searchFacetsUpdated(): void {
    this.getInventoryRecords();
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

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
  }

  public resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  public onCheckboxChange(selected: boolean, item: InvRecord): void {
    this.inventoryService.currentInventorySearchResults.forEach(val => {
      if (val.id === item.id) {
          val.selected = true;
        this.showLocations = true;
        } else {
          val.selected = false;
        }
      });
    this.inventoryService.selectedInventoryRecord = item;
  }

  public toggleAllCheckboxes(selected: boolean): void {
    this.inventoryService.currentInventorySearchResults.forEach(item => {
      item.selected = selected;
    });
    // This is necessary to select the checkboxes on the other pages
    this.dataWrapper.populateDataList(this.inventoryService.currentInventorySearchResults);
  }

  private getNodeToSearchFor() {
    const currUser: CurrentUserProfile = this.loginService.getCurrentUser();
    let nodeId: string = '';
    if (currUser.profile.nodeTypeRef.name === 'Site') {
      nodeId = this.selectedInventoryOwnerOnInventorySearchView.nodeRef.id;
    } else {
      nodeId = currUser.profile.currentNodeRef.id;
    }
    return nodeId;
  }
}
