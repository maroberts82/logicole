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
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../../services/util.service';
import {ElementConstants, OrganizationConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LoginService, NotificationService} from '@lc-services/*';
import {ItemUpdateService} from '../../../../item-management/services/item-update.service';
import {ExpandCollapseEditService} from '../../form-controls/lc-expand-collapse-with-edit/services/expand-collapse-edit.service';
import {NomenclatureRef} from '../../../../../asset/classification/nomenclature/models/nomenclature-ref.model';
import {TextValue} from '../../../../../../models/text-value.model';

@Component({
  selector: 'lc-equipment-attributes',
  templateUrl: './equipment-attributes.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class EquipmentAttributesComponent implements OnInit, OnChanges, OnDestroy {
  public static readonly YES: string = 'Yes';
  public static readonly NO: string = 'No';
  // 'item', 'catalog', 'abi', 'sourcing'
  @Input() public pageDisplayMode: string = 'item';
  @Input() public item: Item;
  @Input() public isCommodityEquipment: boolean = false;
  @Input() public isReadOnly: boolean;
  @Input() public isABiView: boolean = false;
  public isMMCItem: boolean = false;

  public selectedNomenclature: any = new TextValue();
  public labels: any = {};
  public showEditButton: boolean = false;
  public showSaveCancelButtons: boolean = false;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public enterpriseItemManageEquipmentAttributes: string = ElementConstants.CATALOG_ITEM_EQUIPMENT_ATTRIBUTES_UPDATE;

  public hasEditPrivileges: boolean = false;
  public hasEditCardPrivileges: boolean = false;
  public isAbiRecord: boolean = false;
  public nomenclatureDisplayString: string = '';

  public readonlyValues: any = {
    isNetworkCapable: EquipmentAttributesComponent.NO,
  };

  constructor(
    public itemService: ItemService,
    public abiRecordNavigationService: AbiRecordNavigationService,
    public logger: LoggerService,
    public utilService: UtilService,
    protected permissionService: PermissionService,
    public notificationService: NotificationService,
    public itemUpdateService: ItemUpdateService,
    public expandCollapseEditService: ExpandCollapseEditService,
    private loginService: LoginService
  ) {
    this.labels = {

      nomenclatureRefList: 'Nomenclature',
      isNetworkCapable: 'Network Capable',
      ecriManufacturer: 'ECRI Manufacturer',
      ecriUniqueIdentifier: 'ECRI Unique Identifier',
      ecriProduct: 'ECRI Product',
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
      }
    }

  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onEditButtonClicked(): void {
    this.enableEditMode();
  }

  public onSaveButtonClicked(): void {
    this.itemService.updateEquipmentAttributes(this.itemService.getItemUpdateRequest(this.item))
      .pipe(
        takeUntil(this.destroy$))
      .subscribe(result => {
        this.itemService.resetStates();
        this.itemUpdateService.processItemUpdateResult(result, this.labels);
        this.item = result.databaseItem;
        this.setReadonlyValues();
        if (result.updatedSuccessfully) {
          this.revertToReadOnlyMode();
        }
      });
  }

  public onCancelButtonClicked(): void {
    this.itemService.cancelEditing();
    this.revertToReadOnlyMode();
  }

  private updateItemNomenclatureRef(listItem: any) {
    if (this.item && this.item.nomenclatureRefList) {
      let nomenclatureRef = new NomenclatureRef();
      for (let i=0; i < this.itemService.nomenclatureRefs.length; i++){

        if (this.itemService.nomenclatureRefs[i].id === listItem.value){
          nomenclatureRef.id = this.itemService.nomenclatureRefs[i].id;
          nomenclatureRef.nomenclatureCode = this.itemService.nomenclatureRefs[i].nomenclatureCode;
          nomenclatureRef.nomenclatureText = this.itemService.nomenclatureRefs[i].nomenclatureText;
          nomenclatureRef.managedByNodeRef = this.itemService.nomenclatureRefs[i].managedByNodeRef;
          this.selectedNomenclature = {
            text: nomenclatureRef.nomenclatureCode + ' - ' + nomenclatureRef.nomenclatureText + ' - ' + nomenclatureRef.managedByNodeRef.name,
            value: nomenclatureRef.id
          }
          break;
        }
      }

      for (let i=0; i < this.item.nomenclatureRefList.length; i++){
        if (this.item.nomenclatureRefList[i].managedByNodeRef.name === nomenclatureRef.managedByNodeRef.name){
          this.item.nomenclatureRefList[i] = nomenclatureRef;
          return;
        }
      }
      this.item.nomenclatureRefList.push(nomenclatureRef);
    }
  }

  private determineShowEditButtonState(): boolean {
    let showEditButton: boolean = false;
    if (this.isReadOnly) {
      showEditButton = this.hasEditPrivileges;
    }
    return showEditButton;
  }

  private enableEditMode(): void {
    this.showEditButton = false;
    this.showSaveCancelButtons = true;
    if (this.hasEditPrivileges) {
      this.isReadOnly = false;
    }
    if (this.isReadOnly === false) {
      this.itemService.reloadNomenclatureList();
    }

    if (this.pageDisplayMode === 'item' && this.item.nomenclatureRefList.length === 1) {
      this.selectedNomenclature = this.getNomenclatureTextValue(this.item.nomenclatureRefList[0]);
    }

  }

  private getNomenclatureTextValue(nomenclatureRef: NomenclatureRef){
    return  {
      text: nomenclatureRef.nomenclatureCode + ' - ' + nomenclatureRef.nomenclatureText + ' - ' + nomenclatureRef.managedByNodeRef.name,
      value: nomenclatureRef.id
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
    if (this.pageDisplayMode === 'catalog' && !this.utilService.isNullOrUndefined(this.item) && this.utilService.isStringNullOrEmpty(this.item.catalogSource)) {
      this.item.catalogSource = 'CATALOG';
    }

    if (this.item.catalogSource === 'ABI') {
      this.isAbiRecord = true;
    }

    this.hasEditCardPrivileges = this.permissionService.checkElements(this.enterpriseItemManageEquipmentAttributes);

    // If it is managed by Logicole, catalog user should not edit the informati
    // if (this.pageDisplayMode === 'catalog' && this.item.managedByNodeRef.name!='LogiCole'){


    if (!this.isAbiRecord) {
      if (this.hasEditCardPrivileges) {
        this.hasEditPrivileges = true;
      }
    } else {
      this.isReadOnly = true;
    }

    if (!this.isReadOnly) {
      if (!this.hasEditPrivileges) {
        this.isReadOnly = true;
      }
    }

    if (this.itemService.isMMCItem) {
      this.isMMCItem = true;
    }

    this.setReadonlyValues();
    this.showEditButton = this.determineShowEditButtonState();

    if (this.utilService.isNullOrUndefined(this.item) || this.utilService.isNullOrUndefined(this.item.managedByNodeRef)){
      // doNothing
    }else if ( (this.pageDisplayMode === 'catalog') && (this.item.managedByNodeRef.id === OrganizationConstants.ROOT_ID) && (this.item.managedByNodeRef.id !== this.loginService.getCurrentUser().profile.currentNodeRef.id)) {
      this.hasEditPrivileges = false;
      this.isReadOnly = true;
      this.showEditButton = false;
    }

    this.itemService.reloadNomenclatureList();

    if (this.utilService.isNullOrUndefined(this.item.nomenclatureRefList)){
      this.item.nomenclatureRefList = [];
    }

    for( let i = 0; i < this.item.nomenclatureRefList.length; i++){
      if (this.loginService.getCurrentUser().profile.currentNodeRef.ancestry.split(',').includes( this.item.nomenclatureRefList[i].managedByNodeRef?.id)){
        this.nomenclatureDisplayString = this.item.nomenclatureRefList[i].nomenclatureCode + ' - ' + this.item.nomenclatureRefList[i].nomenclatureText + ' - ' + this.item.nomenclatureRefList[i].managedByNodeRef.name;
        this.selectedNomenclature = {
          text: this.item.nomenclatureRefList[i].nomenclatureCode + ' - ' + this.item.nomenclatureRefList[i].nomenclatureText + ' - ' + this.item.nomenclatureRefList[i].managedByNodeRef.name,
          value: this.item.nomenclatureRefList[i].id
        }
      }
    }

  }

  private setReadonlyValues() {
    this.readonlyValues.isNetworkCapable = this.setYesNoValue(this.item.isNetworkCapable);
  }

  private setYesNoValue(val: boolean): string {
    return (val ? EquipmentAttributesComponent.YES : EquipmentAttributesComponent.NO);
  }

  public setNomenclatureRef(value) {
    this.itemService.nomenclatureList.forEach((listItem) => {
      if (listItem.value === value) {
        this.updateItemNomenclatureRef(listItem);
      }
    });
  }

}
