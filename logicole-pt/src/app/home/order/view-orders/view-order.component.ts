import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {ViewOrdersService} from './services/vieworders.service';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent, LcYesNoFilterComponent} from '@lc-common-components';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {UtilService} from '../../../services/util.service';
import {FacetConfigurationAndOptions} from '../../../models/facet-configuration-and-options.model';
import {FacetOption} from '@lc-app-models';
import {SidePanelService} from '../../../services/side-panel.service';
import {OrderItem} from './models/order-item.model';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchFilter} from '../../../models/search-filter.model';
import {SearchUtilityService} from '../../../services/search-utility.service';
import {LcSearchInputComponent} from '../../../common-components/lc-search-input/lc-search-input.component';
import {OrderHistorySearchType} from './models/order-history-search-type.enum';
import {LcNumberRangeInputComponent} from '../../../common-components/form-inputs/lc-number-range-input/lc-number-range-input.component';
import {StepType} from '../../../common-components/form-inputs/lc-number-range-input/step-type.enum';
import {LcDateRangeFilterComponent} from '../../../common-components/lc-search/lc-date-range-filter/lc-date-range-filter.component';
import {DmlesDatePipe} from '../../../pipes/dmles-date.pipe';

@Component({
  selector: 'app-view-order',
  templateUrl: 'view-order.component.html'
})

export class ViewOrderComponent implements OnInit, OnDestroy {
  public collapsedOrdersFlag: Array<boolean> = [];
  public displayOrders: Array<OrderItem> = [];
  public gettingOrders: boolean = false;
  public orders: Array<OrderItem> = [];
  public searchFacetsSelected: boolean = false;
  public facets: FacetOption[];
  public displaySearchType: string = OrderHistorySearchType.ACTIVE;
  public searchInput: string = '';
  public searchTypes: string[] = [];
  public searchButtonClicked: boolean = false;
  public fiscalYear: string;
  public stepType: number = StepType.Integer;
  public lowPrice: number;
  public highPrice: number;

  @ViewChild('datePlacedFilter', {static: true})
  public datePlacedFilter: SearchCriterion;

  @ViewChild('priceFilter', {static: true})
  public priceFilter: LcNumberRangeInputComponent;

  @ViewChild('isStandingOrderFilter', {static: true})
  public standingOrderFilter: LcYesNoFilterComponent;

