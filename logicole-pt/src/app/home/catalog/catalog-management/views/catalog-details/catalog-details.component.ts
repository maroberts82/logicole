import {ChangeDetectorRef, Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {Item} from '../../../models/item.model';
import {FileManagerService} from '../../../../../services/file-manager.service';
import {DomSanitizer} from '@angular/platform-browser';
import {UtilService} from '../../../../../services/util.service';
import {Catalog} from '../../../models/catalog.model';
import {CatalogService} from '../../../catalog-management/services/catalog.service';
import {CatalogLookupService} from 'app/home/order/catalog/catalog-search/services/catalog-lookup.service';
import {AbiStagingManagementApiService} from '../../../../jmlfdc-admin/abi-management/services/abi-staging-management-api.service';
import {SuggestedItemsComponent} from '../../../common/components/form-controls/suggested-items/suggested-items.component';
import {isNullOrUndefined} from '@uirouter/core';
import {DropDownListsApiService} from '../../../services/drop-down-lists-api/drop-down-lists-api.service';
import {PackagingComponent} from '../../../common/components/cards/packaging/packaging.component';
import {PermissionService} from '../../../../../services/permission.service';
import {ItemService} from '../../../item-management/services/item.service';
import {CatalogSummary} from '../../models/catalog-summary.model';
import {CatalogAddRequest} from '../../models/catalog-add-request.model';
import {CatalogItem} from '../../../models/catalog-item.model';
import {PackageUnitComponent} from '../../../common/components/cards/packaging/package-unit/package-unit.component';
import {LocalItemInformationComponent} from '../../components/local-item-information/local-item-information.component';
import {ClinicalAttributesComponent} from '../../../common/components/cards/clinical-attributes/clinical-attributes.component';
import {PackagingDetail} from '../../../models/packaging-detail.model';


@Component({
  selector: 'lc-catalog-details',
  templateUrl: './catalog-details.component.html'
})
export class CatalogDetailsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isFormReadOnly: boolean = false;
  public page: number;
  public currentPage: number;
  public editButton: string = ElementConstants.CATALOG_EDIT;
  public showEditButton: boolean = false;
  public readonly pageDisplayMode: string = 'catalog';
  public activeTabName: string;
  public newCatalogItem: CatalogItem = new CatalogItem();

  public hasCatalogSourcingViewPermission: boolean = false;

  @ViewChild('catalogInfoForm') public catalogInfoForm: NgForm;
  @ViewChild('packagingComponent') public packagingComponent: PackagingComponent;
  @ViewChild('localItemInformationComponent') public localItemInformationComponent: LocalItemInformationComponent;
  @ViewChild('clinicalAttributesComponent') public clinicalAttributesComponent:ClinicalAttributesComponent;

  constructor(public itemService: ItemService,
              private fileManagerService: FileManagerService,
              private logger: LoggerService,
              public utilService: UtilService,
              private notificationService: NotificationService,
              public catalogLookupService: CatalogLookupService,
              private navigationService: StateNavigationService,
              public abiDropDownListsService: DropDownListsApiService,
              public abiStagingManagementApiService: AbiStagingManagementApiService,
              public catalogService: CatalogService,
              public permissionService: PermissionService,
              public loginService: LoginService
  ) {
  }

  public ngOnInit() {
    this.hasCatalogSourcingViewPermission = this.permissionService.checkElements(ElementConstants.CATALOG_SOURCING_VIEW);

    if (this.itemService.isNewCatalogItemSearch) {
      if (!isNullOrUndefined(this.itemService.suggestedItem.catalogId) && this.itemService.suggestedItem.catalogId != null) {
        this.itemService.isItemInfoFormEnabled = false;
        this.catalogService.addingCatalogRecordToCatalog = false;
        this.getCatalogDetails(this.itemService.suggestedItem.catalogId);
      } else {

        if (this.itemService.selectedItem.packaging.length === 0) {
          const defaultPackagingRecord: PackagingDetail = this.itemService.createNewPackagingRecord();
          this.itemService.selectedItem.packagingDescription = 'Each of 1';
          this.itemService.selectedItem.packaging.push(defaultPackagingRecord);
        }

        this.newCatalogItem.item = this.itemService.selectedItem;
        this.newCatalogItem.shortDescription = this.itemService.selectedItem.shortItemDescription;
        this.newCatalogItem.catalogItemIdentifier = this.itemService.selectedItem.enterpriseProductIdentifier;
        this.newCatalogItem.longDescription = this.itemService.selectedItem.longItemDescription;
        this.newCatalogItem.isActive = true;

        this.catalogService.selectedCatalogItemRecord = this.newCatalogItem;
        this.catalogService.selectedCatalogSummary = CatalogSummary.createSummary(this.newCatalogItem);



        //this.itemService.selectedItem = this.catalogService.selectedCatalogSummary.item;

      }
    }

    if (!this.catalogService.addingCatalogRecordToCatalog && !this.itemService.isNewCatalogItemSearch) {
      if (!isNullOrUndefined(this.catalogService.selectedCatalogSummary.id && this.catalogService.selectedCatalogSummary.id != null)) {
        this.getCatalogDetails(this.catalogService.selectedCatalogSummary.id);
      }
    }
    this.isFormReadOnly = this.catalogService.editingCatalogRecord;

    if (this.permissionService.checkElements(this.editButton)) {
      this.showEditButton = true;
    }
  }

  public getCatalogDetails(id: string): void {
    this.catalogService.getCatalogWithItemById(id)
      .pipe(
        takeUntil(this.destroy$))
      .subscribe(response => {
          this.catalogService.selectedCatalogItemRecord = response;
          this.catalogService.selectedCatalogSummary = CatalogSummary.createSummary(response);
          this.itemService.selectedItem = this.catalogService.selectedCatalogSummary.item;
        }
      );
  }

  public getItemDetails(id: string): void {
    this.notificationService.warningMsg('itemDet ' + id);
    this.itemService.getItemDetails(id)
      .pipe(
        takeUntil(this.destroy$))
      .subscribe(response => {
          this.itemService.selectedItem = response;
        }
      );
  }

  public productDocumentationFilesUpdated(event) {
    this.catalogService.selectedCatalogItemRecord.item.productDocumentation = event;
  }

  public saveNewCatalogRecord() {
    const catalogRecordToUpdate: CatalogItem = this.catalogService.selectedCatalogItemRecord;

    if ((this.catalogService.addingCatalogRecordToCatalog && this.itemService.isNewCatalogItemSearch === false) || (this.itemService.suggestedItem.source === 'Local Catalog Item')) {
      catalogRecordToUpdate.catalogItemIdentifier = catalogRecordToUpdate.item.enterpriseProductIdentifier;
    }

    this.catalogService.applyFieldEditsToCatalogRecord(catalogRecordToUpdate);
    this.itemService.applyFieldEditsToItem(catalogRecordToUpdate.item);

    if (this.isCatalogRecordValid(catalogRecordToUpdate)) {
      if (this.catalogService.addingCatalogRecordToCatalog) {
        const catalogAddRequest: CatalogAddRequest = new CatalogAddRequest();
        catalogAddRequest.newCatalogRecord = catalogRecordToUpdate;
        catalogAddRequest.newCatalogRecordItem = catalogRecordToUpdate.item;
        this.catalogService.addNewCatalogRecord(catalogAddRequest)
          .pipe(
            takeUntil(this.destroy$))
          .subscribe(result => {
            if(catalogRecordToUpdate.item.ehrIndicator === 'Yes'){
              this.clinicalAttributesComponent.onSaveButtonClicked();
            }
            this.isFormReadOnly = true;
            this.itemService.isItemInfoFormEnabled = false;
            this.catalogService.selectedCatalogItemRecord = result.catalogRecordItem;
            this.itemService.selectedItem = result.catalogRecordItem.item;
            this.catalogService.resetStates();
          });
      }
    }
  }

  public isABiRecord() {
    if (!this.utilService.isNullOrUndefined(this.catalogService.selectedCatalogSummary) &&
      !(this.catalogService.selectedCatalogSummary.item.catalogSource === 'ABI')) {
    }
  }

  public onEnterpriseProductIdentifierUpdated(updatedEnterpriseProductIdentifier: string): void {
    this.catalogService.selectedCatalogItemRecord.catalogItemIdentifier = updatedEnterpriseProductIdentifier;
  }

  public onShortItemDescriptionChanged(shortItemDescription: string): void {
    if (this.catalogService.addingCatalogRecordToCatalog) {
      this.catalogService.selectedCatalogItemRecord.shortDescription = shortItemDescription;
    }
  }

  public onLongItemDescriptionChanged(longItemDescription: string): void {
    if (this.catalogService.addingCatalogRecordToCatalog) {
      this.catalogService.selectedCatalogItemRecord.longDescription = longItemDescription;
    }
  }

  public onFundCategoryUpdated(isCommodityEquipment: boolean): void {
    this.catalogService.isCommodityEquipment = isCommodityEquipment;
  }

  private isCatalogRecordValid(itemToUpdate: Catalog) {
    let isValid = true;
    const validationErrorMessages: Array<string> = [];
    if (this.packagingComponent.isPackagingDetailsRowComponentVisible()) {
      validationErrorMessages.push('Add Packaging Information data must be completed or cancelled.');
      isValid = false;
    }
    if (this.catalogService.isCommodityEquipment && this.utilService.isArrayNullOrEmpty(this.catalogService.selectedCatalogItemRecord.item.nomenclatureRefList) ) {
      validationErrorMessages.push('Nomenclature is required when Fund Category Type is Equipment.');
      isValid = false;
    }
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

  public goToPreviousState(): void {
    this.catalogService.selectedCatalogSummary = new CatalogSummary();
    this.isFormReadOnly = false;
    this.catalogService.addingCatalogRecordToCatalog = false;
    this.itemService.showSuggestedItemSearchResults = false;
    this.navigationService.back();
  }

  public ngOnDestroy(): void {
    this.catalogService.resetStates();
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private validateForm(validationErrorMessages: Array<string>): boolean {
    let isValid: boolean = true;
    if (this.catalogInfoForm.invalid) {
      this.utilService.getValidationErrorArray(this.catalogInfoForm.form).forEach((error) => {
        validationErrorMessages.push(error.errorMessage);
      });
      isValid = false;
    }
    return isValid;
  }

  public onActiveTabChanged(currentlyActive: string) {
    this.activeTabName = currentlyActive;
  }

  public onBasicCardUpdated($event: Item): void {
    this.localItemInformationComponent.onSaveButtonClickedWithNotification(false);
  }
}
