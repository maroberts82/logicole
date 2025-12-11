import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ItemService} from '../../services/item.service';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {Item} from '../../../models/item.model';
import {FileManagerService} from '../../../../../services/file-manager.service';
import {DomSanitizer} from '@angular/platform-browser';
import {UtilService} from '../../../../../services/util.service';
import {ItemSecondaryAbiSearchService} from '../../../catalog-management/services/item-secondary-abi-search.service';
import {Catalog} from '../../../models/catalog.model';
import {CatalogService} from '../../../catalog-management/services/catalog.service';
import {CatalogLookupService} from 'app/home/order/catalog/catalog-search/services/catalog-lookup.service';
import {AbiStagingManagementApiService} from '../../../../jmlfdc-admin/abi-management/services/abi-staging-management-api.service';
import {SuggestedItemsComponent} from '../../../common/components/form-controls/suggested-items/suggested-items.component';
import {isNullOrUndefined} from '@uirouter/core';
import {DropDownListsApiService} from '../../../services/drop-down-lists-api/drop-down-lists-api.service';
import {PackagingComponent} from '../../../common/components/cards/packaging/packaging.component';
import {PermissionService} from '../../../../../services/permission.service';
import {PackagingDetail} from '../../../models/packaging-detail.model';
import {ItemSummary} from '../../models/item-summary.model';

