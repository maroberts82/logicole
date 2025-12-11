import {AfterViewChecked, ChangeDetectorRef, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {CatalogSearchService} from '../services/catalog-search.service';
import {NgControl, NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {Seller} from '@lc-seller-models';
import {MessageBoxConfiguration} from '@lc-app-models';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBox2Component} from '@lc-common-components';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {PackageUnit} from '../../../../abi-search/models/package-unit.model';
import {CatalogLookupService} from '../services/catalog-lookup.service';
import {FundingCategory} from '../../../../finance/models/funding-category.model';
import {Subject} from 'rxjs';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {OrderElementConstants} from 'app/home/order/constants/element.constants';
import {CartService} from 'app/home/order/cart/services/cart.service';
import {SellerService} from 'app/home/order/seller/services/seller.service';
import {CommodityCodeRef} from 'app/home/catalog/models/commodity-code-ref.model';
import {ItemRef} from '../../../../catalog/models/item-ref.model';
import {PackagingDetail} from '../../../../catalog/models/packaging-detail.model';
import {CatalogPurchase} from '../../../models/catalog-purchase.model';

@Component({
  selector: 'new-catalog-item',
  templateUrl: './new-catalog-item.component.html',
  styles: []
})
export class NewCatalogItemComponent implements OnInit, OnDestroy, AfterViewChecked {

  public loadingCommodityTypes: boolean = false;
  public selectedCommodityCodeRef: CommodityCodeRef = new CommodityCodeRef();
  //public selectedFundingCategory: CommodityCodeRef;
  public currentOrganizationIdentifier: string;
  //public fundingCategoryList: Array<FundingCategory> = new Array<FundingCategory>();
  public commodityList: Array<CommodityCodeRef> = new Array<CommodityCodeRef>();
  public loadingPackageUnit: boolean = false;
  public loadingSellers: boolean = false;
  public sellers: Array<Seller> = [];
  public seller: Seller = new Seller();
  public newItem: ItemRef = new ItemRef();
  public isPriceValueValid: boolean = true;
  public customerItemIdentifier: string = '';
  public newCatalogPurchaseRecord: CatalogPurchase = new CatalogPurchase();
  public sellerProductIdentifier: string = '';
  public nsnValue: string;
  public isFormReadOnly: boolean = false;
  public oneTimeBuy: boolean = false;
  public orderQuantity: number = 1;
  public orderPrice: number;
  public isPharmaceutical: boolean = false;
  public packageInfo: PackagingDetail = new PackagingDetail();
  public PAGE_SIZE: number = 15;
  public sellerCreateElement: string = OrderElementConstants.ORDER_SELLER_CREATE_NON;
  public searchingCatalog: boolean = false;
  public hasSearchExecuted: boolean = false;
  public isCISSelected: boolean = false;
  public searchResults: CatalogPurchase[] = [];
  public packageUnits: Array<PackageUnit> = [];
  public commodityTypes: Array<any> = [
    'Dental',
    'Laboratory',
    'Med/Surg',
    'Optometry',
    'Other',
    'Pharmaceutical',
    'Radiology'
  ];
  public packagingFormEditable: boolean = true;

  @ViewChild('editPackagingBarcodeDialog', {static: true})
  public editPackagingBarcodeDialog: LcMessageBox2Component;
  public editPackagingBarcodeDialogMessageConfig: MessageBoxConfiguration = {
    showButtons: 'showOkCancelButtons',
    parentCloseModal: true
  };

  @ViewChild('editPackagingNSNsDialog', {static: true})
  public editPackagingNSNsDialog: LcMessageBox2Component;
  public editPackagingNSNsDialogMessageConfig: MessageBoxConfiguration = {
    showButtons: 'showOkCancelButtons',
    parentCloseModal: true
  };

  @ViewChild('catalogSearchWrapper')
  public catalogSearchWrapper: LcDataWrapperComponent;
  public catalogSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'catalogSearchWrapper',
    title: 'Suggested Items',
    titleIcon: 'fas fa-syringe',
    dataFields: [
      {name: 'longDescription', label: 'Description', filterable: false, sortable: true, exportable: false},
      {name: 'itemRef.manufacturer', label: 'Manufacturer', filterable: false, sortable: true, exportable: false},
      {name: 'sellerRef.sellerName', label: 'Supplier', filterable: false, sortable: true, exportable: false},
      {name: 'itemPackaging.packageUnitDescription', label: 'Packaging', filterable: false, sortable: false, exportable: false},
      {name: 'price', label: 'Price', filterable: false, sortable: true, exportable: false},
    ],
    showRefresh: false,
    headerButtons: [],
    sortSettings: {
      defaultSortField: 'longDescription'
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };

  @ViewChild('productForm') public productForm: NgForm;
  @ViewChild('supplierInfoForm') public supplierInfoForm: NgForm;
  @ViewChild('addNewSupplierInfoForm') public addNewSupplierInfoForm: NgForm;
  @ViewChild('itemPriceInput') public itemPriceInput: NgControl;


  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private stateNavigationService: StateNavigationService,
              public catalogSearchService: CatalogSearchService,
              public catalogLookupService: CatalogLookupService,
              public cartService: CartService,
              private notificationService: NotificationService,
              private logger: LoggerService,
              public loginService: LoginService,
              private sellerService: SellerService,
              private utilService: UtilService,
              private arraySortPipe: ArraySortPipePipe,
              private cdr: ChangeDetectorRef) { }

  public ngOnInit() {
    this.packageInfo.packageQuantity = 1;
    this.hasSearchExecuted = false;
    this.sellerService.isRoutingBackFromSellerDetail = false;
    this.loadSellers();
    this.getFundingCommodityCodeRef();
    this.loadPackageUnit();
    this.currentOrganizationIdentifier = this.loginService.getCurrentUser().profile.currentNodeRef.organizationIdentifier;
    this.subscribeToAddSupplier();
    this.subscribeToRefreshSellersList();
  }

  public ngAfterViewChecked() {
    this.cdr.detectChanges();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getFundingCommodityCodeRef() {
    this.loadingCommodityTypes = true;
   this.cartService.getFundingCommodityCodeRef().pipe
    (finalize(() => {
        this.loadingCommodityTypes = false;
      }),
      takeUntil(this.destroy$))
      .subscribe((result) => {
        this.commodityList =  this.utilService.sortResults(result, 'name', true);
      });
  }

  public addToCart() {
    if (this.newOfferFormIsValid()) {
      if (this.searchResults.length === 1 && this.isItemEnteredAlreadyExist(this.searchResults[0])) {
        this.newCatalogPurchaseRecord = this.searchResults[0];
      }
      if (this.utilService.isStringNullOrEmpty(this.newCatalogPurchaseRecord.catalog.id)) {
        this.createPackagingForNewOffer();
        this.createCatalogRecord();
      }
      this.isFormReadOnly = true;
      const itemDesc: String = this.newItem.longItemDescription;
      this.cartService.addNewItemToCart(this.newCatalogPurchaseRecord.catalog, this.orderQuantity)
        .pipe(finalize(() => {
            this.isFormReadOnly = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(result => {
          this.notificationService.successMsg(itemDesc + ' has been created and added to the cart', 'Cart Update');
          });
    }
  }


  public buildCustomerItemIdentifier(): string {
    this.customerItemIdentifier = '';
    if (!this.utilService.isStringNullOrEmpty(this.newItem.ndc)) {
      this.customerItemIdentifier = this.newItem.ndc;
    } else if (!this.utilService.isStringNullOrEmpty(this.newItem.manufacturerCatalogNumber)) {
      const catNum = this.newItem.manufacturerCatalogNumber.replace(/[^a-zA-Z0-9]/g, '').trim();

      let manufacturerName;
      if (this.utilService.isStringNullOrEmpty(this.newItem.manufacturer)) {
        manufacturerName = 'NOT PROVIDED';
      } else {
        manufacturerName = this.newItem.manufacturer.replace(/[^a-zA-Z0-9]/g, '').trim();
      }
      if (manufacturerName.length > 3) {
        this.customerItemIdentifier = manufacturerName.substring(0, 3) + catNum;
      } else {
        this.customerItemIdentifier = manufacturerName + catNum;
      }
    }

    let sellerName: string;
    if (this.utilService.isStringNullOrEmpty(this.seller.sellerName)) {
      sellerName = 'NOT PROVIDED';
    } else {
      sellerName = this.seller.sellerName.replace(/[^a-zA-Z0-9]/g, '').trim();
    }
    if (sellerName.length > 3) {
      this.customerItemIdentifier += sellerName.substr(0, 3);
    } else {
      this.customerItemIdentifier += sellerName;
    }

    this.customerItemIdentifier += this.makeRandomString(6);

    return this.customerItemIdentifier;
  }

  private makeRandomString(length: number) {
    let result = '';
    const characters = 'ABCDEFGHJKMNPQRSTUVWXYZ23456789';
    const charactersLength = characters.length;
    for (let i = 0; i < length; i++) {
      result += characters.charAt(Math.floor(Math.random() * charactersLength));
    }
    return result;
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  public isCommodityTypePharmacy() {
    if (this.selectedCommodityCodeRef && this.selectedCommodityCodeRef.name.toLowerCase() === 'pharmaceutical') {
      return true;
    } else {
      return false;
    }
  }

  // public isItemEnteredAlreadyExist(cis: Catalog) {
  public isItemEnteredAlreadyExist(cis: CatalogPurchase) {
    let exists: boolean = false;
    // todo         cis.catalogPurchase.nsn === this.nsnValue &&  // has catalogPurchase removed this?
    if (cis.item.manufacturerCatalogNumber === this.newItem.manufacturerCatalogNumber &&
        cis.catalog.commodityCodeRef.type === this.selectedCommodityCodeRef.type &&
        cis.item.ndc === this.newItem.ndc &&
        cis.catalog.sellerRef.id === this.seller.id &&
        cis.catalog.price === this.orderPrice &&
        cis.catalog.sellerPackageUnit === this.packageInfo.packageUnit &&
        cis.catalog.sellerPackageQuantity === this.packageInfo.packageQuantity) {
      exists = true;
    }

    return exists;
  }

  public newOfferFormIsValid() {
    let isValid = false;
    if (this.isFormValid(this.productForm)
      && this.isFormValid(this.supplierInfoForm)) {
      isValid = true;
    }
    return isValid;
  }

  public createNewSupplier() {
    this.sellerService.createSeller();
    this.stateNavigationService.navigateTo(RouteConstants.ORDER_CATALOG_NEW_SUPPLIER);
  }

  public catalogSearchDataDisplayUpdated(data: any): void {
    this.searchResults = data.length ? data : [];
  }

  public onCatalogSelection(cis: CatalogPurchase) {
    // These fields are really just for PT purposes, newItem doesn't have to be populated.
    // It's the newCatalogPurchaseRecord that gets sent to the Cart
    this.newItem.manufacturer = cis.catalog.itemRef.manufacturer;
    this.newItem.manufacturerCatalogNumber = cis.catalog.itemRef.manufacturerCatalogNumber;
    this.selectedCommodityCodeRef = this.commodityList.filter((comodity) => comodity.name === cis.catalog.commodityCodeRef.name)[0];
    this.newItem.ndc = cis.catalog.itemRef.ndc;
    this.newItem.longItemDescription = cis.catalog.itemRef.longItemDescription;
    this.newItem.shortItemDescription = cis.catalog.itemRef.shortItemDescription;
    if (this.sellers.filter((seller) => seller.id === cis.catalog.sellerRef.id).length >0) {
      this.seller = this.sellers.filter((seller) => seller.id === cis.catalog.sellerRef.id)[0];
    } else {
      this.seller.id = cis.catalog.sellerRef.id;
      this.seller.sellerName = cis.catalog.sellerRef.sellerName;
      this.seller.sellerTypeRef.sellerType = cis.catalog.sellerRef.sellerType;
      this.seller.organizationIdentifier = cis.catalog.sellerRef.currentNodeId;
      this.seller.isExternal = cis.catalog.sellerRef.externalIndicator;
    }
    this.orderPrice = cis.catalog.price;
    this.packageInfo.packageUnit = cis.catalog.sellerPackageUnit;
    this.packageInfo.packageQuantity = cis.catalog.sellerPackageQuantity;
    this.packageInfo.packageUnitDescription = cis.catalog.itemPackaging.packageUnitDescription;
    this.oneTimeBuy = cis.oneTimeBuy;

    // This is what we need to actually send the item to the cart
    this.isCISSelected = true;
    this.newCatalogPurchaseRecord = new CatalogPurchase(cis);
  }

  public onClearCatalogSelection() {
    this.isCISSelected = false;
    this.newCatalogPurchaseRecord.catalog.id = '';
  }

  public pickCommodityType(commodityCode: CommodityCodeRef) {
    this.selectedCommodityCodeRef = commodityCode;

    if (this.isCommodityTypePharmacy()) {
      this.isPharmaceutical = true;
    } else {
      this.isPharmaceutical = false;
    }
  }

  public pickSeller(item: Seller) {
    if (!this.utilService.isNullOrUndefined(item) ) {
      this.seller = item;
    } else {
      this.seller = new Seller();
    }
    this.searchCatalog();
  }

  public searchCatalog() {
    // We want to clear out the ite
    this.onClearCatalogSelection();
    // This is because there might not be exact matches, it could be a variation
    const searchText = this.newItem.manufacturer;
    // If there's no SearchCriterion don't execute the search
    const searchCriterion =  this.buildNonCatalogSearchCriteria();
    if (searchCriterion.length > 0) {
      this.searchingCatalog = true;
      this.hasSearchExecuted = true;
      this.searchResults = [];
      this.cartService.getNonCatalogPurchaseSearchResults(searchText, searchCriterion)
        .pipe(takeUntil(this.destroy$))
        .subscribe((response) => {
          if (response.results.length > 0) {
            this.searchResults = response.results;
          }
          this.catalogLookupService.getCatalogSearch(searchText, this.buildCatalogSearchCriteria())
            .pipe(
              finalize(() => {
                this.searchingCatalog = false;
              }),
              takeUntil(this.destroy$))
            .subscribe((response2) => {
              if (response2.results.length > 0) {
                this.searchResults = this.searchResults.concat(response2.results);
              }
              if (this.searchResults.length > 0) {
                this.catalogSearchWrapper.populateDataList(this.searchResults);
              }
            });
        });
    }
  }

  public updatePackageQuantity(quantity: number): void {
    this.packageInfo.packageQuantity = quantity;
    if (this.packageInfo.packageQuantity !== null && this.packageInfo.packageUnit !== null) {
      this.packageInfo.packageUnitDescription = this.packageInfo.packageUnit + ' of ' + this.packageInfo.packageQuantity;
    }
    this.onClearCatalogSelection();
  }

  public updatePackageUnit(unit: PackageUnit): void {
    if (!this.utilService.isNullOrUndefined(unit)) {
      this.packageInfo.packageUnit = unit.packText;
      if (this.packageInfo.packageQuantity !== null && this.packageInfo.packageUnit !== null) {
        this.packageInfo.packageUnitDescription = unit.packText + ' of ' + this.packageInfo.packageQuantity;
      }
    } else {
      this.packageInfo.packageUnit = null;
      this.packageInfo.packageUnitDescription = '';
    }
    this.onClearCatalogSelection();
  }

  /*** Private Classes ****/
  private buildCatalogSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

    if (!this.utilService.isStringNullOrEmpty(this.newItem.manufacturerCatalogNumber)) {
      const searchCriterion: SearchCriterion = {
        propName: 'itemRef.manufacturerCatalogNumber',
        propValues: [this.newItem.manufacturerCatalogNumber],
        method: 'in'
      };
      searchCriteria.push(searchCriterion);
    }
    if (!this.utilService.isStringNullOrEmpty(this.nsnValue)) {
      const searchCriterion: SearchCriterion = {
        propName: 'itemRef.nsn',
        propValues: [this.nsnValue],
        method: 'in'
      };
      searchCriteria.push(searchCriterion);
    }
    if (!this.utilService.isStringNullOrEmpty(this.newItem.ndc)) {
      const searchCriterion: SearchCriterion = {
        propName: 'itemRef.ndc',
        propValues: [this.newItem.ndc],
        method: 'in'
      };
      searchCriteria.push(searchCriterion);
    }
    if (!this.utilService.isNullOrUndefined(this.seller) && !this.utilService.isStringNullOrEmpty(this.seller.id)) {
      const searchCriterion: SearchCriterion = {
        propName: 'seller',
        propValues: [this.seller.id],
        method: 'in'
      };
      searchCriteria.push(searchCriterion);
    }
    return searchCriteria;
  }

  private buildNonCatalogSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

    if (!this.utilService.isStringNullOrEmpty(this.newItem.manufacturerCatalogNumber)) {
      const searchCriterion2: SearchCriterion = {
        propName: 'item.manufacturerCatalogNumber',
        propValues: [this.newItem.manufacturerCatalogNumber],
        method: 'in'
      };
      searchCriteria.push(searchCriterion2);
    }
    if (!this.utilService.isStringNullOrEmpty(this.nsnValue)) {
      const searchCriterion2: SearchCriterion = {
        propName: 'item.nsn',
        propValues: [this.nsnValue],
        method: 'in'
      };
      searchCriteria.push(searchCriterion2);
    }
    if (!this.utilService.isStringNullOrEmpty(this.newItem.ndc)) {
      const searchCriterion2: SearchCriterion = {
        propName: 'item.ndc',
        propValues: [this.newItem.ndc],
        method: 'in'
      };
      searchCriteria.push(searchCriterion2);
    }
    if (!this.utilService.isNullOrUndefined(this.seller) && !this.utilService.isNullOrUndefined(this.seller.id) && !this.utilService.isStringNullOrEmpty(this.seller.id)) {
      const searchCriterion2: SearchCriterion = {
        propName: 'seller',
        propValues: [this.seller.id],
        method: 'in'
      };
      searchCriteria.push(searchCriterion2);
    }
    return searchCriteria;
  }

  private createCatalogRecord() {
    this.newCatalogPurchaseRecord.catalog.sellerRef.id = this.seller.id;
    this.newCatalogPurchaseRecord.catalog.sellerRef.sellerName = this.seller.sellerName;
    this.newCatalogPurchaseRecord.catalog.sellerRef.sellerType = this.seller.sellerTypeRef.sellerType;
    this.newCatalogPurchaseRecord.catalog.sellerRef.currentNodeId = this.seller.organizationIdentifier;
    this.newCatalogPurchaseRecord.catalog.sellerRef.externalIndicator = this.seller.isExternal;
    this.newCatalogPurchaseRecord.catalog.commodityCodeRef = this.selectedCommodityCodeRef;
    this.newCatalogPurchaseRecord.catalog.sellerPackageQuantity = this.packageInfo.packageQuantity;
    this.newCatalogPurchaseRecord.catalog.itemPackaging.packageUnitDescription = this.packageInfo.packageUnitDescription;
    this.newCatalogPurchaseRecord.catalog.sellerPackageUnit = this.packageInfo.packageUnit;
    this.newCatalogPurchaseRecord.catalog.price = this.orderPrice;
    this.newCatalogPurchaseRecord.catalog.longDescription = this.newItem.longItemDescription;
    this.newCatalogPurchaseRecord.catalog.shortDescription = this.newItem.longItemDescription;
    if (this.utilService.isStringNullOrEmpty(this.newItem.shortItemDescription)) {
      this.newItem.shortItemDescription = this.newItem.longItemDescription;
    }
    this.newCatalogPurchaseRecord.catalog.itemRef = this.newItem;
    this.newCatalogPurchaseRecord.catalog.itemRef.commodityType = this.selectedCommodityCodeRef.type;
    this.newCatalogPurchaseRecord.oneTimeBuy = this.oneTimeBuy;
    this.newCatalogPurchaseRecord.catalog.catalogItemIdentifier = this.buildCustomerItemIdentifier();
    this.newCatalogPurchaseRecord.catalog.sellerProductIdentifier = this.sellerProductIdentifier;
  }

  private createPackagingForNewOffer() {
    this.packageInfo.nsn.push(this.nsnValue);
    this.newCatalogPurchaseRecord.catalog.itemPackaging.nsn.push(this.nsnValue);
    this.newCatalogPurchaseRecord.catalog.itemPackaging.packageUnit = this.packageInfo.packageUnit;
    this.newCatalogPurchaseRecord.catalog.itemPackaging.packageQuantity = this.packageInfo.packageQuantity;
    this.newCatalogPurchaseRecord.catalog.itemPackaging.packageUnitDescription = this.packageInfo.packageUnitDescription;
  }

  private loadPackageUnit() {
    this.loadingPackageUnit = true;
    this.catalogSearchService.loadPackageUnit()
      .pipe(
        finalize(() => {
          this.loadingPackageUnit = false;
        }),
        takeUntil(this.destroy$))
      .subscribe((result) => {
        this.packageUnits  = this.arraySortPipe.transform(result, 'packText');
      });
  }

  private loadSellers() {
    this.loadingSellers = true;
    this.sellerService.getSellerListByTypes(['NON', 'CON'])
      .pipe(
        finalize(() => {
          this.loadingSellers = false;
        }),
        takeUntil(this.destroy$))
       .subscribe(result => {
          this.sellers = result;
          if (this.sellerService.isRoutingBackFromSellerDetail) {
            const seller = this.sellers.filter(seller => seller.id === this.sellerService.nonContractedSeller.id)[0];
            this.seller = seller;
            this.pickSeller(seller);
            this.buildCustomerItemIdentifier();
          }
        }
      );
  }

  private isFormValid(form: NgForm): boolean {
    if (form.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
      return false;
    }
    return true;
  }

  private setSupplier() {
    this.pickSeller(this.sellerService.currentSeller);
    this.sellers.push(this.sellerService.currentSeller);
  }

  private subscribeToAddSupplier() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.sellerService.sellerAdd$,
      this.setSupplier.bind(this));
  }

  private subscribeToRefreshSellersList() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.sellerService.sellerData$,
      this.loadSellers.bind(this));

  }

  public clearOrderInformationForm(){
    this.supplierInfoForm.reset();
    setTimeout(() => {
      this.packageInfo.packageQuantity = 1;
      this.packageInfo.packageUnitDescription = '';
      this.orderQuantity = 1;
    }, 500);

  }

}
