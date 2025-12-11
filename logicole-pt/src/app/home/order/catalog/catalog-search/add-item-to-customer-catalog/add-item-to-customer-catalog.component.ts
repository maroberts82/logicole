import {AfterViewInit, ChangeDetectorRef, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {CatalogSearchService} from '../services/catalog-search.service';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {MessageBoxConfiguration} from '@lc-app-models';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBox2Component} from '@lc-common-components';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {PackageUnit} from '../../../../abi-search/models/package-unit.model';
import {CatalogLookupService} from '../services/catalog-lookup.service';
import {FundingCategory} from '../../../../finance/models/funding-category.model';
import {Subject} from 'rxjs';
import { BuyerSellerAccountDTO } from 'app/home/order/models/buyer-seller-account-dto.model';
import { CartService } from 'app/home/order/cart/services/cart.service';
import { SellerService } from 'app/home/order/seller/services/seller.service';
import { CommodityCodeRef } from 'app/home/catalog/models/commodity-code-ref.model';
import { Item } from 'app/home/catalog/models/item.model';
import { Catalog } from 'app/home/catalog/models/catalog.model';
import { CatalogService } from 'app/home/catalog/catalog-management/services/catalog.service';
import {PackagingDetail} from '../../../../catalog/models/packaging-detail.model';
import {CatalogPurchase} from '../../../models/catalog-purchase.model';

@Component({
  selector: 'add-item-to-customer-catalog',
  templateUrl: './add-item-to-customer-catalog.component.html',
  styles: []
})
export class AddItemToCustomerCatalogComponent implements OnInit, OnDestroy, AfterViewInit {

  public loadingCommodityTypes: boolean = false;
  public selectedCommodityCodeRef: CommodityCodeRef = new CommodityCodeRef();
  public selectedFundingCategory: FundingCategory;
  public currentOrganizationIdentifier: string;
  public fundingCategoryList: Array<FundingCategory> = new Array<FundingCategory>();
  public loadingPackageUnit: boolean = false;
  public loadingSellers: boolean = false;
  public sellers: Array<BuyerSellerAccountDTO> = [];
  public seller: BuyerSellerAccountDTO = new BuyerSellerAccountDTO();
  public newItem: Item = new Item();
  public isPriceValueValid: boolean = true;
  public customerItemIdentifier: string = '';
  public newCustomerItemSourcing: CatalogPurchase = new CatalogPurchase();
  public nsnValue: string;
  public isFormReadOnly: boolean = false;
  public oneTimeBuy: boolean = false;
  public orderQuantity: number = 1;
  public orderPrice: number;
  public isPharmaceutical: boolean = false;
  public packageInfo: PackagingDetail = new PackagingDetail();
  public PAGE_SIZE: number = 15;
  public isItemAddedToCatalog: boolean = false;
  public packageUnits: Array<PackageUnit> = [];
  public nonCatalogSearchItem: CatalogPurchase = new CatalogPurchase();
  public brandGenericTypes: Array<any> = [
    'Brand',
    'Generic',
    'Non-drug',
    'Other'
  ];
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
    id: 'customerItemSourcingSearchWrapper',
    title: 'Suggested Items',
    titleIcon: 'fas fa-syringe',
    dataFields: [
      {
        name: 'itemSummary.longItemDescription',
        label: 'Description',
        filterable: false,
        sortable: true,
        exportable: false
      },
      {name: 'itemSummary.manufacturer', label: 'Manufacturer', filterable: false, sortable: true, exportable: false},
      {name: 'sellerRef.sellerName', label: 'Supplier', filterable: false, sortable: true, exportable: false},
      {name: 'packageUnitDescription', label: 'Packaging', filterable: false, sortable: false, exportable: false},
      {name: 'price', label: 'Price', filterable: false, sortable: true, exportable: false},
    ],
    showRefresh: false,
    headerButtons: [],
    sortSettings: {
      defaultSortField: 'itemSummary.longItemDescription'
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };

