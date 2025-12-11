import {Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {UtilService} from '../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {CatalogItem} from '../../../models/catalog-item.model';
import {BuyerSellerAccountDTO} from '../../../../order/models/buyer-seller-account-dto.model';
import {CatalogService} from '../../services/catalog.service';
import {NgForm} from '@angular/forms';
import {PackageUnit} from '../../../../abi-search/models/package-unit.model';
import {PackagingDetail} from '../../../models/packaging-detail.model';
import {SelectSupplierPackagingComponent} from './select-supplier-packaging/select-supplier-packaging.component';
import {SellerRef} from '../../../../fulfillment/models/seller-ref.model';
import {SelectOrderNumberTypeComponent} from './select-order-number-type/select-order-number-type.component';
import {SourcingLookupService} from '../../services/sourcing-lookup.service';
import {SelectBuyerPackagingComponent} from './select-buyer-packaging/select-buyer-packaging.component';
import {SelectSupplierComponent} from './select-supplier/select-supplier.component';
import {LcSelectInputModel} from '../../../../../common-components/form-inputs/lc-select-input/lc-select-input.model';
import {PackageUnitApiService} from '../../../services/package-unit-api/package-unit-api.service';
import {Catalog} from '../../../models/catalog.model';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-catalog-sourcing-detail',
  templateUrl: './catalog-sourcing-detail.component.html'
})
export class CatalogSourcingDetailComponent implements OnInit, OnChanges {
  @Input() public inputId: string;
  @Input() public catalogItemRecord: CatalogItem;
  @Input() public isReadonly: boolean;
  @Output() public catalogItemRecordChange: EventEmitter<CatalogItem> = new EventEmitter<CatalogItem>();
  @Output() public cancelClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public saveClicked: EventEmitter<void> = new EventEmitter<void>();

  @ViewChild('catalogSourcingDetailForm') public catalogSourcingDetailForm: NgForm;

  public showEditButton: boolean = false;
  public showSaveCancelButtons: boolean = false;
  public isActiveSwitchDisabled: boolean = false;
  public isPreferredSourceDisabled: boolean = false;

  public authorizedSellers: Array<BuyerSellerAccountDTO> = [];
  public selectedSupplier: BuyerSellerAccountDTO;
  public selectedBuyerPackaging: PackagingDetail;
  public selectedSellerPackaging: PackageUnit;

  public labels: any = {};
  public readonlyValues: any = {};
  public hasCatalogSourcingEditPermission: boolean = false;

  constructor(private utilService: UtilService,
              private notificationService: NotificationService,
              private catalogService: CatalogService,
              private packageUnitApiService: PackageUnitApiService,
              private permissionService: PermissionService,
              private sourcingLookupService: SourcingLookupService) {
    this.labels = {
      supplier: 'Supplier',
      supplierItemIdentifier: 'Supplier Item Identifier',
      supplierItemIdentifierType: 'Supplier Item Identifier Type',
      price: 'Price',
      catalogPackaging: 'Catalog Packaging',
      supplierPackaging: 'Equivalent Supplier Packaging',
      leadTimeDays: 'Lead Time Days',
      pricingAgreementNumber: 'Pricing Agreement Number',
      isActive: 'Active',
      minimumOrderQuantity: 'Minimum Order Quantity',
      maximumOrderQuantity: 'Maximum Order Quantity',
      multipleOrderQuantity: 'Multiple Order Quantity',
      isPreferredSource:'Default Supplier'
    }
  }

