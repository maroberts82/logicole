import {ChangeDetectorRef, Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {forkJoin, Subject} from 'rxjs';
import {PickList} from '../models/pick-list.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {LocationService} from '../../inventory/services/location.service';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {InventorySystem} from '../../inventory/models/inv-system.model';
import {PicklistManagementService} from '../picklist-management/services/picklist-management.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {CurrentUserProfile, OrganizationRef} from '@lc-app-models';
import {InventoryStorageLocation} from '../../inventory/models/inventory-storage-location.model';
import {InventoryStorageLocationRef} from '../../inventory/models/inventory-storage-location-ref.model';
import {PermissionService} from '../../../services/permission.service';
import {InvLocationTypeRef} from '../../inventory/models/inv-location-type-ref.model';
import {NgForm} from '@angular/forms';
import {EStockOwnership} from '../../inventory/models/e-stock-ownership';
import {PickListLayout} from '../../inventory/models/pick-list-layout';
import {UtilService} from '../../../services/util.service';
import {EValuationMethod} from '../../inventory/models/e-valuation-method';

@Component({
  selector: 'lc-picklist-layout',
  templateUrl: './picklist-layout.component.html'
})
export class PicklistLayoutComponent implements OnInit {
  @Output() public hasData = new EventEmitter<boolean>();
  private destroy$: Subject<boolean> = new Subject<boolean>();
  @Input() public showBackButton: boolean = true;
  @Input() public initializePageState: boolean = true;
  public inventorySystemContactEditable: boolean = false;
  public invSystemPickListLayoutEditable: boolean = false;
  public testEmail: string = 'me@me.mil';
  public ownerEdit: InventorySystem = new InventorySystem();
  public pickListLayoutCollapsed: boolean = false;
  public hasEditInventoryOwnerPermission: boolean = true;
  public workPhone: string;
  public mobilePhone: string;
  public isAddingInventorySystem: boolean = false;
  public isEditingInventorySystem: boolean = false;
  public isViewingInventorySystem: boolean = false;
  public isEditingInvSysPickListLayout: boolean = false;
  public breakCollection: string[] = ['Location', 'Customer'];
  public sortCollection: string[][] = [[], [], []];
  public locationSortCollection: string[] = ['Customer', 'ItemID', 'ItemDesc'];
  public customerSortCollection: string[] = ['Location', 'ItemID', 'ItemDesc'];
  public sortEnabled: boolean[] = [true, true, true];
  private VALUATION_METHOD: EValuationMethod = EValuationMethod.NAC;
  public inventorySystemDetailsEditable: boolean = false;

  @ViewChild('editPickListLayoutForm') public editPickListLayoutForm: NgForm;

    constructor(public locationService: LocationService,
              private picklistService: PicklistManagementService,
              private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              private utilService: UtilService,
              private changeDetectorRef: ChangeDetectorRef,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.hasEditInventoryOwnerPermission = this.permissionService.checkElements(ElementConstants.INVENTORY_OWNER_EDIT);
    this.setPickListLayout();
    }

  private handleDisplayMode() {
    if (this.isEditingInvSysPickListLayout) {
      this.invSystemPickListLayoutEditable = false;
    } else {
      this.invSystemPickListLayoutEditable = true;
    }
  }

  private isFormValid(form: NgForm): boolean {
    if (form.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
      return false;
    }
    return true;
  }

  public goBack() {
    this.inventorySystemContactEditable = false;
    this.navigationService.navigateToState(RouteConstants.MY_DASHBOARD, true);
  }

  public editInventorySystemButtonClicked() {
    this.ownerEdit = this.utilService.deepCopy(this.locationService.selectedInventorySystem);
    this.isViewingInventorySystem = false;
    this.isAddingInventorySystem = false;
    this.isEditingInventorySystem = true;
    this.handleDisplayMode();
  }

  public cancelInventorySystemButtonClicked() {
    this.isViewingInventorySystem = true;
    this.isAddingInventorySystem = false;
    this.isEditingInventorySystem = false;
    this.handleDisplayMode();
  }

   private setPickListLayout() {
    if (!this.ownerEdit.pickListLayout) {
      this.ownerEdit.pickListLayout = new PickListLayout();
      this.setOrderEnabledByBreak();
    } else if (!this.ownerEdit.pickListLayout.breakBy) {
      this.setOrderEnabledByBreak();
    } else if (this.ownerEdit.pickListLayout.breakBy === 'Location') {
      this.sortCollection[0] = this.locationSortCollection;
      this.sortCollection[1] = this.locationSortCollection;
      this.sortCollection[2] = this.locationSortCollection;
      this.setOrderEnabledByBreak();
    } else if (this.ownerEdit.pickListLayout.breakBy === 'Customer') {
      this.sortCollection[0] = this.customerSortCollection;
      this.sortCollection[1] = this.customerSortCollection;
      this.sortCollection[2] = this.customerSortCollection;
      this.setOrderEnabledByBreak();
    }

    if (this.ownerEdit.pickListLayout.sortPrimary && this.ownerEdit.pickListLayout.breakBy &&
      !this.ownerEdit.pickListLayout.sortSecondary) {
      this.sortCollection[1] = this.sortCollection[0].filter(f => f !== this.ownerEdit.pickListLayout.sortPrimary);
      this.sortCollection[2] = this.sortCollection[0].filter(f => f !== this.ownerEdit.pickListLayout.sortPrimary);
      this.sortEnabled = [true, true, false];
    }

    if (this.ownerEdit.pickListLayout.sortPrimary && this.ownerEdit.pickListLayout.breakBy
      && this.ownerEdit.pickListLayout.sortSecondary) {
      this.sortCollection[1] = this.sortCollection[0].filter(f => f !== this.ownerEdit.pickListLayout.sortPrimary);
      this.sortCollection[2] = this.sortCollection[0].filter(f => f !== this.ownerEdit.pickListLayout.sortPrimary &&
        f !== this.ownerEdit.pickListLayout.sortSecondary);
      this.sortEnabled = [true, true, true];
    }
  }

  private setOrderEnabledByBreak() {
    if (!this.ownerEdit.pickListLayout.breakBy) {
      this.sortEnabled = [false, false, false];
      this.sortCollection = [];
    } else if (this.ownerEdit.pickListLayout.breakBy) {
      this.sortEnabled = [true, false, false];
    }
  }

  private setOrderEnabledByOrder() {
    if (this.ownerEdit.pickListLayout.sortPrimary && !this.ownerEdit.pickListLayout.sortSecondary) {
      this.sortEnabled = [true, true, false];
    } else if (this.ownerEdit.pickListLayout.sortPrimary && this.ownerEdit.pickListLayout.sortSecondary) {
      this.sortEnabled = [true, true, true];
    }
  }

  public sortValueChanged(field: string) {
    this.setOrderEnabledByOrder();
    if (field === 'primary') {
      this.sortCollection[1] = this.utilService.deepCopy(this.sortCollection[0]);
      this.sortCollection[2] = this.utilService.deepCopy(this.sortCollection[0]);
      if (this.ownerEdit.pickListLayout.sortPrimary) {
        this.sortCollection[1] = this.sortCollection[0].filter(f => f !== this.ownerEdit.pickListLayout.sortPrimary);
        this.sortCollection[2] = this.sortCollection[0].filter(f => f !== this.ownerEdit.pickListLayout.sortPrimary);
        this.ownerEdit.pickListLayout.sortSecondary = '';
        this.ownerEdit.pickListLayout.sortTertiary = '';
        this.changeDetectorRef.detectChanges();
        this.sortEnabled = [true, true, false];
      } else {
        this.ownerEdit.pickListLayout.sortSecondary = '';
        this.ownerEdit.pickListLayout.sortTertiary = '';
        this.changeDetectorRef.detectChanges();
        this.sortEnabled = [true, false, false];
      }
    } else if (field === 'secondary') {
      this.sortCollection[2] = this.utilService.deepCopy(this.sortCollection[0]);
      this.sortCollection[2] = this.sortCollection[0].filter(f => f !== this.ownerEdit.pickListLayout.sortPrimary && f !== this.ownerEdit.pickListLayout.sortSecondary);
      this.changeDetectorRef.detectChanges();
      this.ownerEdit.pickListLayout.sortTertiary = '';
      if (this.ownerEdit.pickListLayout.sortSecondary) {
        this.sortEnabled = [true, true, true];
      } else {
        this.sortEnabled = [true, true, false];
      }
    }
  }

  public breakValueChanged() {
    this.ownerEdit.pickListLayout.sortPrimary = '';
    this.ownerEdit.pickListLayout.sortSecondary = '';
    this.ownerEdit.pickListLayout.sortTertiary = '';
    this.changeDetectorRef.detectChanges();
    this.setPickListLayout();
  }

  public cancelInvSystemPickListLayoutButtonClicked() {
    // this.viewingMode();
    this.isEditingInvSysPickListLayout = false;
    this.handleDisplayMode();
  }

  public editInvSystemPickListLayoutButtonClicked(){
    this.ownerEdit = this.utilService.deepCopy(this.locationService.selectedInventorySystem);
    this.isEditingInvSysPickListLayout = true;
    this.handleDisplayMode();
    this.setPickListLayout();
  }

  public saveInventorySystemPickListLayout() {
    if (this.isFormValid(this.editPickListLayoutForm)) {
      this.locationService.setMobilePhone(this.ownerEdit, this.mobilePhone);
      this.locationService.setWorkPhone(this.ownerEdit, this.workPhone);
      this.ownerEdit.valuationMethod = this.VALUATION_METHOD;
      this.locationService.updateInventorySystem(this.ownerEdit)
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.updateResult(result);
          this.invSystemPickListLayoutEditable = false;
          this.viewingMode();
          this.handleDisplayMode();
        });
    }
  }

  private viewingMode() {
    this.isEditingInvSysPickListLayout = false;
    this.isEditingInventorySystem = false;
    this.isAddingInventorySystem = false;
    this.isViewingInventorySystem = true;
  }

  private updateResult(inventorySystem: InventorySystem) {
    this.locationService.selectedInventorySystem = this.utilService.deepCopy(inventorySystem);
    this.notificationService.successMsg('Inventory Owner ' + this.locationService.selectedInventorySystem.name + ' has been saved');
    this.inventorySystemDetailsEditable = false;
  }
}
