import {
  Component,
  EventEmitter,
  forwardRef,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  Output,
  SimpleChanges
} from '@angular/core';
import {AbstractControl, ControlContainer, NG_VALIDATORS, NgForm, ValidationErrors} from '@angular/forms';
import {ItemService} from 'app/home/catalog/item-management/services/item.service';
import {Item} from 'app/home/catalog/models/item.model';
import {AbiRecordNavigationService} from 'app/home/jmlfdc-admin/abi-management/services/abi-record-navigation.service';
import {AbiTypeaheadApiService} from 'app/home/jmlfdc-admin/abi-management/services/abi-typeahead-api.service';
import {LoggerService} from '@lc-logger-service';
import {UnspscRecord} from '../../../../../jmlfdc-admin/abi-management/models/unspsc-record.model';
import {UtilService} from '../../../../../../services/util.service';
import {DropDownListsApiService} from '../../../../services/drop-down-lists-api/drop-down-lists-api.service';
import {ElementConstants, OrganizationConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {takeUntil} from 'rxjs/operators';
import {Observable, Subject} from 'rxjs';
import {LoginService, NotificationService} from '@lc-services/*';
import {FieldConflict} from '../../../../item-management/models/field-conflict.model';
import {ItemUpdateService} from '../../../../item-management/services/item-update.service';
import {ExpandCollapseEditService} from '../../form-controls/lc-expand-collapse-with-edit/services/expand-collapse-edit.service';
import {CatalogService} from '../../../../catalog-management/services/catalog.service';
import {RecordUpdateManagerService} from '../../../../services/record-update-manager/record-update-manager.service';
import {Business} from '../../../../models/business.model';
import {SearchInput} from '../../../../../../models/search-input.model';
import {BusinessApiService} from '../../../../services/business-api/business-api.service';
import {SearchResult} from '../../../../../../models/search-result.model';
import {BusinessRef} from '../../../../models/business-ref.model';
import {cloneDeep} from 'lodash';


@Component({
  selector: 'lc-basic-product-information',
  templateUrl: './basic-product-information.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class BasicProductInformationComponent implements OnInit, OnChanges, OnDestroy {
  public static readonly YES: string = 'Yes';
  public static readonly NO: string = 'No';
  // 'item', 'catalog', 'abi', 'sourcing'
  @Input() public pageDisplayMode: string = 'item';
  @Input() public item: Item;
  @Input() public isReadOnly: boolean;
  @Input() public isABiView: boolean = false;
  // @Input() public displayMode:string;
  public isMMCItem: boolean = false;
  @Output() public filesUpdated: EventEmitter<void> = new EventEmitter<void>();
  @Output() public enterpriseProductIdentifierUpdated: EventEmitter<string> = new EventEmitter<string>();
  @Output() public shortItemDescriptionChanged: EventEmitter<string> = new EventEmitter<string>();
  @Output() public longItemDescriptionChanged: EventEmitter<string> = new EventEmitter<string>();
  @Output() public basicCardUpdated: EventEmitter<Item> = new EventEmitter<Item>();

  public isMCRorNDCRequired: boolean = true;
  public selectedCriticalItemCategory: any = null;
  public labels: any = {};
  public showEditButton: boolean = false;
  public showSaveCancelButtons: boolean = false;
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private itemCopy: Item;

  public selectedBusiness: Business;
  public isBusinessLoading: boolean;

  public enterpriseItemManageBasicProductInformation: string = ElementConstants.CATALOG_ITEM_BASIC_PRODUCT_INFORMATION_UPDATE;
  public enterpriseItemManageIdentity: string = ElementConstants.CATALOG_ITEM_IDENTITY_UPDATE;
  public enterpriseItemCreate: string = ElementConstants.ITEM_CREATE;
  public hasEditPrivileges: boolean = false;
  public hasEditIdentityPrivileges: boolean = false;
  public hasEditCardPrivileges: boolean = false;
  public isAbiRecord: boolean = false;
  public isUnspscRequired: boolean = true;

  public userManagedByID:string;

  private currentlyLoadedBusinesses: Array<Business> = [];

  public readonlyValues: any = {
    hasExpirationDateStr: BasicProductInformationComponent.NO,
    isExtendableExpirationDateStr: BasicProductInformationComponent.NO,
    hasLotNumberStr: BasicProductInformationComponent.NO,
    hasManufactureDateStr: BasicProductInformationComponent.NO,
    isGreenProductStr: BasicProductInformationComponent.NO,
    isColdChainManagedStr: BasicProductInformationComponent.NO,
    isSterileStr: BasicProductInformationComponent.NO,
    isHazardousStr: BasicProductInformationComponent.NO
  };



  constructor(
    public itemService: ItemService,
    // public itemTypeAheadService: AbiTypeaheadApiService,
    public businessApiService: BusinessApiService,
    public abiRecordNavigationService: AbiRecordNavigationService,
    public dropDownListsApiService: DropDownListsApiService,
    public logger: LoggerService,
    public utilService: UtilService,
    protected permissionService: PermissionService,
    public notificationService: NotificationService,
    public itemUpdateService: ItemUpdateService,
    public expandCollapseEditService: ExpandCollapseEditService,
    private loginService: LoginService

  ) {
    this.labels = {
      enterpriseProductIdentifier: 'Enterprise Product Identifier',
      enterpriseProductIdentifierType: 'Enterprise Product Identifier Type',
      productStatus: 'Product Status',
      businessRef: 'Business Ref',
      manufacturer: 'Manufacturer',
      manufacturerCatalogNumber: 'Manufacturer Catalog Number',
      ndc: 'National Drug Code (NDC)',
      secondaryProductIdentifiers: 'Secondary Product Identifiers',
      productImages: 'Product Images',
      productUrl: 'Product Uniform Resource Locator (URL)',
      productNoun: 'Product Noun',
      productType: 'Product Type',
      unspscCode: 'UNSPSC Code',
      criticalItemCategoryRef: 'Critical Item Category',
      shortItemDescription: 'Short Item Description',
      longItemDescription: 'Long Item Description',

      hasExpirationDate: 'Has Expiration Date',
      isExtendableExpirationDate: 'Date Is Extendable',
      hasLotNumber: 'Has Lot Number',
      hasManufactureDate: 'Has Manufacturer Date',
      isGreenProduct: 'Green Product',
      isColdChainManaged: 'Cold Chain',
      isSterile: 'Sterile',
      isHazardous: 'Hazardous',

      unspscFamily: 'UNSPSC Family',
      unspscClass: 'UNSPSC Class',
      unspscCommodity: 'UNSPSC Commodity',
      unspscSegment: 'UNSPSC Segment',

      sterileNonsterile: 'Sterile/Nonsterile',
    };
  }

  public ngOnInit() {
    this.showEditButton = false;
    this.isAbiRecord = false;
    this.hasEditPrivileges = false;
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes['item']) {
      const change = changes['item'];
      if (change && !this.utilService.isNullOrUndefined(this.item)) {
        this.onItemChanged();
        this.logger.debug('after catalog changed, Basic Product Card showEditButton is ' + this.showEditButton);
      }
    }

    if (changes['pageDisplayMode']) {
      const change = changes['pageDisplayMode'];
      if (change && !this.utilService.isNullOrUndefined(this.pageDisplayMode)) {
        if (this.pageDisplayMode === 'item'){
          this.isUnspscRequired = true;
        } else {
          this.isUnspscRequired = false;
        }
      }
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setIsRequired(value) {
    this.isMCRorNDCRequired = (this.item.manufacturerCatalogNumber || this.item.ndc) ? false : true;

    if (!this.utilService.isNullOrEmpty(this.item.ndc)) {
      this.item.hasLotNumber = true;
      this.item.hasExpirationDate = true;
    } else {
      this.item.hasLotNumber = false;
      // this.item.hasExpirationDate = false;
    }
  }

  public setCriticalItemRef(value) {
    this.dropDownListsApiService.criticalItemCategoryList.forEach((listItem) => {
      if (listItem.value === value) {
        if (this.isABiView) {
          this.updateABiCriticalItemRef(listItem);
        } else {
          this.updateItemCriticalItemRef(listItem);
        }
      }
    });
  }

  public onUnspscRecordSelected(unspscRecord: UnspscRecord): void {
    if (this.isABiView) {
      this.abiRecordNavigationService.selectedRecord.unspscSegment = unspscRecord.segmentTitle;
      this.abiRecordNavigationService.selectedRecord.unspscFamily = unspscRecord.familyTitle;
      this.abiRecordNavigationService.selectedRecord.unspscClass = unspscRecord.classTitle;
      this.abiRecordNavigationService.selectedRecord.unspscCommodity = unspscRecord.commodityTitle;
    } else {
      this.item.unspscSegment = unspscRecord.segmentTitle;
      this.item.unspscFamily = unspscRecord.familyTitle;
      this.item.unspscClass = unspscRecord.classTitle;
      this.item.unspscCommodity = unspscRecord.commodityTitle;
    }
  }

  public getUnspscDisplayName(item: Item): string {
    let result: string = '';
    if (!this.utilService.isNullOrEmpty(item.unspscCode)) {
      result = item.unspscCode + ' - ';
      if (!this.utilService.isNullOrEmpty(this.item.unspscCommodity)) {
        result += this.item.unspscCommodity;
      } else if (!this.utilService.isNullOrEmpty(this.item.unspscClass)) {
        result += this.item.unspscClass;
      } else if (!this.utilService.isNullOrEmpty(this.item.unspscFamily)) {
        result += this.item.unspscFamily;
      } else {
        result += this.item.unspscSegment;
      }
    }
    return result;
  }

  public onDeviceCodeChanged(value: string): void {
    if (!this.utilService.isStringNullOrEmpty(this.item.deviceCode)) {
      this.item.deviceCode = this.item.deviceCode.toUpperCase();
    }
  }
  public onManufacturerCatalogNumberChanged(value: string): void {
    this.setIsRequired(value);
  }

  public onManufacturerCatalogNumberKeyUp(): void {
    if (!this.utilService.isNullOrEmpty(this.item.manufacturerCatalogNumber)) {
      this.item.manufacturerCatalogNumber = this.item.manufacturerCatalogNumber.toUpperCase();
    }
  }

  public onEditButtonClicked(): void {
    this.enableEditMode();
  }

  public onSaveButtonClicked(): void {
    this.itemService.updateBasicProductInformation(this.itemService.getItemUpdateRequest(this.item))
      .pipe(
        takeUntil(this.destroy$))
      .subscribe(result => {
        this.itemService.resetStates();
        this.itemUpdateService.processItemUpdateResult(result, this.labels);
        // this.itemService.selectedItem = result.databaseItem;
        // this.catalogService.selectedCatalogRecord.item = result.databaseItem;
        this.item = result.databaseItem;
        this.setReadonlyValues();
        if (result.updatedSuccessfully) {
          this.revertToReadOnlyMode();
        }
        this.basicCardUpdated.emit(this.item);
      });
  }

  public onCancelButtonClicked(): void {
    this.itemService.cancelEditing();
    this.revertManufacturer();
    this.revertToReadOnlyMode();
  }

  public revertManufacturer () {
    if (this.itemCopy) {
      this.item.manufacturer = this.itemCopy.manufacturer;
    };
  }

  public onEnterpriseProductIdentifierUpdated(updatedEnterpriseProductIdentifier: string): void {
    if (!this.utilService.isNullOrEmpty(updatedEnterpriseProductIdentifier)) {
      this.item.enterpriseProductIdentifier = updatedEnterpriseProductIdentifier.toUpperCase();
      updatedEnterpriseProductIdentifier = updatedEnterpriseProductIdentifier.toUpperCase();
    }
    this.enterpriseProductIdentifierUpdated.emit(updatedEnterpriseProductIdentifier);
  }

  public onIsSterileChanged(): void {
    this.item.sterileNonsterile = (this.item.isSterile) ? 'Sterile' : 'Nonsterile';
  }

  public onShortItemDescriptionLostFocus(): void {
    this.shortItemDescriptionChanged.emit(this.item.shortItemDescription);
  }

  public onLongItemDescriptionLostFocus(): void {
    this.longItemDescriptionChanged.emit(this.item.longItemDescription);
  }

  public onBusinessSelected(business: Business): void {
    if (business) {
      this.item.manufacturer = business.businessName;
      const selectedBusiness: Business = this.currentlyLoadedBusinesses.find((bus: Business) => bus.businessName === business.businessName);
      this.item.businessRef = new BusinessRef(selectedBusiness);
    }
  }

  public onBusinessLoadingChange(loading: boolean): void {
    this.isBusinessLoading = loading;
  }

  public searchForBusinesses(): (searchInput: SearchInput) => Observable<SearchResult<Business>> {
    return (searchInput: SearchInput) => {
      let result: Observable<SearchResult<Business>> = this.businessApiService.searchForBusinesses(searchInput)
        .pipe(takeUntil(this.destroy$));
      result.subscribe((result) =>
      {
        this.currentlyLoadedBusinesses = result.results;
      });
      return result;
    };
  }


  public businessNameFilterFunction(searchTerm: string, item: any): boolean {
    // Example code for filtering drop down list on PT.
    // For this usage, however, the BT already does the same filtering, so we just return true
    // to let all return items be displayed.
    //
    // const parts: Array<string> = searchTerm.trim().split(/\s+/);
    // const patt: string = parts.join('.+');
    // const expression: RegExp = new RegExp(patt, 'i');
    // const position: number = item.businessName.search(expression);
    // const matches: boolean = position >= 0;
    // return matches;
    return true;
  }

  private updateABiCriticalItemRef(listItem: any) {
    if (this.abiRecordNavigationService.selectedRecord &&
      this.abiRecordNavigationService.selectedRecord.criticalItemCategoryRef) {

      this.abiRecordNavigationService.selectedRecord.criticalItemCategoryRef.id = listItem.value;
      this.abiRecordNavigationService.selectedRecord.criticalItemCategoryRef.name = listItem.text;
    }
  }

  private updateItemCriticalItemRef(listItem: any) {
    if (this.item && this.item.criticalItemCategoryRef) {
      this.item.criticalItemCategoryRef.id = listItem.value;
      this.item.criticalItemCategoryRef.name = listItem.text;
    }
  }

  private determineShowEditButtonState(): boolean {
    let showEditButton: boolean = false;
    this.logger.debug('5 after catalog changed, Basic Product Card showEditButton is ' + this.hasEditPrivileges);
    if (this.isReadOnly) {
      showEditButton = this.hasEditPrivileges;
    }
    this.logger.debug('6 after catalog changed, Basic Product Card showEditButton is ' + this.hasEditPrivileges);
    return showEditButton;
  }

  private enableEditMode(): void {
    this.showEditButton = false;
    this.showSaveCancelButtons = true;
    if (this.hasEditPrivileges) {
      this.isReadOnly = false;
      this.itemCopy = cloneDeep(this.item);
    }
  }

  private revertToReadOnlyMode(): void {
    this.isReadOnly = true;
    this.showEditButton = this.determineShowEditButtonState();
    this.showSaveCancelButtons = false;
  }

  private onItemChanged(): void {
    /* Catalog page but item is managed by Logicole
     -- No edit option for any of the Item card

     Catalog Page and item is managed by Site
     Allow edit for all the Item card

     Catalog Page, it is managed by site and catalog source = MMC
     follow MMC item edit option
 */
    if (this.isABiView) {
      this.item.enterpriseProductIdentifierType = 'Provisional';
      this.item.productStatus = 'Active';
    }
    if (this.pageDisplayMode === 'catalog' && !this.utilService.isNullOrUndefined(this.item) && this.utilService.isStringNullOrEmpty(this.item.catalogSource)) {
      this.item.catalogSource = 'CATALOG';
    }

    if (this.item.catalogSource === 'ABI') {
      this.isAbiRecord = true;
    }

    this.hasEditCardPrivileges = this.permissionService.checkElements(this.enterpriseItemManageBasicProductInformation);
    this.hasEditIdentityPrivileges = this.permissionService.checkElements(this.enterpriseItemManageIdentity);



    this.userManagedByID = this.loginService.getCurrentUser().profile.managedByNodeRef.id;

    if (this.utilService.isNullOrUndefined(this.item) || this.utilService.isNullOrUndefined(this.item.managedByNodeRef)){
      // do nothing
    }else if ( (this.pageDisplayMode === 'catalog') && (this.item.managedByNodeRef.id === OrganizationConstants.ROOT_ID)){
      this.hasEditPrivileges = false;
      this.hasEditIdentityPrivileges = false;
      this.hasEditCardPrivileges = false;
    }

    if (this.itemService.newItem && !this.hasEditIdentityPrivileges && !this.utilService.isStringNullOrEmpty(this.item.catalogSource)) {
      this.hasEditIdentityPrivileges = true;
    }

    // If it is managed by Logicole, catalog user should not edit the informati
    // if (this.pageDisplayMode === 'catalog' && this.item.managedByNodeRef.name!='LogiCole'){
    if (!this.isAbiRecord) {
      if (this.hasEditCardPrivileges || this.hasEditIdentityPrivileges) {
        this.hasEditPrivileges = true;
      }
    }

    if (!this.isReadOnly) {
      if (!this.hasEditPrivileges) {
        this.isReadOnly = true;
      }
    }

    if (this.itemService.isMMCItem) {
      this.isMMCItem = true;
    }

    this.setIsRequired(null);
    this.setReadonlyValues();
    this.showEditButton = this.determineShowEditButtonState();
  }

  private setReadonlyValues() {
    this.readonlyValues.hasExpirationDateStr = this.setYesNoValue(this.item.hasExpirationDate);
    this.readonlyValues.hasLotNumberStr = this.setYesNoValue(this.item.hasLotNumber);
    this.readonlyValues.hasManufactureDateStr = this.setYesNoValue(this.item.hasManufactureDate);
    this.readonlyValues.isExtendableExpirationDateStr = this.setYesNoValue(this.item.isExtendableExpirationDate);
    this.readonlyValues.isGreenProductStr = this.setYesNoValue(this.item.isGreenProduct);
    this.readonlyValues.isColdChainManagedStr = this.setYesNoValue(this.item.isColdChainManaged);
    this.readonlyValues.isSterileStr = this.setYesNoValue(this.item.isSterile);
    this.readonlyValues.isHazardousStr = this.setYesNoValue(this.item.isHazardous);
  }

  private setYesNoValue(val: boolean): string {
    return (val ? BasicProductInformationComponent.YES : BasicProductInformationComponent.NO);
  }
}