  public ngOnInit(): void {
    this.showEditButton = this.isReadonly;
    this.showSaveCancelButtons = !this.isReadonly;
    this.hasCatalogSourcingEditPermission = this.permissionService.checkElements(ElementConstants.CATALOG_SOURCING_EDIT);
    if (this.hasCatalogSourcingEditPermission) {
      this.buildSellerList();
    }
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes['catalogItemRecord']) {
      const change = changes['catalogItemRecord'];
      if (change && !this.utilService.isNullOrUndefined(this.catalogItemRecord)) {
        const isNewRecord: boolean = this.utilService.isNullOrEmpty(this.catalogItemRecord.id);
        this.isActiveSwitchDisabled = isNewRecord;
        this.isPreferredSourceDisabled = isNewRecord;
        if (!this.isActiveSwitchDisabled) {
          this.isActiveSwitchDisabled = (this.catalogItemRecord.isPreferredSource === true);
        }
        this.showEditButton = this.isReadonly;
        this.showSaveCancelButtons = !this.isReadonly;
        this.setReadonlyValues();
      }
    }
  }

  public onEditButtonClicked(): void {
    this.setSelectedSupplier();
    this.setSelectedBuyerPackaging();
    this.setSelectedSellerPackaging();

    if (this.catalogItemRecord.isPreferredSource === true){
      this.isPreferredSourceDisabled = true;
    }
    else {
      this.isPreferredSourceDisabled = false;
    }

    this.showEditButton = false;
    this.isReadonly = false;
    this.showSaveCancelButtons = true;
  }

  public onSaveButtonClicked(): void {
    if (this.sourcingRecordIsValid()) {
      this.catalogService.getSellerRefFromBuyerSellerAccount(this.selectedSupplier)
        .subscribe((response) => {
          this.catalogItemRecord.itemPackaging = this.selectedBuyerPackaging;
          this.catalogItemRecord.sellerPackageUnit = this.selectedSellerPackaging.ansiPackUnit;
          this.catalogItemRecord.sellerPackageUnitText = this.selectedSellerPackaging.packText;
          this.catalogItemRecord.sellerPackageQuantity = 1;
          this.catalogItemRecord.sellerRef = response;
          this.catalogItemRecordChange.emit(this.catalogItemRecord);
          this.saveClicked.emit();
        });
    }
  }

  public onCancelButtonClicked(): void {
    this.cancelClicked.emit();
  }

  public onsupplierItemIdentifierKeyUp(): void {
    if (!this.utilService.isNullOrEmpty(this.catalogItemRecord.sellerProductIdentifier)) {
      this.catalogItemRecord.sellerProductIdentifier = this.catalogItemRecord.sellerProductIdentifier.toUpperCase().trim();
    }
  }

  public onsPricingAgreementNumberKeyUp(): void {
    if (!this.utilService.isNullOrEmpty(this.catalogItemRecord.pricingAgreementIdentifier)) {
      this.catalogItemRecord.pricingAgreementIdentifier = this.catalogItemRecord.pricingAgreementIdentifier.toUpperCase().trim();
    }
  }

  public onSupplierChanged(): void {

  }

  public onsupplierItemIdentifierChanged(): void {

  }

  public onSelectedBuyerPackagingChanged(buyerPackaging: PackagingDetail): void {
    if (!this.utilService.isNullOrUndefined(buyerPackaging)) {
      const packageUnit: string = buyerPackaging.packageUnit;
      const selectedPackagingUnit: PackageUnit = this.packageUnitApiService.getPackageUnitByAnsiPackUnit(packageUnit);
      this.selectedSellerPackaging = selectedPackagingUnit;
    }
  }

  public onPreferredSourceChanged(isPreferred: boolean): void {
    if (!this.utilService.isNullOrEmpty(this.catalogItemRecord.id)) {
      this.isActiveSwitchDisabled = (this.catalogItemRecord.isPreferredSource === true);
    } else {
      this.isActiveSwitchDisabled = true;
    }
  }

  public setReadonlyValues(): void {
    this.readonlyValues = {
      supplier: this.getSupplierName(),
      supplierItemIdentifierType: this.getSupplierItemType(),
      catalogPackaging: this.getBuyerPackaging(),
      supplierPackaging: this.getSupplierPackaging(),
      isActive: this.getActiveValue(),
      isPreferredSource:this.getPreferredSourceValue(),
    };
  }

  public getSupplierName(): string {
    let supplierName: string = '';
    if ((!this.utilService.isNullOrUndefined(this.catalogItemRecord)) &&
      (!this.utilService.isNullOrUndefined(this.catalogItemRecord.sellerRef))) {
      supplierName = this.catalogItemRecord.sellerRef.sellerName;
    }
    return supplierName;
  }

  public getSupplierItemType(): string {
    let supplierItemType: string = '';
    if (!this.utilService.isStringNullOrEmpty(this.catalogItemRecord.sellerProductIdentifierType)) {
      const key: string = this.catalogItemRecord.sellerProductIdentifierType;
      supplierItemType = this.sourcingLookupService.supplierIdentifierTypeMap.get(key);
    }
    return supplierItemType;
  }

  public getBuyerPackaging(): string {
    let buyerPackaging: string = '';
    if (!this.utilService.isNullOrUndefined(this.catalogItemRecord.itemPackaging)) {
      buyerPackaging = this.catalogItemRecord.itemPackaging.packageUnitDescription;
    }
    return buyerPackaging;
  }

  public getSupplierPackaging(): string {
    let supplierPackaging: string = '';
    if (!this.utilService.isStringNullOrEmpty(this.catalogItemRecord.sellerPackageUnitText)) {
      supplierPackaging = this.catalogItemRecord.sellerPackageUnitText;
    }
    return supplierPackaging;
  }

  public getActiveValue(): string {
    return ((this.catalogItemRecord.isActive === true) ? 'Yes' : 'No');
  }

  public getPreferredSourceValue(): string {
    return ((this.catalogItemRecord.isPreferredSource === true) ? 'Yes' : 'No');
  }

  private buildSellerList(): void {
    this.catalogService.getAuthorizedSellersForCurrentNode()
      .subscribe(response => {
        this.authorizedSellers = response;
      });
  }

  private setSelectedSupplier(): void {
    this.selectedSupplier = null;
    if (!this.utilService.isNullOrUndefined(this.authorizedSellers)) {
      const selectedSeller: string = this.catalogItemRecord.sellerRef.sellerName.toLowerCase();
      for (let i = 0; i < this.authorizedSellers.length; i++) {
        const seller: BuyerSellerAccountDTO = this.authorizedSellers[i];
        if (seller.sellerName.toLowerCase() === selectedSeller) {
          this.selectedSupplier = seller;
          break;
        }
      }
    }
  }

  private setSelectedBuyerPackaging(): void {
    this.selectedBuyerPackaging = null;

    let packagingDescription: string = null;
    if ((!this.utilService.isNullOrUndefined(this.catalogItemRecord)) &&
      (!this.utilService.isNullOrUndefined(this.catalogItemRecord.itemPackaging)) &&
      (!this.utilService.isNullOrUndefined(this.catalogItemRecord.itemPackaging.packageUnitDescription))) {
      packagingDescription = this.catalogItemRecord.itemPackaging.packageUnitDescription.toLowerCase();
    }
    if ((!this.utilService.isNullOrUndefined(this.catalogItemRecord.item)) &&
      (!this.utilService.isNullOrUndefined(this.catalogItemRecord.item.packaging))) {
      for (let i = 0; i < this.catalogItemRecord.item.packaging.length; i++) {
        const itemPackagingDescription: string = this.catalogItemRecord.item.packaging[i].packageUnitDescription.toLowerCase();
        if (packagingDescription === itemPackagingDescription) {
          this.selectedBuyerPackaging = this.catalogItemRecord.item.packaging[i];
          break;
        }
      }
    }
  }

  private setSelectedSellerPackaging(): void {
    this.selectedSellerPackaging = this.packageUnitApiService.getPackageUnitByAnsiPackUnit(this.catalogItemRecord.sellerPackageUnit);
  }

  private sourcingRecordIsValid() {
    let isValid = true;
    const validationErrorMessages: Array<string> = [];

    if (!this.validateForm(validationErrorMessages)) {
      isValid = false;
    }
    if (!isValid) {
      const htmlErrorString: string = '<b>Please correct the following errors before saving:</b><br/>' +
        this.utilService.formatErrorMessages(validationErrorMessages, true);
      this.notificationService.errorMsgWithHtml(htmlErrorString);
    }
    return isValid;
  }

  private validateForm(validationErrorMessages: Array<string>): boolean {
    let isValid: boolean = true;
    if (!this.supplierIsValid()) {
      validationErrorMessages.push('A Supplier must be specified.');
      isValid = false;
    }
    if (!this.supplierItemTypeIsValid()) {
      validationErrorMessages.push('A Supplier Item Type must be specified.');
      isValid = false;
    }
    if (!this.catalogPackagingIsValid()) {
      validationErrorMessages.push("Catalog Packaging must be specified.");
      isValid = false;
    }
    if (!this.equivalentSupplierPackagingIsValid()) {
      validationErrorMessages.push("Equivalent Supplier Packaging must be specified.");
      isValid = false;
    }
    if (this.catalogSourcingDetailForm.invalid) {
      this.utilService.getValidationErrorArray(this.catalogSourcingDetailForm.form).forEach((error) => {
        validationErrorMessages.push(error.errorMessage);
      });
      isValid = false;
    }
    return isValid;
  }

  private supplierIsValid(): boolean {
    let isValid: boolean = true;
    if ((this.utilService.isNullOrUndefined(this.selectedSupplier)) ||
      (this.utilService.isNullOrEmpty(this.selectedSupplier.sellerId)) ||
      (this.utilService.isNullOrEmpty(this.selectedSupplier.sellerName))) {
      isValid = false;
    }
    return isValid;
  }

  private supplierItemTypeIsValid(): boolean {
    let isValid: boolean = true;
    if (this.utilService.isNullOrEmpty(this.catalogItemRecord.sellerProductIdentifierType)) {
      isValid = false;
    }
    return isValid;
  }

  private catalogPackagingIsValid(): boolean {
    let isValid: boolean = true;
    if ((this.utilService.isNullOrUndefined(this.selectedBuyerPackaging)) ||
      (this.utilService.isNullOrEmpty(this.selectedBuyerPackaging.packageUnit))) {
      isValid = false;
    }
    return isValid;
  }

  private equivalentSupplierPackagingIsValid(): boolean {
    let isValid: boolean = true;
    if ((this.utilService.isNullOrUndefined(this.selectedSellerPackaging)) ||
      (this.utilService.isNullOrEmpty(this.selectedSellerPackaging.ansiPackUnit))) {
      isValid = false;
    }
    return isValid;
  }
}
