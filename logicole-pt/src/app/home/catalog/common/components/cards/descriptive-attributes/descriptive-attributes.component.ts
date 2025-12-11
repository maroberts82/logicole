import {Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {Item} from 'app/home/catalog/models/item.model';
import {DropDownListsApiService} from '../../../../services/drop-down-lists-api/drop-down-lists-api.service';
import {ElementConstants, OrganizationConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {takeUntil} from 'rxjs/operators';
import {ItemService} from '../../../../item-management/services/item.service';
import {Subject} from 'rxjs';
import {ItemUpdateService} from '../../../../item-management/services/item-update.service';
import {UtilService} from '../../../../../../services/util.service';
import {LoginService} from '@lc-services/*';
import {ExpandCollapseEditService} from '../../form-controls/lc-expand-collapse-with-edit/services/expand-collapse-edit.service';
import {CatalogService} from '../../../../catalog-management/services/catalog.service';

// enum LABELS{
//   ProductNoun = 'Product Noun'
// }


@Component({
  selector: 'lc-descriptive-attributes',
  templateUrl: './descriptive-attributes.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class DescriptiveAttributesComponent implements OnInit, OnChanges {
  @Input() public item: Item;
  @Input() public isReadOnly: boolean;
  // 'item', 'catalog', 'abi', 'sourcing'
  @Input() public pageDisplayMode: string = 'item';

  public labels: any = {};
  public editItemDescriptiveAttributes: string = ElementConstants.CATALOG_ITEM_DESCRIPTIVE_ATTRIBUTES_UPDATE;
  public showEditButton: boolean = false;
  public showSaveCancelButtons: boolean = false;
  public hasEditPrivileges: boolean = false;
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public hasEditCardPrivileges: boolean = false;
  public isAbiRecord: boolean;

  constructor(
    public itemService: ItemService,
    public dropDownListsApiService: DropDownListsApiService,
    protected permissionService: PermissionService,
    public itemUpdateService: ItemUpdateService,
    public utilService: UtilService,
    public expandCollapseEditService: ExpandCollapseEditService,
    private loginService: LoginService
  ) {
    this.labels = {
      productComposition: 'Product Composition',
      trademarkBrandnames: 'Trademark Brandnames',
      age: 'Age',
      gender: 'Gender',
      sizeShape: 'Size/Shape',
      color: 'Color',
      flavor: 'Flavor',
      fragrance: 'Fragrance',
      sterileNonsterile: 'Sterile/Nonsterile',
      hazardCode: 'Hazard',
      latexCode: 'Latex',
      disposableReusable: 'Disposable/Reusable',
      diameter: 'Diameter',
      volume: 'Volume',
      weight: 'Weight',
      lengthWidthHeight: 'Primary Length/Width/Height',
      lengthWidthHeight2: 'Secondary Length/Width/Height',
      productProperties: 'Properties',
      locations: 'Locations',
      miscellaneous: 'Miscellaneous',

      isSterile: 'Sterile',
    };
  }

  public ngOnInit() {

    this.showEditButton = false;
    this.isAbiRecord = false;
    this.hasEditPrivileges = false;

    // this.determineShowEditButtonState();
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes['item']) {
      const change = changes['item'];
      if (change && !this.utilService.isNullOrUndefined(this.item)) {
        this.onItemChanged();
      }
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
  }

  private revertToReadOnlyMode(): void {
    this.isReadOnly = true;
    this.showEditButton = this.determineShowEditButtonState();
    this.showSaveCancelButtons = false;
  }

  public onEditButtonClicked(): void {
    this.enableEditMode();
  }

  public onSaveButtonClicked(): void {
    this.itemService.updateDescriptiveAttributes(this.itemService.getItemUpdateRequest(this.item))
      .pipe(
        takeUntil(this.destroy$))
      .subscribe(result => {
        this.itemService.resetStates();
        this.itemUpdateService.processItemUpdateResult(result, this.labels);
        // this.itemService.selectedItem = result.databaseItem;
        // this.catalogService.selectedCatalogRecord.item = result.databaseItem;
        if (result.updatedSuccessfully) {
          this.revertToReadOnlyMode();
        }
      });
  }

  public onCancelButtonClicked(): void {
    this.itemService.cancelEditing();
    this.revertToReadOnlyMode();
  }

  public onSterileNonsterileChanged(): void {
    let isSterile: boolean = false;
    if (!this.utilService.isNullOrEmpty(this.item.sterileNonsterile)) {
      isSterile = (this.item.sterileNonsterile.toLowerCase() === 'sterile') ? true : false;
    }
    this.item.isSterile = isSterile;
  }

  private onItemChanged(): void {

    if (this.item.catalogSource === 'ABI') {
      this.isAbiRecord = true;
    }

    // this.hasEditPrivileges = false;


    this.hasEditCardPrivileges = this.permissionService.checkElements(this.editItemDescriptiveAttributes);

    if (this.utilService.isNullOrUndefined(this.item) || this.utilService.isNullOrUndefined(this.item.managedByNodeRef)){
      // do nothing
    }else if ( (this.pageDisplayMode === 'catalog') && (this.item.managedByNodeRef.id === OrganizationConstants.ROOT_ID)){
      this.hasEditPrivileges = false;
      this.hasEditCardPrivileges = false;
    }

    if (!this.isAbiRecord) {
      if (this.hasEditCardPrivileges) {
        this.hasEditPrivileges = true;
      }
    }

    if (!this.isReadOnly) {
      if (!this.hasEditPrivileges) {
        this.isReadOnly = true;
      }
    }
    this.showEditButton = this.determineShowEditButtonState();
  }

}