  @ViewChild('orderItemResultsComponentWrapper')
  public orderItemResultsComponentWrapper: LcDataWrapperComponent;
  public orderItemResultsWrapperSettings: LcDataWrapperSettings = {
    id: 'orderItemResultsComponentWrapper',
    title: 'Due-In Items',
    titleIcon: 'fas fa-parachute-box',
    dataFields: [
      {name: 'documentNumber', label: 'Document Number', filterable: true, sortable: true},
      {name: 'orderInformationRef.orderIdentifier', label: 'Purchase Order Number', filterable: true, sortable: true},
      {name: 'orderInformationRef.callNumber', label: 'Call Number', filterable: true, sortable: true},
      {name: 'catalogPurchase.item.enterpriseProductIdentifier', label: 'Enterprise Product Identifier', filterable: true, sortable: false},
      {name: 'catalogPurchase.catalog.catalogItemIdentifier', label: 'Catalog Item Identifier', filterable: true, sortable: false},
      {name: 'catalogPurchase.catalog.sellerRef.sellerName', label: 'Supplier', filterable: true, sortable: true},
      {name: 'catalogPurchase.catalog.sellerProductIdentifier', label: 'Supplier Item Number', filterable: true, sortable: false},
      {name: 'catalogPurchase.catalog.itemRef.manufacturer', label: 'Manufacturer', filterable: true, sortable: true},
      {name: 'catalogPurchase.catalog.itemRef.manufacturerCatalogNumber', label: 'Catalog Number', filterable: true, sortable: false},
      {name: 'catalogPurchase.item.commodityType', label: 'Commodity Class', filterable: true, sortable: true},
      {name: 'price', label: 'Price', filterable: true, sortable: true},
      {name: 'datePlacedDisplay', label: 'Date Placed', filterable: true, sortable: false, dataType: 'date'},
      {name: 'orderInformationRef.datePlaced', label: 'Date Placed', filterable: false, sortable: true, dataType: 'date'},
      {name: 'remainingQuantity', label: 'Due-In Quantity', filterable: false, sortable: true}
    ],
    sortSettings: {
      sortDirection: '-',
      defaultSortField: 'orderInformationRef.datePlaced'
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: false
  };

  public orderItemResultsPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Buyer Name',
        aggregationIdentifier: 'buyerName',
        elasticSearchFieldName: 'buyerName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Supplier',
        aggregationIdentifier: 'sellerName',
        elasticSearchFieldName: 'sellerName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Packaging',
        aggregationIdentifier: 'packageUnitDescription',
        elasticSearchFieldName: 'packageUnitDescription',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Submitted By',
        aggregationIdentifier: 'createdBy',
        elasticSearchFieldName: 'createdBy',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Purchase Order Number',
        aggregationIdentifier: 'orderNumber',
        elasticSearchFieldName: 'orderNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Contract Number',
        aggregationIdentifier: 'contractNumber',
        elasticSearchFieldName: 'contractNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Call Number',
        aggregationIdentifier: 'callNumber',
        elasticSearchFieldName: 'callNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Enterprise Product Identifier',
        aggregationIdentifier: 'enterpriseProductIdentifier',
        elasticSearchFieldName: 'enterpriseProductIdentifier',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Equipment Nomenclature Text',
        aggregationIdentifier: 'equipmentNomenclatureText',
        elasticSearchFieldName: 'equipmentNomenclatureText',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Equipment Nomenclature Code',
        aggregationIdentifier: 'equipmentNomenclatureCode',
        elasticSearchFieldName: 'equipmentNomenclatureCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  @ViewChild('searchFiltersComponent', {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  @ViewChild(LcSearchInputComponent)
  public searchInputComponent: LcSearchInputComponent;

  @ViewChild('dateRangeFilter', {static: true})
  public dateRangeFilter: LcDateRangeFilterComponent;

  @ViewChild('numberRangeInput', {static: true})
  public numberRangeInput: LcNumberRangeInputComponent;
  public maxRecordInfoMessage: string = '';

  constructor(
              private logger: LoggerService,
              public sidePanelService: SidePanelService,
              private notificationService: NotificationService,
              public searchUtilityService: SearchUtilityService,
              private navigationService: StateNavigationService,
              public viewOrderService: ViewOrdersService,
              public utilService: UtilService,
              private datePipe: DmlesDatePipe
  ) {
    this.searchButtonClicked = false;
  }

  public ngOnInit() {
    this.getSearchTypes();
    this.subscribeToRefreshOrdersData();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getOrderItemSearchResults(){
    this.viewOrderService.selectedSearchType = this.displaySearchType;
    this.orders = [];
    this.displayOrders = [];
    this.gettingOrders = true;
    this.searchButtonClicked = true;
    this.viewOrderService.getOrderItemSearchResults(
      this.searchInput, this.buildSearchCriteria()
    )
      .pipe(finalize(() => {
        this.gettingOrders = false;
      }),
        takeUntil(this.destroy$))
      .subscribe(result => {
        this.orders = result.results;
        this.formatDatesForSort();
        if (result.aggregations) {
          this.processCatalogItemAggregations(result.aggregations);
        }
        this.evaluateRecordLimits(result.total, result.limit);
      });
  }

  public searchFacetsUpdated(facetOptions: FacetOption[]): void {
    this.facets = facetOptions;
    this.searchFacetsSelected = true;
    this.getOrderItemSearchResults();
  }

  private getSearchTypes(){
    Object.values(OrderHistorySearchType).forEach(value => {
      this.searchTypes.push(value);
    });
  }

  public onSearchTypeChange(searchType: string){
    if (this.displaySearchType !== searchType) {
      this.viewOrderService.selectedSearchType = searchType;
      this.displaySearchType = searchType;
      this.searchButtonClicked = false;
      this.searchFiltersComponent.reset();
      this.searchFacetsSelected = false;
      if (!this.utilService.isStringNullOrEmpty(this.searchInput)){
        this.onSearch(this.searchInput);
      }
    }
  }

  public onSearch(search?: string) {
    this.searchInput = search;
    if (!this.utilService.isStringNullOrEmpty(this.searchInput) || this.standingOrderFilter.isFilterRequired() || this.datePlacedFilter ||
      this.lowPrice || this.highPrice) {
      this.searchFacetsSelected = false;
      this.searchFiltersComponent.reset();
      this.getOrderItemSearchResults();
    } else {
      this.notificationService.warningMsg('Please enter a valid search');
    }
  }

  public clearSearchInput() {
    this.searchButtonClicked = false;
    this.searchInput = '';
    this.searchFiltersComponent.reset();
    this.destroy$.next();
  }

  public goToDisplayOrderItems(){
    this.displayOrders = this.utilService.deepCopy(this.orders);
    if (this.orderItemResultsComponentWrapper) {
      this.orderItemResultsComponentWrapper.populateDataList(this.displayOrders);
    }
  }

  public goToDetail(orderItem) {
    this.viewOrderService.getOrderItem(orderItem)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        this.navigationService.navigateToStateWithDataParameters(RouteConstants.ORDER_VIEW_DETAIL, {backToPage: 'orderHistory'}, false);
      });
  }

