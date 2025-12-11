import {AfterViewInit, ChangeDetectorRef, Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {SidePanelService} from '../../../../services/side-panel.service';
import {CatalogSearchService} from './services/catalog-search.service';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {BuyerService} from '../../../organization/organization-role-services-management/buyer/services/buyer.service';
import {OfferAggregation} from './models/offerAggregation.model';
import {OfferAggregationBucket} from './models/offerAggregationBucket.model';
import {FileManagerService} from '../../../../services/file-manager.service';
import {DomSanitizer} from '@angular/platform-browser';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {CatalogLookupService} from './services/catalog-lookup.service';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {GroupByPipe} from '../../../../pipes/group-by.pipe';
import {UtilService} from '../../../../services/util.service';
import {GroupedCatalogItem} from './models/grouped-catalog-item.model';
import {FacetConfigurationAndOptions} from '../../../../models/facet-configuration-and-options.model';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {SearchFilter} from '../../../../models/search-filter.model';
import {FacetOption} from '@lc-app-models';
import {InventoryService} from '../../../inventory/services/inventory.service';
import {CatalogSearchType} from './models/catalog-search-type.enum';
import {LcAddNewListMessageBoxComponent} from 'app/home/order/components/lc-add-new-list-message-box.component';
import {CartService} from 'app/home/order/cart/services/cart.service';
import {ListService} from 'app/home/order/lists/services/list.service';
import {Catalog} from 'app/home/catalog/models/catalog.model';
import {ItemService} from 'app/home/catalog/item-management/services/item.service';
import {CatalogService} from 'app/home/catalog/catalog-management/services/catalog.service';
import {CatalogLookupApiService} from './services/catalog-lookup-api.service';
import {Assemblage} from '../../../assemblage/models/assemblage.model';
import {AssemblageApiService} from '../../../assemblage/services/assemblage-api.service';
import {RouteAssemblageConstants} from '../../../assemblage/constants/route-assemblage.constants';
import {AssemblageRef} from '../../../assemblage/models/assemblage-ref.model';
import {Item} from '../../../catalog/models/item.model';
import {CatalogPurchase} from '../../models/catalog-purchase.model';
import {InventoryStorageLocationRef} from '../../../inventory/models/inventory-storage-location-ref.model';
import {LocationApiService} from '../../../inventory/services/location-api.service';
import {AssetReviewLocationsModel} from '../../../assemblage/models/asset-review-locations.model';
import {CatalogSummary} from '../../../catalog/catalog-management/models/catalog-summary.model';

@Component({
  selector: 'lc-order-catalog',
  templateUrl: './order-catalog.component.html'
})
export class CatalogComponent implements OnInit, OnDestroy, AfterViewInit {

  @Input() public application: string = '';
  @Input() public assemblage: Assemblage;
  public addingItemToCart: Array<boolean>;
  public addingItemToInventory: Array<boolean>;
  public catalogItems: Catalog[];
  public groupedCatalogItems: GroupedCatalogItem[];
  public currentView: string = 'List';
  public currentLimit: number = 250;
  public searchTypes: string[] = [];
  public displaySearchType: string = CatalogSearchType.CUSTOMER_CATALOG;
  public minOrderQuantity: number = 1;
  public maxOrderQuantity: number = 99999;
  public viewStates: Array<string> = [
    'List',
    'Card'
  ];
  @ViewChild('catalogSearchWrapper')
  public catalogSearchWrapper: LcDataWrapperComponent;
  public catalogSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'catalogSearchWrapper',
    title: 'Search Results',
    titleIcon: 'fas fa-syringe',
    dataFields: [
      {name: 'key.shortItemDescription', label: 'Description', filterable: true, sortable: true, exportable: true},
      {name: 'key.manufacturer', label: 'Manufacturer', filterable: true, sortable: true, exportable: true},
      {name: 'key.manufacturerCatalogNumber', label: 'Manufacturer Catalog Number', filterable: true, sortable: false, exportable: true},
      {name: 'key.enterpriseProductIdentifier', label: 'Enterprise Product Identifier', filterable: true, sortable: false, exportable: true},
    ],
    showRefresh: false,
    headerButtons: [],
    sortSettings: {
      defaultSortField: 'key.longItemDescription'
    },
    exportSettings: {
      columns: [
        {
          header: 'Seller Name',
          fieldName: 'selectedCatalogRecord.catalog.sellerRef.sellerName'
        },
        {
          header: 'Commodity Class',
          fieldName: 'selectedCatalogRecord.catalog.commodityClass.type'
        },
        {
          header: 'Buyer Name',
          fieldName: 'selectedCatalogRecord.catalog.buyerRef.name'
        },
        {
          header: 'Catalog Item Identifier',
          fieldName: 'selectedCatalogRecord.catalog.catalogItemIdentifier'
        },
        {
          header: 'Enterprise Product Identifier',
          fieldName: 'selectedCatalogRecord.catalog.itemRef.enterpriseProductIdentifier'
        },
        {
          header: 'Package Quantity',
          fieldName: 'selectedCatalogRecord.catalog.sellerPackageQuantity'
        },
        {
          header: 'Package Unit Description',
          fieldName: 'selectedCatalogRecord.catalog.sellerPackageUnitText'
        },
        {
          header: 'Price',
          fieldName: 'selectedCatalogRecord.catalog.price'
        },
      ],
      generateHeaders: true,
      fileName: 'catalogSearchResults',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 25
    }
  };
  public catalogSearchPagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public searchInput: string = '';
  public searchingForCatalogItems: boolean = false;
  public searchButtonClicked: boolean;
  public searchingForBuyers: boolean = false;
  public searchFacetsSelected: boolean = false;
  public selectedCatalogRecord: Catalog = new Catalog();
  public selectedCatalogSummary: CatalogSummary = new CatalogSummary();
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
        displayLabel: 'Package Unit Description',
        aggregationIdentifier: 'packageUnitDescription',
        elasticSearchFieldName: 'packageUnitDescription',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Commodity Class',
        aggregationIdentifier: 'commodityClass.type',
        elasticSearchFieldName: 'commodityClass.type',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Manufacturer',
        aggregationIdentifier: 'manufacturer',
        elasticSearchFieldName: 'itemRef.manufacturer',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Product Noun',
        aggregationIdentifier: 'productNoun',
        elasticSearchFieldName: 'itemRef.productNoun',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Product Type',
        aggregationIdentifier: 'productType',
        elasticSearchFieldName: 'itemRef.productType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('searchFiltersComponent', {static: false})
  public searchFiltersComponent: LcSearchFiltersComponent;

  @ViewChild('messageBox', { static: true })
  public messageBox: LcAddNewListMessageBoxComponent;
  public maxRecordInfoMessage: string = '';


  constructor(private cdr: ChangeDetectorRef,
              public sidePanelService: SidePanelService,
              public catalogSearchService: CatalogSearchService,
              public cartService: CartService,
              private notificationService: NotificationService,
              private logger: LoggerService,
              public buyerService: BuyerService,
              private fileManagerService: FileManagerService,
              private domSanitizer: DomSanitizer,
              private navigationService: StateNavigationService,
              public listService: ListService,
              public catalogLookupService: CatalogLookupService,
              public searchUtilityService: SearchUtilityService,
              private inventoryService: InventoryService,
              private groupBy: GroupByPipe,
              public utilService: UtilService,
              private itemService: ItemService,
              private catalogLookupApiService: CatalogLookupApiService,
              private assemblageApiService: AssemblageApiService,
              public locationApiService: LocationApiService,
              private catalogService: CatalogService) {
    this.searchButtonClicked = false;
  }

  public ngOnInit() {
    if (this.application === 'AM') {
      this.catalogSearchService.inventoryStorageLocationRefs = null;
      this.getCatalogItemsForAssemblage(false, false, false, 0, 0, 0);
    } else {
      this.loadLists();
      this.getSearchTypes();
      this.subscribeToRefreshCatalogData();
      if (this.catalogSearchService.selectedSearchType) {
        this.displaySearchType = this.catalogSearchService.selectedSearchType;
      }
      this.searchInput = '';
    }
  }

  public ngAfterViewInit() {
    // If we want to reload the same searchResults
    // This populates all the aggregations if you're returning to search
    if (this.navigationService.isPreviousState(RouteConstants.ORDER_CART.name)) {
      if (!this.utilService.isNullOrEmpty(this.catalogSearchService.searchInput)) {
        this.searchInput = this.catalogSearchService.searchInput;
        this.addingItemToCart = [];
        this.addingItemToInventory = [];
        this.searchButtonClicked = true;
      }
      this.processResults();
    }
    this.cdr.detectChanges();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addItemToCart(data: any, index) {
    this.addingItemToCart[index] = true;
    if ( this.application !== 'AM') {
      this.cartService.addNewItemToCart(data.selectedCatalogRecord.catalog, data.selectedCatalogRecord.orderQuantity)
        .pipe(finalize(() => {
            this.addingItemToCart[index] = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(result => {
          if (result) {
            this.notificationService.successMsg(data.selectedCatalogRecord.item.shortItemDescription +
              ' has been added to the cart', 'Cart Update');
          }
        });
    } else {
      this.cartService.addNewItemToCartForAssemblage(data.selectedCatalogRecord.catalog, data.selectedCatalogRecord.assemblageRef.id, data.selectedCatalogRecord.orderQuantity)
        .pipe(finalize(() => {
            this.addingItemToCart[index] = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(result => {
          if (result) {
            this.notificationService.successMsg(data.selectedCatalogRecord.item.shortItemDescription +
              ' has been added to the Assemblage Management cart', 'Assemblage Management Cart Update');
          }
        });
    }
  }

  public transferItem(data: any) {
    this.catalogSearchService.setSelectedNonCatalogSearchItem(new CatalogPurchase(data.selectedCatalogRecord));
    this.catalogSearchService.displayAssemblageAssetReviewLocationDetails = [];
    for (let inventoryRecord of data.selectedCatalogRecord.inventoryRecords) {
      for (const location of inventoryRecord.itemLocations) {
        if (location.itemStorage[0].stratificationRef.name === 'Assemblage Serviceable') {
          const model = new AssetReviewLocationsModel();
          model.itemLocationIdentifier = location.itemLocationIdentifier;
          model.inventoryRecordId = inventoryRecord.id;
          model.assemblage = inventoryRecord.assemblageRef.identifier + ' ' + inventoryRecord.assemblageRef.increment + ' ' + inventoryRecord.assemblageRef.instance + ' ' + inventoryRecord.assemblageRef.subAssemblage;
          model.customerItemIdentifier = inventoryRecord.catalogRef.catalogItemIdentifier;
          model.enterpriseProductIdentifier = inventoryRecord.itemRef.enterpriseProductIdentifier;
          model.itemDescription = inventoryRecord.itemRef.shortItemDescription;
          model.location = location.locationRef.name;
          model.stratificationRef = location.itemStorage[0].stratificationRef;
          model.lotNumber = location.itemStorage[0].lotNumber;
          model.manufacturerName = location.itemStorage[0].manufacturerName;
          model.manufacturerDate = location.itemStorage[0].manufacturerDate;
          model.expiredDate = location.itemStorage[0].expirationDate;
          model.revisedExpiredDate = location.itemStorage[0].revisedExpirationDate;
          model.authorityForExtension = location.itemStorage[0].authorityForExtension;
          model.emergencyUseAuthorization = location.itemStorage[0].emergencyUseAuthorization;
          model.allowQuantity = inventoryRecord.assemblageItemRef.minimumQuantityAllowance;
          model.onHandQuantity = location.itemStorage[0].onHandQty;
          this.catalogSearchService.displayAssemblageAssetReviewLocationDetails.push(model);
        }
      }
    }
    this.navigationService.navigateTo(RouteAssemblageConstants.ASSEMBLAGE_ASSET_INTERNAL_TRANSFER);
  }

  public addItemToInventory(data: GroupedCatalogItem) {
    if (data !== null && data.selectedCatalogRecord !== null) {
      this.inventoryService.createInventoryRecord(data.selectedCatalogRecord.catalog.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe((result) => {
            if (result) {
              this.notificationService.successMsg( result.itemRef.shortItemDescription +
                ' has been added to the inventory', 'Inventory Update');
            }
          }
        );
    }
  }

  public clearSearchInput() {
    this.searchButtonClicked = false;
    this.searchInput = '';
    this.searchFiltersComponent.reset();
    this.destroy$.next();
  }

  public createList(catalogRecord: CatalogPurchase){
    this.catalogSearchService.setSelectedCatalogItem(new CatalogPurchase(catalogRecord));
    this.messageBox.messageBoxOpen();
  }

  public catalogSearchDataDisplayUpdated(data: any): void {
    this.groupedCatalogItems = data.length ? data : [];
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];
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
    if (this.searchFiltersComponent) {
      const filters = this.searchFiltersComponent.buildFilters();
      filters.forEach(filter => searchFilters.push(filter));
    }
    return searchFilters;
  }

  public getAggregateSearchCatalogItem(): void {
    this.searchButtonClicked = true;
    this.searchingForCatalogItems = true;
    this.addingItemToCart = [];
    this.addingItemToInventory = [];


    this.catalogLookupService.getCatalogAndNonCatalogSearchResults(
        this.catalogSearchService.searchInput, this.displaySearchType,
        this.buildSearchCriteria()
      )
      .pipe(
        finalize(() => this.searchingForCatalogItems = false),
        takeUntil(this.destroy$))
      .subscribe(response => {
        if (this.searchButtonClicked) {  // This will be false if the user canceled the search
          this.catalogSearchService.catalogPurchaseItems = response.results;
          if (response.aggregations) {
            this.catalogSearchService.aggregations = response.aggregations;
          }
          this.processResults();
          this.evaluateRecordLimits(response.total, response.limit);

        }
      }
    );
  }

  public getCatalogItemsForAssemblage(showDeferredItems: boolean, showCriticalItems: boolean, showDatedOnlyItems: boolean, critical: number, nonCritical: number, targetAmount: number): void {
    this.searchButtonClicked = true;
    this.searchingForCatalogItems = true;
    this.addingItemToCart = [];
    this.addingItemToInventory = [];
    this.catalogSearchService.catalogPurchaseItems = [];

    this.assemblageApiService.getAssemblageReplenishmentItems(this.assemblage.id, showDeferredItems, showCriticalItems, showDatedOnlyItems, critical, nonCritical, targetAmount)
      .pipe(
        finalize(() => this.searchingForCatalogItems = false),
        takeUntil(this.destroy$))
      .subscribe(response => {
          this.catalogSearchService.catalogPurchaseItems = response.results;
          const assemblageRef = this.getAssemblageRef();
          this.processResults();
          for (const catalogPurchase of this.catalogSearchService.catalogPurchaseItems) {
            catalogPurchase.assemblageRef = assemblageRef;
            this.assemblageApiService.getAssemblageItemsByItemIdForInternalTransfer(catalogPurchase.item.id, assemblageRef.id)
              .pipe(
                finalize(() => this.searchingForCatalogItems = false),
                takeUntil(this.destroy$))
              .subscribe(response => {
                  catalogPurchase.inventoryRecords = response;
                }
              );
          }
        }
      );
    if (this.utilService.isNullOrUndefined(this.catalogSearchService.inventoryStorageLocationRefs)) {
      this.getLocationOptions(this.getAssemblageRef().customerNodeRef.id);
    }
  }

  public getLocationOptions(id: string) {
    this.locationApiService.getStorageLocationRefsByOrgId(id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(refs => {
        this.catalogSearchService.inventoryStorageLocationRefs = this.utilService.sortByName(refs, 'hierarchy')
          .map(ref => this.mapInventoryStorageLocationRefDisplayText(ref));
      });
  }

  private mapInventoryStorageLocationRefDisplayText(ref: InventoryStorageLocationRef) {
    return {
      ...ref,
      displayText: `${ref.hierarchy}`
    };
  }

  public getCatalogItemsByExpirationDateForAssemblage(expirationDateStart: Date, expirationDateEnd: Date, expirationDateDays: string, includeShortages: boolean): void {
    if (this.utilService.isNullOrUndefined(expirationDateStart) && this.utilService.isNullOrUndefined(expirationDateEnd) && this.utilService.isNullOrEmpty(expirationDateDays) ) {
      this.getCatalogItemsForAssemblage(false, false, false, 0, 0, 0);
    } else {
      if (this.isValid(expirationDateStart, expirationDateEnd, expirationDateDays)) {
        if (!this.utilService.isNullOrEmpty(expirationDateDays)) {
          expirationDateStart = new Date();
          expirationDateEnd = new Date();
          expirationDateEnd.setDate(expirationDateStart.getDate() + Number(expirationDateDays));
        } else {
          if (this.utilService.isNullOrUndefined(expirationDateStart)) {
            expirationDateStart = new Date();
          }
        }
        this.assemblageApiService.getAssemblageReplenishmentItemsByExpirationDate(this.assemblage.id, includeShortages, expirationDateStart, expirationDateEnd)
          .pipe(
            finalize(() => this.searchingForCatalogItems = false),
            takeUntil(this.destroy$))
          .subscribe(response => {
              this.catalogSearchService.catalogPurchaseItems = response.results;
              const assemblageRef = this.getAssemblageRef();
              this.catalogSearchService.catalogPurchaseItems.forEach(c => c.assemblageRef = assemblageRef);
              this.processResults();
            }
          );
      }
    }
  }

  private isValid(expirationDateStart: Date, expirationDateEnd: Date, expirationDateDays: string) {
    let valid = true;
    if (!this.utilService.isNullOrEmpty(expirationDateDays) && (!this.utilService.isNullOrUndefined(expirationDateStart) || !this.utilService.isNullOrUndefined(expirationDateEnd))) {
      valid = false;
      this.notificationService.errorMsg(`A date range is not allowed when Select Expires in Days is entered.`);
    } else if (this.utilService.isNullOrEmpty(expirationDateDays) && (!this.utilService.isNullOrUndefined(expirationDateStart) && this.utilService.isNullOrUndefined(expirationDateEnd))) {
      valid = false;
      this.notificationService.errorMsg(`If an Expiration Date Start is entered, an Expiration Date End is required.`);
    }
    return valid;
  }

  public getAssemblageRef() {
    const assemblageRef = new AssemblageRef();
    assemblageRef.id = this.assemblage.id;
    assemblageRef.identifier = this.assemblage.identifier;
    assemblageRef.increment = this.assemblage.increment;
    assemblageRef.subAssemblage = this.assemblage.subAssemblage;
    assemblageRef.instance = this.assemblage.instance;
    assemblageRef.description = this.assemblage.description;
    assemblageRef.buildControlNumber = this.assemblage.buildControlNumber;
    assemblageRef.associatedOrganizationRef = this.assemblage.associatedOrganizationRef;
    assemblageRef.managedByNodeRef = this.assemblage.managedByNodeRef;
    assemblageRef.customerNodeRef = this.assemblage.customerNodeRef;
    assemblageRef.displayAssociatedOrganization = this.assemblage.displayAssociatedOrganization;
    assemblageRef.externalReferenceNumber = this.assemblage.externalReferenceNumber;
    return assemblageRef;
  }

  public getGroupedItems(catalogPurchaseRecords: CatalogPurchase[]) {
    const groupedItems = this.groupBy.transform(catalogPurchaseRecords, 'catalog.itemRef.id');
    for (const group of groupedItems) {
      group.key = group.value[0].catalog.itemRef;
      // Set to preferredProduct if no preferredProduct set to only item
      const foundList = group.value.filter(cis => cis.preferredPurchaseRecord);
      if (foundList.length > 0) {
        group.selectedCatalogRecord = foundList[0];
      } else {
        group.selectedCatalogRecord = group.value[0];
      }
    }
    this.groupedCatalogItems = groupedItems;
  }

  public loadCatalogItemImage(catalogItem: Item) {
    if (catalogItem.productImages[0] && catalogItem.productImages.length > 0
      && catalogItem.productImages[0] === '/assets/images/imageNotAvailable.jpg') {
      const fileId = catalogItem.productImages[0];
      this.fileManagerService.download(fileId).pipe(takeUntil(this.destroy$)).subscribe(data => {
            const file = new Blob([data], {type: 'image/jpeg'});
            const fileURL = URL.createObjectURL(file);
          catalogItem.productImages[0] = this.domSanitizer.bypassSecurityTrustUrl(fileURL).toString();
          },
          error => {
            this.logger.debug(`Error retrieving item images: ${error}`);
            catalogItem.productImages[0] = '/assets/images/imageNotAvailable.jpg';
          }
      );
    }
  }

  private loadLists(){
    this.getWishLists();
  }

  private getWishLists() {
    this.listService.getWishLists().subscribe();
  }

  public goToCart(): void {
    this.navigationService.navigateTo(RouteConstants.ORDER_CART);
  }

  public goToCatalogItemDetails(item: GroupedCatalogItem) {
    this.catalogSearchService.sourcingOptions = item.value;
    this.catalogSearchService.selectedSourcing.catalog = new CatalogPurchase(item.selectedCatalogRecord).catalog;
    this.catalogSearchService.setSelectedNonCatalogSearchItem(new CatalogPurchase(item.selectedCatalogRecord));
    this.catalogService.selectedCatalogSummary = this.selectedCatalogSummary = this.utilService.deepCopy(item.selectedCatalogRecord?.catalog);
    this.catalogService.resetStates();
    this.itemService.getItemDetails(item.key.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.catalogSearchService.setSelectedItem(result);
        if (this.application === 'AM') {
          this.catalogSearchService.selectedSourcing.assemblageRef = this.getAssemblageRef();
        }
        this.navigationService.navigateTo(this.application === 'AM' ? RouteAssemblageConstants.ASSEMBLAGE_CATALOG_ITEM_DETAILS : RouteConstants.ORDER_CATALOG_ITEM_DETAILS);
      });
  }

  public onCustomerChange() {
    this.clearSearchInput();
    this.cartService.getCart('');
    this.getWishLists();
  }

  public onSearch(search?: string) {
    this.searchInput = search;
    if (!this.utilService.isStringNullOrEmpty(this.searchInput)) {
      this.catalogSearchService.searchInput = this.searchInput;
      if (this.searchFiltersComponent) {
        this.searchFiltersComponent.reset();
      }
      this.searchFacetsSelected = false;
      this.getAggregateSearchCatalogItem();
    } else {
      this.notificationService.warningMsg('Please enter a valid search');
    }
  }

  public pickCatalogRecord(selection: Catalog, catalogItem) {
    if (!this.utilService.isNullOrUndefined(selection)) {
      catalogItem.selectedCatalogRecord = selection;
    }else {
      catalogItem.selectedCatalogRecord = new Catalog();
    }
  }

  private processCatalogSearchResults(catalogPurchaseItems: CatalogPurchase[]): void {
    // This sets the text to be displayed in the lc-dropdown
    for (const catalogPurchaseRecord of catalogPurchaseItems) {
      if (catalogPurchaseRecord.catalog.sellerRef) {
        catalogPurchaseRecord.text = this.utilService.convertFloatToCurrency(catalogPurchaseRecord.catalog.price) + ' - ' + catalogPurchaseRecord.catalog.itemPackaging.packageUnitDescription
          + ', ' + catalogPurchaseRecord.catalog.sellerRef.sellerName;
      }
      if (this.application != 'AM') {
        catalogPurchaseRecord.orderQuantity = 1;
      }
    }
    // This groups the catalogPurchase per item
    this.getGroupedItems(this.catalogSearchService.catalogPurchaseItems);
    if (this.catalogSearchWrapper) {
      this.catalogSearchWrapper.populateDataList(this.groupedCatalogItems);
    }
    for (let i = 0; i < this.groupedCatalogItems.length; i++) {
      // This is for the spinner to show when adding item to cart
      this.addingItemToCart.push(false);
      this.addingItemToInventory.push(false);
      if (this.utilService.isNullOrUndefined(this.groupedCatalogItems[i].selectedCatalogRecord.item)){
        this.groupedCatalogItems[i].selectedCatalogRecord.item = new Item();
      }
      if (this.groupedCatalogItems[i].selectedCatalogRecord.item.productImages === undefined) {
        this.groupedCatalogItems[i].selectedCatalogRecord.item.productImages = [];
      }
      this.groupedCatalogItems[i].selectedCatalogRecord.item.productImages[0] = '/assets/images/imageNotAvailable.jpg';
    }

  }

  private processCatalogItemAggregations(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    if (this.searchFiltersComponent) {
      this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, this.catalogSearchService.catalogPurchaseItems.length);
    }
  }

  private processResults() {
    if (this.catalogSearchService.catalogPurchaseItems) {
      this.processCatalogSearchResults(this.catalogSearchService.catalogPurchaseItems);
    }
    if (this.catalogSearchService.aggregations) {
      this.processCatalogItemAggregations(this.catalogSearchService.aggregations);
    }

    // This selects any facets that were selected
    if (this.catalogSearchService.facets) {
      this.catalogSearchService.facets.forEach(facet => {
        // This adds the breadcrumb
        this.searchFiltersComponent.processFacetOption(facet);
        // This checks the checkbox
        this.searchFiltersComponent.setFacetOptionSelected(facet);
      });
    }
  }

  public createAggregation(values: Array<any>) {
    const aggregation: OfferAggregation = new OfferAggregation();
    aggregation.doc_count_error_upper_bound = 0;
    aggregation.sum_other_doc_count = 0;
    for (let i = 0; i < values.length; i++) {
      const bucket: OfferAggregationBucket  = new OfferAggregationBucket();
      bucket.key = (values[i]._id === null ? '' : values[i]._id);
      bucket.doc_count = values[i].count;
      aggregation.buckets.push(bucket);
    }
    return aggregation;
  }

  public searchFacetsUpdated(facetOptions: FacetOption[]): void {
    this.catalogSearchService.facets = facetOptions;
    console.log(facetOptions);
    this.searchFacetsSelected = true;
    this.getAggregateSearchCatalogItem();
  }

  private buildFilters(): Array<any> {
    const requestFilters = [];

    const facetFilters = this.searchFiltersComponent.buildFilters();
    facetFilters.forEach(filter => requestFilters.push(filter));

    return requestFilters;
  }

  private getSelectedBuyerOrgId() {
    let label: string = '';
    for (let i = 0; i < this.buyerService.buyerList.length; i++) {
      if (this.buyerService.selectedBuyerId === this.buyerService.buyerList[i].id) {
        label = this.buyerService.buyerList[i].organizationRef.name;
        break;
      }
    }
    return label;
  }

  private getCurrentNodeIdForCurrentBuyer() {
    let id: string = '';
    for (let i = 0; i < this.buyerService.buyerList.length; i++) {
      if (this.buyerService.selectedBuyerId === this.buyerService.buyerList[i].id) {
        id = this.buyerService.buyerList[i].organizationRef.id;
        break;
      }
    }
    return id;
  }
  private getIdForCurrentBuyer() {
    let id: string = '';
    for (let i = 0; i < this.buyerService.buyerList.length; i++) {
      if (this.buyerService.selectedBuyerId === this.buyerService.buyerList[i].id) {
        id = this.buyerService.buyerList[i].id;
        break;
      }
    }
    return id;
  }
  private getManagedByNodeRefForCurrentBuyer() {
    let id: string = '';
    for (let i = 0; i < this.buyerService.buyerList.length; i++) {
      if (this.buyerService.selectedBuyerId === this.buyerService.buyerList[i].id) {
        id = this.buyerService.buyerList[i].managedByNodeRef.organizationIdentifier;
        break;
      }
    }
    return id;
  }

  public trackById(index: number, catalogItem: any): string {
    return catalogItem.id;
  }

  private getSearchTypes(){
    Object.values(CatalogSearchType).forEach(value => {
      this.searchTypes.push(value);
    });
  }

  public onSearchTypeChange(searchType: string){
    this.catalogSearchService.selectedSearchType = searchType;
    this.displaySearchType = searchType;
    this.clearSearchInput();
    this.groupedCatalogItems = [];
    this.searchFiltersComponent.reset();
    this.searchFacetsSelected = false;
    if (!this.utilService.isStringNullOrEmpty(this.searchInput)){
      this.onSearch();
    }
  }

  public addItemToCustomerCatalog(data: any) {
    this.catalogSearchService.setSelectedNonCatalogSearchItem(data.selectedCatalogRecord);
    this.navigationService.navigateTo(RouteConstants.ADD_ITEM_TO_CUSTOMER_CATALOG);
  }

  private subscribeToRefreshCatalogData() {
    if (!this.utilService.isNullOrUndefined(this.catalogSearchService.searchInput)) {
      this.searchInput = this.catalogSearchService.searchInput;
    }
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.catalogService.refreshCustomerCatalogDataRequired$,
      this.onSearch.bind(this)
    );
  }

  private evaluateRecordLimits(total: number, limit: number): void {
    if (total && limit && total > limit) {
      this.maxRecordInfoMessage = `${total} items found. Only ${limit} items have been returned. Please refine your search.`;
      this.notificationService.infoMsg(this.maxRecordInfoMessage);
    } else {
      this.maxRecordInfoMessage = '';
    }
  }


}
