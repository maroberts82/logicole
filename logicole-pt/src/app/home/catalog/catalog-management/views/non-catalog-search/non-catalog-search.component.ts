import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcSearchFiltersComponent} from '@lc-common-components';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {PermissionService} from '../../../../../services/permission.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {InventoryService} from '../../../../inventory/services/inventory.service';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {CatalogSummary} from '../../models/catalog-summary.model';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {SearchFilter} from '../../../../../models/search-filter.model';
import {CatalogService} from '../../services/catalog.service';
import {ItemService} from '../../../item-management/services/item.service';
import {RouteConstants} from '@lc-constants/*';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'non-catalog-search',
  templateUrl: './non-catalog-search.component.html',
  styles: []
})
export class NonCatalogSearchComponent implements OnInit, OnDestroy {

  public searchOptionsCollapsed: boolean = false;
  public searchButtonClicked: boolean = false;
  public searchInput: string = '';
  public nonCatalogPurchaseIdCountMap: Map<string, number> = new Map<string, number>();
  public nonCatalogCustomerItemSourcingIds: Array<string> = new Array();
  public searchResultIds: Array<string> = new Array();
  public areNonCatalogSearchResultsLoading: boolean = false;
  public isAdvancedOptionsEnabled: boolean = false;
  public canShowViewSelectedCustomerItemSourcing: boolean = false;
  public isAllSelected: boolean = false;

  @ViewChild('nonCatalogSearchWrapper')
  public nonCatalogSearchWrapperComponent: LcDataWrapperComponent;
  public nonCatalogSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'nonCatalogSearchWrapper',
    title: 'Non-Catalog Purchases',
    titleIcon: 'fas fa-syringe',
    dataFields: [
      {name: 'sellerRef.sellerName', label: 'Supplier', filterable: true, sortable: true, exportable: true},
      {name: 'commodityCodeRef.type', label: 'Commodity Type', filterable: true, sortable: true, exportable: true},
      {name: 'buyerRef.name', label: 'Customer', filterable: true, sortable: true, exportable: true},
      {name: 'packageUnitDescription', label: 'Packaging', filterable: true, sortable: false, exportable: true},
      {name: 'price', label: 'Price', filterable: true, sortable: false, exportable: true},
      {name: 'item.longItemDescription', label: 'Item Description', filterable: true, sortable: false, exportable: true},
      {name: 'item.manufacturer', label: 'Manufacturer', filterable: true, sortable: true, exportable: true},
      {name: 'item.manufacturerCatalogNumber', label: 'Catalog Number', filterable: true, sortable: false, exportable: true},
      {name: 'oenTimeBuy', label: 'One-Time Buy', filterable: false, sortable: true, exportable: true},
    ],

