import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {ElementConstants} from '@lc-constants/*';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LoggerService, LoginService, NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {CatalogService} from '../../services/catalog.service';
import {CatalogUpdateService} from '../../services/catalog-update.service';
import {PermissionService} from '../../../../../services/permission.service';
import {FinanceAdminService} from '../../../../finance/services/finance-admin.service';
import {CommodityCode} from '../../../../finance/models/commodity-code.model';
import {ExpandCollapseEditService} from '../../../common/components/form-controls/lc-expand-collapse-with-edit/services/expand-collapse-edit.service';
import {CatalogItem} from '../../../models/catalog-item.model';
import {isNullOrUndefined} from '@uirouter/core';
import {ItemService} from '../../../item-management/services/item.service';
import {Item} from '../../../models/item.model';


@Component({
  selector: 'lc-local-item-information',
  templateUrl: './local-item-information.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class LocalItemInformationComponent implements OnInit, OnChanges, OnDestroy {
  @Input() public catalogItemRecord: CatalogItem;
  @Input() public isReadOnly: boolean;
  @Output() public fundCategoryUpdated: EventEmitter<boolean> = new EventEmitter<boolean>();
  public labels: any = {};
  public editLocalItemInformation: string = ElementConstants.CATALOG_LOCAL_ITEM_INFORMATION_UPDATE;
  public showEditButton: boolean = false;
  public showSaveCancelButtons: boolean = false;
  public hasEditPrivileges: boolean = false;
  public isABIItem: boolean = false;
  public isCatalogItemIdentiferReadOnly: boolean = false;
  public isActiveSwitchDisabled: boolean = false;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public selectedCommodityCodeId: string;
  public selectedCommodityCode: CommodityCode;

  public EQUIPMENT = 'Equipment';

  constructor(
    protected permissionService: PermissionService,
    private utilService: UtilService,
    public catalogService: CatalogService,
    public expandCollapseEditService: ExpandCollapseEditService,
    public notificationService: NotificationService,
    public catalogUpdateService: CatalogUpdateService,
    public financeAdminService: FinanceAdminService,
    private loggerService: LoggerService,
    private loginService: LoginService,
    private itemService: ItemService
  ) {
    this.labels = {
      catalogItemIdentifier: 'Catalog Item Identifier',
      commodityCodeRef: 'Fund Category',
      isActive: 'Active',
      isStandardized: 'Standardized',
      customAttributes: 'Custom Attributes',
      additionalCatalogItemIdentifiers: 'Previous Catalog Item Identifiers',
      shortDescription: 'Short Description',
      longDescription: 'Long Description',
    };
    this.catalogService.loadCommodityList();
  }

  public readonlyValues: any = {
    isActive: 'No',
    isStandardized: 'No'
  };

  public ngOnInit() {
    this.showEditButton = false;
    this.isABIItem = false;
    this.hasEditPrivileges = false;
  }


  public ngOnChanges(changes: SimpleChanges): void {
    if (changes['catalogItemRecord']) {
      const change = changes['catalogItemRecord'];
      if (change && !this.utilService.isNullOrUndefined(this.catalogItemRecord)) {
        this.onCatalogChanged();
        this.loggerService.debug('after catalog changed, showEditButton is ' + this.showEditButton);
      }
    }
    this.setReadonlyValues();
  }

  private onCatalogChanged(): void {
    this.setSelectedCommodity();
    this.hasEditPrivileges = this.permissionService.checkElements(this.editLocalItemInformation);
    this.loggerService.debug('profile has element ' + this.editLocalItemInformation + ' -> ' + this.hasEditPrivileges);
    if (!this.isReadOnly) {
      if (!this.hasEditPrivileges) {
        this.isReadOnly = true;
      }
    }

    if (this.itemService.suggestedItem.source === 'Local Catalog Item') {
      this.isCatalogItemIdentiferReadOnly = true;
    }

    if (this.utilService.isNullOrUndefined(this.catalogItemRecord) || this.utilService.isNullOrUndefined(this.catalogItemRecord.itemRef.managedByNodeRef)) {
      // do nothing
    } else if (!isNullOrUndefined(this.catalogItemRecord.itemRef.managedByNodeRef.id && this.catalogItemRecord.itemRef.managedByNodeRef.id != null)) {
      if ((this.catalogItemRecord.itemRef.managedByNodeRef.id !== this.loginService.getCurrentUser().profile.managedByNodeRef.id)) {
        {
          this.isCatalogItemIdentiferReadOnly = true;
        }
      }
    }

    this.isActiveSwitchDisabled = this.catalogService.addingCatalogRecordToCatalog;

    this.showEditButton = this.determineShowEditButtonState();
    this.loggerService.debug('showEditButton is ' + this.showEditButton);
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }


  public onCatalogItemIdentifierKeyup(): void {
    if (!this.utilService.isNullOrEmpty(this.catalogItemRecord.catalogItemIdentifier)) {
      this.catalogItemRecord.catalogItemIdentifier = this.catalogItemRecord.catalogItemIdentifier.toUpperCase();
    }
  }

  public setCommodityCodeRef(obj: any): void {
    this.selectedCommodityCodeId = obj.value;
    this.catalogService.commodityList.forEach((listItem) => {
      if (listItem.value === obj.value) {
        this.catalogItemRecord.commodityCodeRef = listItem.ref;
         this.fundCategoryUpdated.emit( listItem.ref.commodityType === this.EQUIPMENT );
      }
    });
  }

  public onEditButtonClicked(): void {
    this.enableEditMode();
  }

  private enableEditMode(): void {
    this.showEditButton = false;
    this.showSaveCancelButtons = true;
    if (this.hasEditPrivileges) {
      this.isReadOnly = false;
    }
  }

  public onSaveButtonClicked(): void {
    this.onSaveButtonClickedWithNotification(true);
  }

  public onSaveButtonClickedWithNotification(showNotification: boolean): void {

    if (this.catalogItemRecord.commodityCodeRef.commodityType === this.EQUIPMENT
     && this.utilService.isArrayNullOrEmpty(this.catalogItemRecord.item.nomenclatureRefList) ) {
      this.notificationService.errorMsg("Nomenclature required if Fund Type is Equipment");
    } else {
      this.catalogService.updateLocalItemInformation(this.catalogService.getCatalogUpdateRequest(this.catalogItemRecord))
        .pipe(
          takeUntil(this.destroy$))
        .subscribe(result => {
          this.catalogService.resetStates();
          this.catalogUpdateService.processCatalogUpdateResult(result, this.labels, showNotification);
          this.catalogService.selectedCatalogItemRecord = result.databaseCatalogItemRecord;
          if (result.updatedSuccessfully) {
            this.revertToReadOnlyMode();
          }
        });
    }
  }

  public onCancelButtonClicked(): void {
    this.revertToReadOnlyMode();
  }

  private revertToReadOnlyMode(): void {
    this.loggerService.debug('reverting to read only mode');
    this.isReadOnly = true;
    this.showEditButton = this.determineShowEditButtonState();
    this.showSaveCancelButtons = false;
  }

  private determineShowEditButtonState(): boolean {
    let showEditButton: boolean = false;
    if (this.isReadOnly) {
      showEditButton = this.hasEditPrivileges;
    }
    this.loggerService.debug('isReadonly is ' + this.isReadOnly + ' and hasEditPrivileges is ' + this.hasEditPrivileges);
    return showEditButton;
  }

  private setReadonlyValues() {
    this.readonlyValues.isActive = this.setYesNoValue(this.catalogItemRecord.isActive);
    this.readonlyValues.isStandardized = this.setYesNoValue(this.catalogItemRecord.isStandardized);
  }

  private setYesNoValue(val: boolean): string {
    return (val ? 'Yes' : 'No');
  }

  private setSelectedCommodity(): void {
    this.selectedCommodityCode = null;
    for (let i = 0; i < this.catalogService.commodityList.length; i++) {
      const listItem: any = this.catalogService.commodityList[i];
      if (listItem.ref.id === this.catalogItemRecord.commodityCodeRef?.id) {
        this.selectedCommodityCode = listItem.commodityCode;
        this.selectedCommodityCodeId = listItem.value;
        break;
      }
    }
  }
}
