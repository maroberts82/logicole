import {
  Component,
  DoCheck,
  forwardRef,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  SimpleChanges,
  ViewChild
} from '@angular/core';
import {
  AbstractControl,
  ControlContainer,
  ControlValueAccessor,
  FormControl,
  NG_VALIDATORS,
  NG_VALUE_ACCESSOR,
  NgControl,
  NgForm,
  ValidationErrors
} from '@angular/forms';
import {Item} from '../../../../models/item.model';
import {DropDownListsApiService} from '../../../../services/drop-down-lists-api/drop-down-lists-api.service';
import {PackageUnitApiService} from '../../../../services/package-unit-api/package-unit-api.service';
import {PackagingLabelsService} from '../../../../services/packaging-labels/packaging-labels.service';
import {UtilService} from '../../../../../../services/util.service';
import {PackagingDetailsComponent} from './packaging-details/packaging-details.component';
import {ItemService} from '../../../../item-management/services/item.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {ItemUpdateService} from '../../../../item-management/services/item-update.service';
import {ElementConstants, OrganizationConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {ExpandCollapseEditService} from '../../form-controls/lc-expand-collapse-with-edit/services/expand-collapse-edit.service';
import {CatalogPermissionsUtilityService} from '../../../../services/catalog-permissions-utility/catalog-permissions-utility.service';

@Component({
  selector: 'lc-packaging',
  templateUrl: './packaging.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class PackagingComponent implements OnInit, OnChanges, OnDestroy {
  @Input() public item: Item;
  @Input() public isReadOnly: boolean;
  // 'item', 'catalog', 'abi', 'sourcing'
  @Input() public pageDisplayMode: string = 'item';
  @ViewChild('packagingDetailsComponent') public packagingDetailsComponent: PackagingDetailsComponent;

  public editPackagingAttributes: string = ElementConstants.CATALOG_ITEM_PACKAGING_UPDATE;
  public showEditButton: boolean = false;
  public showSaveCancelButtons: boolean = false;
  public hasEditCardPrivileges: boolean = false;
  public isNsnManager: boolean = false;
  public isAbiRecord: boolean = false;

  public hasEditPrivileges: boolean = false;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public labels: any = {};
  public epsilon: number = Number.MIN_VALUE;

  constructor(protected permissionService: PermissionService,
              protected catalogPermissionsUtilityService: CatalogPermissionsUtilityService,
              public dropDownListsApiService: DropDownListsApiService,
              public packageUnitApiService: PackageUnitApiService,
              public packagingLabelsService: PackagingLabelsService,
              public utilService: UtilService,
              public itemService: ItemService,
              public notificationService: NotificationService,
              public itemUpdateService: ItemUpdateService,
              public expandCollapseEditService: ExpandCollapseEditService,
              private loginService: LoginService) {
    this.labels = this.utilService.deepCopy(packagingLabelsService.labels);
  }

  public ngOnInit() {
    this.packageUnitApiService.loadDropDownLists();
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

  public isPackagingDetailsRowComponentVisible(): boolean {
    return this.packagingDetailsComponent.isPackagingDetailsRowComponentVisible();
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
    if (this.packagingDetailsComponent.hasQuantityDivisibleError) {
      this.notificationService.errorMsg(this.packagingDetailsComponent.packagingQuantityErrorMessage);
    } else {
      this.itemService.updatePackagingAttributes(this.itemService.getItemUpdateRequest(this.item))
        .pipe(
          takeUntil(this.destroy$))
        .subscribe(result => {
          this.itemService.resetStates();
          this.itemUpdateService.processItemUpdateResult(result, this.labels);
          this.itemService.selectedItem = result.databaseItem;
          if (result.updatedSuccessfully) {
            this.revertToReadOnlyMode();
          }
        });
    }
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

  private onItemChanged(): void {
    if (this.item.catalogSource === 'ABI') {
      this.isAbiRecord = true;
    }

    // this.hasEditPrivileges = false;
    this.hasEditCardPrivileges = this.permissionService.checkElements(this.editPackagingAttributes);
    this.isNsnManager = this.catalogPermissionsUtilityService.isNsnManager();

    if (this.utilService.isNullOrUndefined(this.item) || this.utilService.isNullOrUndefined(this.item.managedByNodeRef)) {
      // do nothing
    } else if ((this.pageDisplayMode === 'catalog') && (this.item.managedByNodeRef.id === OrganizationConstants.ROOT_ID)) {
      this.hasEditPrivileges = false;
      this.hasEditCardPrivileges = false;
      this.isReadOnly = true;
    }

    if (!this.isAbiRecord) {
      if (this.hasEditCardPrivileges || this.isNsnManager) {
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