    showRefresh: true,
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Item Description',
          fieldName: 'item.longItemDescription'
        },
        {
          header: 'Commodity Type',
          fieldName: 'commodityCodeRef.type'
        },
        {
          header: 'Supplier',
          fieldName: 'sellerRef.sellerName'
        },
        {
          header: 'Customer',
          fieldName: 'buyerRef.name'
        },
        {
          header: 'Packaging',
          fieldName: 'packageUnitDescription'
        },
        {
          header: 'Price',
          fieldName: 'price'
        },
        {
          header: 'One-Time Buy',
          fieldName: 'oneTimeBuy'
        },
      ],
      generateHeaders: true,
      fileName: 'catalogSummary',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };
  public nonCatalogSearchPagingSelections: Array<number> = [25, 50, 100, 200, 500];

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

  private viewSelectedSectionHeaderButton: LcHeaderButton = {
    text: 'View Selected',
    actionId: 'viewSelected',
    icon: 'fas fa-eye'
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

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Supplier Name',
        aggregationIdentifier: 'sellerName',
        elasticSearchFieldName: 'sellerRef.sellerName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Commodity Type',
        aggregationIdentifier: 'commodityCode',
        elasticSearchFieldName: 'commodityCodeRef.type',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Manufacturer',
        aggregationIdentifier: 'itemManufacturer',
        elasticSearchFieldName: 'item.manufacturer',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Customer',
        aggregationIdentifier: 'customer',
        elasticSearchFieldName: 'buyerRef.name',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
  ];

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private stateNavigationService: StateNavigationService,
              public catalogService: CatalogService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private logger: LoggerService,
              private utilService: UtilService,
              private itemService: ItemService,
              public sidePanelService: SidePanelService,
              private inventoryService: InventoryService,
              public searchUtilityService: SearchUtilityService) { }

  public ngOnInit() {
    this.subscribeToRefresh();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public togglePanel(): void {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  public searchFacetsUpdated(): void {
    this.getNonCatalogPurchaseSearchResults();
  }

  public clearSearchInput(): void {
    this.searchButtonClicked = false;
    this.searchInput = '';
    this.resetSearchFilters();
  }

  public getNonCatalogPurchaseSearchResults(): void{
    this.areNonCatalogSearchResultsLoading = true;
    this.catalogService.allCatalogSearchSummaries = [];
    this.catalogService.getNonCatalogPurchaseSearchResults(
      this.searchInput,
      this.buildSearchCriteria())
      .pipe(
        finalize(() => {
          this.getOrderCustomerItemSourcingIds();
        }),
        takeUntil(this.destroy$))
      .subscribe(response => {
          this.processSearchResponse(response);
        }
      );
  }

  public getOrderCustomerItemSourcingIds() {
    this.nonCatalogCustomerItemSourcingIds = [];
    this.searchResultIds = [];
    this.catalogService.allCatalogSearchSummaries.forEach(result => (this.searchResultIds.push(result.id)));
    this.catalogService.getOrderCatalogIds(this.searchResultIds)
      .pipe(
        finalize(() => {
          this.areNonCatalogSearchResultsLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(result => {
        this.nonCatalogCustomerItemSourcingIds = result;
        this.getNonCatalogPurchaseCount();
        }
      );
  }

  public getNonCatalogPurchaseCount() {
    this.nonCatalogPurchaseIdCountMap.clear();

    this.searchResultIds.forEach(id => {
      let count: number = 0;
      for (let i = 0; i < this.nonCatalogCustomerItemSourcingIds.length; i++) {
        if (this.nonCatalogCustomerItemSourcingIds[i] === id) {
          count++;
        }
      }
      this.nonCatalogPurchaseIdCountMap.set(id, count);
    });
  }

  public addCustomerCatalog(customerItemSourceSummary: CatalogSummary) {
    if (customerItemSourceSummary !== null && customerItemSourceSummary.id !== null) {
      this.notificationService.warningMsg('Coming Soon!');
    }
  }

  public addItemToCatalog(customerItemSourceSummary: CatalogSummary) {
    this.itemService.selectedItem = customerItemSourceSummary.item;
    this.catalogService.getCatalogById(customerItemSourceSummary.id).pipe(
      takeUntil(this.destroy$))
      .subscribe(response => {
          this.itemService.customerItemSourceCopy = response;
        }
      );
    this.itemService.setNewItemState();
    this.itemService.addingItemToCatalog = true;
    this.stateNavigationService.navigateTo(RouteConstants.ORDER_ADD_ITEM_TO_CATALOG);
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

    let searchCriterion: SearchCriterion = {
      propName: 'itemRef.id',
      propValues: [''],
      method: 'in'
    };
    searchCriteria.push(searchCriterion);
    searchCriterion = {
      propName: 'enterpriseSourcingRef.id',
      propValues: [''],
      method: 'in'
    };
    searchCriteria.push(searchCriterion);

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

  private processSearchResponse(response) {
    const customerItemSourcingSummaries = response.results;
    for (let i = 0; i < customerItemSourcingSummaries.length; i++) {
      this.catalogService.allCatalogSearchSummaries[i] = new CatalogSummary(customerItemSourcingSummaries[i]);
    }
    // this.sectionService.allSectionSummaries = this.stringArrayCaseInsensitiveSortPipe.transform(this.sectionService.allSectionSummaries, 'sectionName');
    this.nonCatalogSearchWrapperComponent.populateDataList(this.catalogService.allCatalogSearchSummaries);

    if (response.aggregations) {
      this.updateSearchFilters(response.aggregations);
    }
    this.catalogService.areCatalogSummariesLoading = false;
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
  }

  public executeSearch(search?: string): void {
    if (search) {
      this.searchInput = search;
    }
    this.searchButtonClicked = true;
    this.resetSearchFilters();
    this.getNonCatalogPurchaseSearchResults();

  }

  public resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  public nonCatalogSearchAllDataUpdated(data: any): void {
    this.catalogService.allCatalogSearchSummaries = data.length ? data : [];
  }

  public nonCatalogSearchDataDisplayUpdated(data: any): void {
    this.catalogService.displayedCatalogSearchSummaries = data.length ? data : [];
  }

  public getPurchaseCount(customerItemSourcingId: string): number {
    if (this.nonCatalogPurchaseIdCountMap.has(customerItemSourcingId)) {
      return this.nonCatalogPurchaseIdCountMap.get(customerItemSourcingId);
    } else { return 0; }
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'showAdvancedOptions':
        this.showAdvancedOptions();
        break;
      case 'hideAdvancedOptions':
        this.hideAdvancedOptions();
        break;
      case 'viewSelected':
        this.goToViewSelectedCustomerItemSourcing();
        break;
      // case 'setActive':
      //   this.goToSetRecordStatus('ACTIVE');
      //   break;
      // case 'setInactive':
      //   this.goToSetRecordStatus('INACTIVE');
      //   break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    if (this.canShowViewSelectedCustomerItemSourcing) {
      this.addHeaderButton(this.viewSelectedSectionHeaderButton);
    }

    // if (this.canSetActive) {
    //   this.addHeaderButton(this.setActiveHeaderButton);
    // }
    // if (this.canSetInactive) {
    //   this.addHeaderButton(this.setInactiveHeaderButton);
    // }

    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.removeHeaderButton(this.viewSelectedSectionHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.setActiveHeaderButton);
    this.removeHeaderButton(this.setInactiveHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.nonCatalogSearchWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.nonCatalogSearchWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    for (let i = 0; i < this.catalogService.allCatalogSearchSummaries.length; i++) {
      this.catalogService.allCatalogSearchSummaries[i].selected = selected;
    }

    // This is necessary to select the checkboxes on the other pages
    this.nonCatalogSearchWrapperComponent.populateDataList(this.catalogService.allCatalogSearchSummaries);
  }

  public goToViewSelectedCustomerItemSourcing() {
  //   this.catalogService.addingNewCustomerItemSourcingLikeSelectedCustomerItemSourcing = false;
  //   this.catalogService.selectedCustomerItemSourcingSearchSummaries = [];
  //   for (let i: number = 0; i < this.catalogService.allCustomerItemSourcingSearchSummaries.length; i++) {
  //     const catalogSummary: CustomerItemSourcingSummary = this.catalogService.allCustomerItemSourcingSearchSummaries[i];
  //     if (catalogSummary.selected) {
  //       this.catalogService.selectedCustomerItemSourcingSearchSummaries.push(catalogSummary);
  //     }
  //   }
  //   if (this.catalogService.selectedCustomerItemSourcingSearchSummaries.length > 0) {
  //     this.catalogService.currentCustomerItemSourcingPosition = 0;

  //     this.catalogService.retrieveCustomerItemSourcing(this.catalogService.selectedCustomerItemSourcingSearchSummaries
    //     [this.catalogService.currentCustomerItemSourcingPosition], true);
  //   } else {
  //     this.notificationService.errorMsg('Please select at least one customer item source.');
  //   }
  }

  public trackActiveCustomerItemSourcingSummary(index: number, customerItemSourcingSearchSummary: CatalogSummary) {
    return customerItemSourcingSearchSummary.enterpriseProductIdentifier;
  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.catalogService.catalogData$,
      this.getNonCatalogPurchaseSearchResults.bind(this));
 }
}
