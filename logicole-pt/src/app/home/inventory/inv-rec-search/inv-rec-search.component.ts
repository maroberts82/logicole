import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {LoggerService} from 'app/services/logger/logger.service';
import {SidePanelService} from '../../../services/side-panel.service';
import {InventoryService} from '../services/inventory.service';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {InvRecord} from '../models/inv-record.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcSearchFiltersComponent} from '@lc-common-components';
import {InventorySystem} from '../models/inv-system.model';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {InventoryApiService} from '../services/inventory-api.service';
import {UtilService} from '../../../services/util.service';
import {LocationService} from '../services/location.service';
import {LocationApiService} from '../services/location-api.service';
import {FacetConfigurationAndOptions} from '../../../models/facet-configuration-and-options.model';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchUtilityService} from '../../../services/search-utility.service';
import {SearchFilter} from '../../../models/search-filter.model';
import {SearchResult} from '../../../models/search-result.model';
import {PlanningService} from '../services/planning.service';
import {InvPlanning} from '../models/inv-planning.model';
import {LoginService, NotificationService} from '../../../services/core';
import {CurrentUserProfile} from '@lc-app-models';

@Component({
  selector: 'lc-inv-rec-search',
  templateUrl: 'inv-rec-search.component.html'
})

export class InvRecSearchComponent implements OnInit, OnDestroy {

  public inventoryOwners: InventorySystem[] = [];
  public searchingForInventoryOwners: boolean = false;
  public selectedInventoryOwnerOnInventorySearchView: InventorySystem = new InventorySystem();

  public searchInput: string = '';
  public searchButtonClicked: boolean = false;
  public searchOptionsCollapsed: boolean = false;
  // will take these out once fields are there
  public isControlledItem: boolean = false;
  public isHazardousMaterial: boolean = false;
  public isCriticalItem: boolean = false;
  public isCommingled: boolean = false;
  public dueInQuantity: number = 0;
  public dueOutQuantity: number = 0;

  public gettingInventoryRecords: boolean = false;
  public loadingDetails: boolean = false;
  public showInventorySystems: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('inventorySearchWrapper')
  public dataWrapper: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'inventorySearchWrapper',
    title: 'Inventory Search Results',
    titleIcon: 'fas fa-boxes',
    sortSettings: {
      sortFields: [
        {name: 'itemRef.shortItemDescription', label: 'Item Description'},
        {name: 'itemRef.enterpriseProductIdentifier', label: 'Enterprise Product ID'},
        {name: 'catalogRef.catalogItemIdentifier', label: 'Customer Item ID'},
        {name: 'itemRef.commodityType', label: 'Commodity Type'},
        {name: 'itemRef.manufacturer', label: 'Manufacturer'},
        {name: 'movingAverageCost', label: 'Price'},
        {name: 'unitOfInventory.name', label: 'Package Description'},
        {name: 'itemRef.isPreferredItem', label: 'Preferred'},
        {name: 'isControlledItem', label: 'Controlled'},
        {name: 'isCriticalItem', label: 'Critical'},
        {name: 'itemRef.isHazardous', label: 'Hazardous'},
        {name: 'isCommingled', label: 'Commingled'},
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
      {label: 'Preferred', name: 'itemRef.isPreferredItem', sortable: true, filterable: true, exportable: true},
      {label: 'Controlled', name: 'isControlledItem', sortable: true, filterable: true, exportable: true},
      {label: 'Critical', name: 'isCriticalItem', sortable: true, filterable: true, exportable: true},
      {label: 'Hazardous', name: 'itemRef.isHazardous', sortable: true, filterable: true, exportable: true},
      {label: 'Commingled', name: 'isCommingled', sortable: true, filterable: true, exportable: true},
      {label: 'Total On Hand', name: 'recordTotalOnHandBalance.onHandQuantity', sortable: true, filterable: true, exportable: true},
      {label: 'Due In', name: 'dueInQuantity', sortable: true, filterable: true, exportable: true},
      {label: 'Due Out', name: 'dueOutQuantity', sortable: true, filterable: true, exportable: true},

    ],
    showRefresh: true,
    exportSettings: {
      columns: [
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
          header: 'Preferred',
          fieldName: 'itemRef.isPreferredItem'
        },
        {
          header: 'Controlled',
          fieldName: 'isControlledItem'
        },
        {
          header: 'Critical',
          fieldName: 'isCriticalItem'
        },
        {
          header: 'Hazardous',
          fieldName: 'itemRef.isHazardous'
        },
        {
          header: 'Commingled',
          fieldName: 'isCommingled'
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
      fileName: 'InventorySearch',
      exportAsExcelCsv: true
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };

  private showAdvancedOptionsHeaderButton: LcHeaderButton = {
    actionId: 'showAdvancedOptions',
    text: '',
    icon: 'fas fa-tasks',
    tooltipSettings: {
      text: 'Show Advanced Options',
      placement: 'right',
      ariaLabel: 'Show Advanced Options'
    }
  };

  private hideAdvancedOptionsHeaderButton: LcHeaderButton = {
    actionId: 'hideAdvancedOptions',
    text: 'Cancel',
    icon: 'fas fa-times'
  };

  public inventoryRecordsSearchPagingSelections: Array<number> = [5, 10, 25, 50, 100];

  public searchFacets: Array<FacetConfigurationAndOptions> = [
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

  ];

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              public sidePanelService: SidePanelService,
              private locationService: LocationService,
              private locationApiService: LocationApiService,
              private planningService: PlanningService,
              private notificationService: NotificationService,
              public inventoryService: InventoryService,
              private inventoryApiService: InventoryApiService,
              public utilService: UtilService,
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
    this.subscribeToRefreshInventoryRecordsSearchData();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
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
          this.inventoryService.canPlanningBeHidden(system.inventoryPlanningConfiguration);
          this.inventoryService.canPackingBeHidden(system.inventoryPlanningConfiguration);
          this.inventoryService.setPlanningConfigurationOption(system.inventoryPlanningConfiguration);
        });
      this.setPlanningListBySystem(this.inventoryService.getCurrentSearchOrgId());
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

  public goToDetails(inventoryRecord: InvRecord) {

    this.loadingDetails = true;

    if (this.inventoryService.planningConfigurationOption === 'Location') {
      inventoryRecord.inventoryPlanning = new InvPlanning();
      inventoryRecord.itemLocations.map( location => {
        location.inventoryPlanning = new InvPlanning(this.inventoryService.setPlanningForItemLocations(inventoryRecord.id, location.itemLocationIdentifier));
      });
    } else if ( this.inventoryService.planningConfigurationOption === 'Item') {
      inventoryRecord.inventoryPlanning = new InvPlanning(this.inventoryService.setPlanningForRecords(inventoryRecord.id));
      inventoryRecord.itemLocations.map( location => {
        location.inventoryPlanning = new InvPlanning(inventoryRecord.inventoryPlanning);
      });
    }

    this.inventoryService.setSelectedInventoryRecord(inventoryRecord);

    this.inventoryService.invRecInformationSectionEditable = false;
    this.inventoryService.invRecItemLocationSectionEditable = false;
    this.inventoryService.invRecDemandPlanningInformationSectionEditable = false;

    this.navigationService.navigateTo(RouteConstants.INVENTORY_REC_DETAILS);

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

  public setPlanningListBySystem(currentSystemId: string) {
   this.inventoryService.planningRecords = [];
    this.planningService.getInventoryPlanningByInventorySystemRefId(currentSystemId)
      .pipe(takeUntil(this.destroy$))
      .subscribe((planningRec: InvPlanning[]) => {
        this.inventoryService.planningRecords = planningRec;
      });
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