@Component({
  selector: 'lc-item-details',
  templateUrl: './item-details.component.html'
})
export class ItemDetailsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public itemCopy: Item = new Item();
  public isPharmaceutical: boolean = false;
  public ageList: Array<string> = ['Neonate', 'Pediatric', 'Adult', 'Geriatric']; // Hardcoded until we create a mongo collection
  public isFormReadOnly: boolean = false;
  public page: number;
  public currentPage: number;
  public editButton: string = ElementConstants.ITEM_EDIT;
  public showEditButton: boolean = false;
  public readonly pageDisplayMode: string = 'item';
  public activeTabName: string;

  @ViewChild('itemInfoForm') public itemInfoForm: NgForm;
  @ViewChild('packagingComponent') public packagingComponent: PackagingComponent;

  constructor(public itemService: ItemService,
              private fileManagerService: FileManagerService,
              private logger: LoggerService,
              public utilService: UtilService,
              private notificationService: NotificationService,
              public catalogLookupService: CatalogLookupService,
              private navigationService: StateNavigationService,
              public abiDropDownListsService: DropDownListsApiService,
              public abiStagingManagementApiService: AbiStagingManagementApiService,
              public customerItemSourcingService: CatalogService,
              public permissionService: PermissionService) {
  }

  public ngOnInit() {

    console.log('item selectedItem summary id' + this.itemService.selectedItemSummary.id);
    if (!this.itemService.newItem) {
      if (!isNullOrUndefined(this.itemService.selectedItemSummary.id && this.itemService.selectedItemSummary.id != null)) {
        this.itemService.isItemInfoFormEnabled = false;
        this.itemService.addingToItem = false;
        this.getItemDetails(this.itemService.selectedItemSummary.id);
      }
    }
     if ((this.itemService.newItem) || (this.itemService.addingToItem) || (this.itemService.editingItemInItem)) {
      if (this.itemService.selectedItem.packaging.length === 0) {
        const defaultPackagingRecord: PackagingDetail = this.itemService.createNewPackagingRecord();
        this.itemService.selectedItem.packagingDescription = 'Each of 1';
        this.itemService.selectedItem.packaging.push(defaultPackagingRecord);
      }
     }

    if (this.itemService.addingItemToCatalog || this.itemService.addingToItem) {
      this.itemCopy = this.itemService.selectedItem;

    }
    if (this.permissionService.checkElements(this.editButton)){
      this.showEditButton = true;
    }
  }

  public getItemDetails(id: string): void {
    this.itemService.getItemDetails(id)
      .pipe(
        takeUntil(this.destroy$))
      .subscribe(response => {
          this.itemService.selectedItem = response;
          // this.loadImages();
          this.isABiRecord();
        }
      );
  }

  public filesUpdated(event) {
    this.itemCopy.productDocumentation = event;
  }

  public saveNewItem() {
    const itemToUpdate: Item = (this.itemService.newItem) ? this.itemCopy : this.itemService.selectedItem;
    this.itemService.applyFieldEditsToItem(itemToUpdate);
    if (this.isItemValid(itemToUpdate)) {
      if (this.itemService.addingToItem) {
        this.itemService.updateItem(itemToUpdate)
          .pipe(
            takeUntil(this.destroy$))
          .subscribe(result => {
            this.itemService.resetStates();
            this.itemService.selectedItem = result;
          });
      }

      if (this.itemService.addingItemToCatalog)  {
        this.customerItemSourcingService.addItemToCatalog(this.itemService.customerItemSourceCopy.id, itemToUpdate)
          .pipe(
            takeUntil(this.destroy$))
          .subscribe(result => {
            this.itemService.customerItemSourceCopy = result;
            this.goToPreviousState();
          });
      }
    }
  }

  public isABiRecord() {
    if (!this.utilService.isNullOrUndefined(this.itemService.selectedItem) &&
      !(this.itemService.selectedItem.catalogSource === 'ABI')) {
    }
  }

  private isItemValid(itemToUpdate: Item) {
    let isValid = true;
    const validationErrorMessages: Array<string> = [];
    if (this.packagingComponent.isPackagingDetailsRowComponentVisible()) {
      validationErrorMessages.push('Add Packaging Information data must be completed or cancelled.');
      isValid = false;
    }
    if (!this.validateForm(validationErrorMessages)) {
      isValid = false;
    }
    if (!this.validateEnterpriseProductIdentifier(itemToUpdate, validationErrorMessages)) {
      isValid = false;
    }
    if (!this.validatePackaging(itemToUpdate, validationErrorMessages)) {
      isValid = false;
    }
    if (!this.validateUnspsc(itemToUpdate, validationErrorMessages)) {
      isValid = false;
    }
    if (!isValid) {
      const htmlErrorString: string = '<b>Please correct the following errors before saving:</b><br/>' +
        this.utilService.formatErrorMessages(validationErrorMessages, true);
      this.notificationService.errorMsgWithHtml(htmlErrorString);
    }
    return isValid;
  }

  public goToPreviousState(): void {
    this.isFormReadOnly = false;
    this.itemService.newItem = false;
    this.itemService.showSuggestedItemSearchResults = false;
    this.navigationService.back();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private validateForm(validationErrorMessages: Array<string>): boolean {
    let isValid: boolean = true;
    if (this.itemInfoForm.invalid) {
      this.utilService.getValidationErrorArray(this.itemInfoForm.form).forEach((error) => {
        validationErrorMessages.push(error.errorMessage);
      });
      isValid = false;
    }
    return isValid;
  }

  private validateEnterpriseProductIdentifier(itemToUpdate: Item, validationErrorMessages: Array<string>) {
    let isValid: boolean = true;
    if (this.utilService.isStringNullOrEmpty(itemToUpdate.enterpriseProductIdentifier)) {
      validationErrorMessages.push('Enterprise Product Identifier is a required field.');
      isValid = false;
    }
    return isValid;
  }

  private validatePackaging(itemToUpdate: Item, validationErrorMessages: Array<string>) {
    let isValid: boolean = true;
    const packageQuantityError = this.itemService.validatePackageQuantities(itemToUpdate);
    if (!this.utilService.isNullOrEmpty(packageQuantityError)) {
      validationErrorMessages.push(packageQuantityError);
      isValid = false;
    }
    return isValid;
  }

  private validateUnspsc(itemToUpdate: Item, validationErrorMessages: Array<string>) {
    let isValid: boolean = true;
    if (!itemToUpdate.unspscCode) {
      validationErrorMessages.push('UNSPSC is a required field.');
      isValid = false;
    }
    return isValid;
  }

  public onActiveTabChanged(currentlyActive:string){
    this.activeTabName = currentlyActive;
  }
}