  public iconChange(i){
    this.collapsedOrdersFlag[i] = !this.collapsedOrdersFlag[i];
  }

  public dataDisplayUpdated(data: any): void {
    this.displayOrders = data.length ? data : [];
  }

  private loadActiveBuyerForCurrentUser(){
    this.getOrderItemSearchResults();
  }

  private subscribeToRefreshOrdersData() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.viewOrderService.refreshOrdersDataRequired$,
      this.loadActiveBuyerForCurrentUser.bind(this)
    );
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

    if (this.viewOrderService.selectedSearchType === OrderHistorySearchType.ACTIVE) {
      searchCriteria.push(
        {propName: 'remainingQuantity', propValues: [0], method: 'gt'}
      );
    }
    if (this.viewOrderService.selectedSearchType === OrderHistorySearchType.INACTIVE) {
      searchCriteria.push(
        {propName: 'remainingQuantity', propValues: [0], method: 'lte'}
      );
    }

    if (this.datePlacedFilter) {
      searchCriteria.push(this.datePlacedFilter);
    }

    if (this.lowPrice || this.highPrice) {
      const propertyValues: number[] = [];
      let minimum: number = 0;
      let maximum: number = 1000000;

      if (this.lowPrice) {
        minimum = this.lowPrice;
      }
      if (this.highPrice) {
        maximum = this.highPrice;
      }
      propertyValues.push(minimum);
      propertyValues.push(maximum);

      searchCriteria.push(
        {propName: 'price', propValues: propertyValues, method: 'between'}
      );
    }

    if (this.standingOrderFilter.isFilterRequired()) {
      searchCriteria.push(this.standingOrderFilter.buildFilter());
    }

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

  private formatDatesForSort(): void {
    for (const orderItem of this.orders) {
      if (!orderItem['datePlacedDisplay']) {
        orderItem['datePlacedDisplay'] = this.datePipe.transform(orderItem.orderInformationRef?.datePlaced);
      }
    }
    this.goToDisplayOrderItems();
  }

  private processCatalogItemAggregations(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, this.orders.length);
  }

  public onDatePlacedRangeChange(dateFilter: SearchCriterion): void {
    this.datePlacedFilter = dateFilter;
    this.getOrderItemSearchResults();
  }

  public clearDateRange(): void {
    this.dateRangeFilter.reset();
    this.datePlacedFilter = null;
    this.getOrderItemSearchResults();
  }

  public onFromPriceChange(lowPrice: number): void {
    this.lowPrice = lowPrice;
    this.getOrderItemSearchResults();
  }

  public onToPriceChange(highPrice: number): void {
    this.highPrice = highPrice;
    this.getOrderItemSearchResults();
  }

  public clearPriceRange(): void {
    this.numberRangeInput.reset();
    this.lowPrice = null;
    this.highPrice = null;
    this.getOrderItemSearchResults();
  }

  private evaluateRecordLimits(total: number, limit: number): void {
    if (total && limit && total > limit) {
      this.maxRecordInfoMessage = `${total} items found. Only ${limit} items have been returned. Please refine your search.`;
      this.notificationService.infoMsg(this.maxRecordInfoMessage);
    } else {
      this.maxRecordInfoMessage = '';
    }
  }

  public receiveItem() {
    this.notificationService.warningMsg('This functionality is not implemented');
    /*if (item.dueIn.hasAlerts && !item.dueIn.alertsAcknowledged) {
      this.notificationService.warningMsg('This item cannot be received until you acknowledge that you have read the Hazard, Alert or Recall notification.',
        'Notification has not been read',
        {positionClass: 'toast-top-center'});

    } else {
      if (this.isFormValid(this.inboundItemsProcessingForm, item)) {
        if (this.validateManifestQuantities(item)) {
          this.dueInService.addReceipt(item).pipe(takeUntil(this.destroy$)).subscribe(result => {
            if (result) {
              this.notificationService.successMsg('Item ' + item.dueIn.customerItemSourcing.itemSummary.longItemDescription + ' has been received.', 'Item Received',
                {positionClass: 'toast-top-center'});
              this.loadData();
            } else {
              this.notificationService.errorMsg('The item could not be received');
            }
          });
        }
      }
    } */
  }
}