  @ViewChild('productForm') public productForm: NgForm;
  @ViewChild('supplierInfoForm') public supplierInfoForm: NgForm;
  @ViewChild('addNewSupplierInfoForm') public addNewSupplierInfoForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private stateNavigationService: StateNavigationService,
              public catalogSearchService: CatalogSearchService,
              public catalogLookupService: CatalogLookupService,
              public customerItemSourcingService: CatalogService,
              public cartService: CartService,
              private notificationService: NotificationService,
              private logger: LoggerService,
              public loginService: LoginService,
              private sellerService: SellerService,
              private utilService: UtilService,
              private arraySortPipe: ArraySortPipePipe,
              private cdr: ChangeDetectorRef) {
  }

  public ngOnInit() {
    this.loadSellers();
    this.getFundingCategories();
    this.loadPackageUnit();
    this.currentOrganizationIdentifier = this.loginService.getCurrentUser().profile.currentNodeRef.organizationIdentifier;
    this.populateProductDetailsAndResetNonCatalogItem();
    this.packageInfo.packageQuantity = 1;
  }

  public ngAfterViewInit() {
    if (this.stateNavigationService.isPreviousState(RouteConstants.ORDER_CATALOG.name) || this.stateNavigationService.isPreviousState(RouteConstants.ORDER_CATALOG_ITEM_DETAILS.name)) {
      setTimeout(() => {
        this.productForm.form.disable();
      });
    }
    this.cdr.detectChanges();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getFundingCategories() {
    this.loadingCommodityTypes = true;

    this.catalogLookupService.getFundingCategories().pipe
    (finalize(() => {
        this.loadingCommodityTypes = false;
      }),
      takeUntil(this.destroy$))
      .subscribe((result) => {
        this.fundingCategoryList = this.utilService.sortByName(result, 'name');
      });
  }

  public buildCustomerItemIdentifier(): string {
    this.customerItemIdentifier = '';
    if (!this.utilService.isStringNullOrEmpty(this.newItem.ndc)) {
      this.customerItemIdentifier = this.newItem.ndc;
    } else if (!this.utilService.isStringNullOrEmpty(this.newItem.manufacturerCatalogNumber)) {
      let catNum = this.newItem.manufacturerCatalogNumber.replace('^0+(?!$)', '');
      catNum = catNum.replace('[^a-zA-Z0-9]', '').trim();

      let manufacturerName;
      if (this.utilService.isStringNullOrEmpty(this.newItem.manufacturer)) {
        manufacturerName = 'NOT PROVIDED';
      } else {
        manufacturerName = this.newItem.manufacturer.replace('[^a-zA-Z0-9]', '').trim();
      }
      if (manufacturerName.length > 3) {
        this.customerItemIdentifier = manufacturerName.substring(0, 3) + catNum;
      } else {
        this.customerItemIdentifier = manufacturerName + catNum;
      }
    }
    return this.customerItemIdentifier;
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

  public pickCommodityType(fundingCategory: FundingCategory) {
    this.selectedFundingCategory = fundingCategory;
    this.selectedCommodityCodeRef = this.catalogLookupService.setCommodityCode(fundingCategory);

    if (this.isCommodityTypePharmacy()) {
      this.isPharmaceutical = true;
    } else {
      this.isPharmaceutical = false;
    }
  }

  public pickSupplier(supplier: BuyerSellerAccountDTO) {
    if (!this.utilService.isNullOrUndefined(supplier)) {
      this.seller = supplier;
    } else {
      this.seller = new BuyerSellerAccountDTO();
    }
  }

  public updatePackageUnit(unit: PackageUnit): void {
    if (!this.utilService.isNullOrUndefined(unit)) {
      this.packageInfo.packageUnit = unit.packText;
      if (this.packageInfo.packageQuantity !== null && this.packageInfo.packageUnit !== null) {
        this.packageInfo.packageUnitDescription = unit.packText + ' of ' + this.packageInfo.packageQuantity;
        this.newCustomerItemSourcing.catalog.sellerPackageUnit = unit.dodPackUnit;
        this.newCustomerItemSourcing.catalog.sellerPackageUnitText = unit.packText;
      }
    } else {
      this.packageInfo.packageUnit = null;
      this.packageInfo.packageUnitDescription = '';
    }
  }

  private createCustomerItemSourcing() {
    this.newCustomerItemSourcing.catalog.itemRef = this.nonCatalogSearchItem.catalog.itemRef;
    this.newCustomerItemSourcing.catalog.commodityCodeRef.commodityType = this.nonCatalogSearchItem.catalog.itemRef.commodityType;
    this.newCustomerItemSourcing.item.enterpriseProductIdentifier = this.nonCatalogSearchItem.item.enterpriseProductIdentifier;
    this.newCustomerItemSourcing.catalog.sellerRef.id = this.seller.sellerId;
    this.newCustomerItemSourcing.catalog.sellerRef.sellerName = this.seller.sellerName;
    this.newCustomerItemSourcing.catalog.sellerRef.sellerType = this.seller.sellerType;
    this.newCustomerItemSourcing.catalog.sellerRef.currentNodeId = this.seller.organizationId;
    this.newCustomerItemSourcing.catalog.sellerRef.externalIndicator = this.seller.isExternalIndicator;
    this.newCustomerItemSourcing.catalog.commodityCodeRef = this.selectedCommodityCodeRef;
    this.newCustomerItemSourcing.catalog.sellerPackageQuantity = this.packageInfo.packageQuantity;
    this.newCustomerItemSourcing.catalog.itemPackaging.packageUnitDescription = this.packageInfo.packageUnitDescription;
    this.newCustomerItemSourcing.catalog.price = this.orderPrice;
    this.newCustomerItemSourcing.item = this.newItem;
    this.newCustomerItemSourcing.item.commodityType = this.selectedCommodityCodeRef.type;
    this.newCustomerItemSourcing.catalog.catalogItemIdentifier = this.buildCustomerItemIdentifier();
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
    this.catalogLookupService.getBuyerSellerAccountListByBuyerId()
      .pipe(
        finalize(() => {
          this.loadingSellers = false;
        }),
        takeUntil(this.destroy$))
       .subscribe(result => {
          this.sellers = result;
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
    this.pickSupplier(this.seller);
  }

  private populateProductDetails(customerItemSourcing: Catalog){
    this.newItem.manufacturer = customerItemSourcing.itemRef.manufacturer;
    this.newItem.manufacturerCatalogNumber = customerItemSourcing.itemRef.manufacturerCatalogNumber;
    this.newItem.longItemDescription = customerItemSourcing.itemRef.longItemDescription;
    this.newItem.ndc = customerItemSourcing.itemRef.ndc;
    this.selectedCommodityCodeRef.type = customerItemSourcing.itemRef.commodityType;
  }

  public addToCustomerCatalog(){
    if (this.isFormValid(this.supplierInfoForm)) {
      this.createCustomerItemSourcing();
      // we are not saving item into customer catalog item
      this.newCustomerItemSourcing.item = null;
      this.isFormReadOnly = true;
      this.customerItemSourcingService.addCatalogRecord(this.newCustomerItemSourcing.catalog)
        .pipe(finalize(() => {
          }),
          takeUntil(this.destroy$))
        .subscribe(result => {
          this.isItemAddedToCatalog = true;
          const newCatalogPurchasing = new CatalogPurchase();
          newCatalogPurchasing.catalog = result;
          this.newCustomerItemSourcing = new CatalogPurchase(newCatalogPurchasing);
          this.notificationService.successMsg(newCatalogPurchasing.catalog.itemRef.longItemDescription + ' has been added to the customer catalog', 'Catalog Update', {positionClass: 'toast-top-center'});
        });
    }
  }

  public addToCart() {
    if (this.isFormValid(this.supplierInfoForm)) {
      this.isFormReadOnly = true;
      this.cartService.addNewItemToCart(this.newCustomerItemSourcing.catalog, this.orderQuantity)
        .pipe(finalize(() => {
          }),
          takeUntil(this.destroy$))
        .subscribe(result => {
          this.notificationService.successMsg(this.newItem.longItemDescription + ' has been created and added to the cart', 'Cart Update', {positionClass: 'toast-top-center'});
        });
    }
  }

  public updatePackageQuantity(quantity: number): void {
    this.packageInfo.packageQuantity = quantity;
    if (this.packageInfo.packageQuantity !== null && this.packageInfo.packageUnit !== null) {
      this.packageInfo.packageUnitDescription = this.packageInfo.packageUnit + ' of ' + this.packageInfo.packageQuantity;
    }
  }

  private populateProductDetailsAndResetNonCatalogItem(){
    this.nonCatalogSearchItem = this.catalogSearchService.selectedNonCatalogSearchItem;
    this.populateProductDetails(this.catalogSearchService.selectedNonCatalogSearchItem.catalog);
    this.catalogSearchService.setSelectedNonCatalogSearchItem(new CatalogPurchase());
  }

}
