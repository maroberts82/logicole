import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {Item} from 'app/home/catalog/models/item.model';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants, OrganizationConstants} from '@lc-constants/*';
import {UtilService} from '../../../../../../services/util.service';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {ItemUpdateService} from '../../../../item-management/services/item-update.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {ItemService} from '../../../../item-management/services/item.service';
import {ExpandCollapseEditService} from '../../form-controls/lc-expand-collapse-with-edit/services/expand-collapse-edit.service';


@Component({
  selector: 'lc-clinical-attributes',
  templateUrl: './clinical-attributes.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class ClinicalAttributesComponent implements OnInit, OnChanges, OnDestroy {
  public static readonly YES: string = 'Yes';
  public static readonly NO: string = 'No';
  @Input() public item: Item;
  @Input() public isReadOnly: boolean;
  // 'item', 'catalog', 'abi', 'sourcing'
  @Input() public pageDisplayMode: string = 'item';
  public labels: any = {};
  public editItemClinicalAttributes: string = ElementConstants.CATALOG_ITEM_CLINICAL_ATTRIBUTES_UPDATE;
  public editCatalogEhrAttribute: string = ElementConstants.CATALOG_EHR_ATTRIBUTE_UPDATE;
  public showEditButton: boolean = false;
  public showSaveCancelButtons: boolean = false;
  public hasEditPrivileges: boolean = false;
  public hasEhrAttributeEditPrivilege: boolean = false;
  public isABIItem: boolean = false;
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isDisabledForEhr: boolean = false;

  public readonlyValues: any = {
    ehrIndicatorStr: ClinicalAttributesComponent.NO,
    implantStr: ClinicalAttributesComponent.NO,
    chargeableIndicatorStr: ClinicalAttributesComponent.NO,
  };

  constructor(
    protected permissionService: PermissionService,
    private utilService: UtilService,
    public itemService: ItemService,
    public notificationService: NotificationService,
    public itemUpdateService: ItemUpdateService,
    public expandCollapseEditService: ExpandCollapseEditService,
    private loginService: LoginService
  ) {
    this.labels = {
      ehrIndicator: 'Electronic Healthcare Record Enabled',
      implant: 'Implant',
      chargeableIndicator: 'Chargeable',
      clinicalDescription: 'Clinical Description',
      hcpcsCode: 'Healthcare Common Procedure Coding System (HCPCS) Code',
      hcpcsDescription: 'HCPCS Description',
    };
  }

  public ngOnInit() {
    this.showEditButton = false;
    this.isABIItem = false;
    this.hasEditPrivileges = false;
  }


  public ngOnChanges(changes: SimpleChanges): void {
    if (changes['item']) {
      const change = changes['item'];
      if (change && !this.utilService.isNullOrUndefined(this.item)) {
        this.onItemChanged();
      }
    }
  }

  private onItemChanged(): void {
    if (this.item.catalogSource === 'ABI') {
      this.isABIItem = true;
    }

    this.hasEditPrivileges = this.permissionService.checkElements(this.editItemClinicalAttributes);
    this.hasEhrAttributeEditPrivilege = this.permissionService.checkElements(this.editCatalogEhrAttribute);

    if (this.isABIItem) {
      this.hasEditPrivileges = false;
    }

    if (this.utilService.isNullOrUndefined(this.item) || this.utilService.isNullOrUndefined(this.item.managedByNodeRef)) {
      // do nothing
    } else if ((this.pageDisplayMode === 'catalog') && (this.item.managedByNodeRef.id === OrganizationConstants.ROOT_ID)) {
      this.hasEditPrivileges = false;
    }

    if (this.pageDisplayMode === 'catalog' && this.item.catalogSource !== 'CATALOG' && this.hasEhrAttributeEditPrivilege) {
      this.hasEditPrivileges = true;
      this.isDisabledForEhr = true;
    }

    if (this.pageDisplayMode === 'catalog' && this.item.catalogSource === 'CATALOG') {
      this.hasEditPrivileges = false;
    }


    if (!this.isReadOnly) {
      if (!this.hasEditPrivileges) {
        this.isReadOnly = true;
      }
    }
    this.setReadonlyValues();
    this.showEditButton = this.determineShowEditButtonState();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public implantChanges(value: boolean): void {
    this.item.implant = value ? 'Yes' : 'No';
  }

  public chargeableChanges(value: boolean): void {
    this.item.chargeableIndicator = value ? 'Yes' : 'No';
  }

  public ehrIndicatorChanges(value: boolean): void {
    this.item.ehrIndicator = value ? 'Yes' : 'No';
  }

  public onHcpcsCodeChanged(value: string): void {
    if (!this.utilService.isNullOrEmpty(this.item.hcpcsCode)) {
      this.item.hcpcsCode = this.item.hcpcsCode.toUpperCase();
    }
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
    this.itemService.updateClinicalAttributes(this.itemService.getItemUpdateRequest(this.item))
      .pipe(
        takeUntil(this.destroy$))
      .subscribe(result => {
        this.itemService.resetStates();
        this.itemUpdateService.processItemUpdateResult(result, this.labels);
        this.itemService.selectedItem = result.databaseItem;
        this.item = this.itemService.selectedItem;
        if (result.updatedSuccessfully) {
          this.revertToReadOnlyMode();
        }
      });
  }

  public onCancelButtonClicked(): void {
    this.itemService.cancelEditing();
    this.revertToReadOnlyMode();
  }

  private revertToReadOnlyMode(): void {
    this.isReadOnly = true;
    this.showEditButton = this.determineShowEditButtonState();
    this.showSaveCancelButtons = false;
  }

  private determineShowEditButtonState(): boolean {
    let showEditButton: boolean = false;
    if (this.isReadOnly) {
      showEditButton = this.hasEditPrivileges;
    }
    return showEditButton;
  }

  private setReadonlyValues(): void {
    this.readonlyValues.ehrIndicatorStr = this.setYesNoValue(this.item.ehrIndicator);
    this.readonlyValues.implantStr = this.setYesNoValue(this.item.implant);
    this.readonlyValues.chargeableIndicatorStr = this.setYesNoValue(this.item.chargeableIndicator);
  }

  private setYesNoValue(val: string): string {
    let yesNoValue: string = ClinicalAttributesComponent.NO;
    if (this.utilService.isStringNullOrEmpty(val)) {
      yesNoValue = ClinicalAttributesComponent.NO;
    } else {
      yesNoValue = val;
    }
    return yesNoValue;
  }

}
