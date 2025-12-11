import {Component, OnInit, ViewChild} from '@angular/core';
import {BaseMaintenanceProcedureComponent} from '../base-maintenance-procedure/base-maintenance-procedure.component';
import {MaintenanceProcedure, MaintenanceProcedureMiscellaneousSupply, MiscellaneousSupply, SpecialCharacter} from '@lc-maintenance-procedure-models';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from '../../../../../services/util.service';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {Observable} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {ElementConstants} from '@lc-constants/*';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'lc-procedure-miscellaneous-supplies',
  templateUrl: './procedure-miscellaneous-supplies.component.html'
})
export class ProcedureMiscellaneousSuppliesComponent extends BaseMaintenanceProcedureComponent implements OnInit {
  public readonly MISCELLANEOUS_SUPPLY = 'Miscellaneous Supply';
  public readonly DESCRIPTION = 'Description';

  @ViewChild('newMiscellaneousSupplyForm')
  public newMiscellaneousSupplyForm: NgForm;
  @ViewChild('miscellaneousSupplyForm')
  public miscellaneousSupplyForm: NgForm;

  @ViewChild(LcDataWrapperComponent)
  public miscellaneousSuppliesDataWrapper: LcDataWrapperComponent;
  public miscellaneousSuppliesDataWrapperSettings: LcDataWrapperSettings = {
    id: 'miscellaneousSuppliesDataWrapper',
    title: 'Miscellaneous Supplies',
    sortSettings: {
      defaultSortField: 'description',
      sortDirection: ''
    },
    dataFields: [
      {name: 'description', label: 'Description', filterable: true, sortable: true}
    ],
    paginationSettings: {
      itemsPerPage: 10
    },
    isInnerObject: true,
    isCollapsible: true
  };

  private newMiscellaneousSupplyHeaderButton: LcHeaderButton = {
    actionId: 'newMiscellaneousSupply',
    text: 'New', icon: 'fa-plus', isDisabled: this.isEditDisabled,
    tooltipSettings: {
      text: 'New Miscellaneous Supply',
      placement: 'right',
      ariaLabel: 'New Miscellaneous Supply'
    },
    callback: () => this.onNew()
  };

  private addMiscellaneousSupplyHeaderButton: LcHeaderButton = {
    actionId: 'addMiscellaneousSupply',
    text: 'Add', icon: 'fa-plus', isDisabled: this.isEditDisabled,
    tooltipSettings: {
      text: 'Add Miscellaneous Supply',
      placement: 'right',
      ariaLabel: 'Add Miscellaneous Supply'
    },
    callback: () => this.onAdd()
  };

  public displaySupplies: MaintenanceProcedureMiscellaneousSupply[] = [];
  public miscellaneousSupplyOptions: MiscellaneousSupply[] = [];
  public specialCharacters$: Observable<SpecialCharacter[]>;
  public isAllowedToEdit: boolean = false;

  public miscellaneousSupplyInEdit: MaintenanceProcedureMiscellaneousSupply;
  public miscellaneousSupply: MaintenanceProcedureMiscellaneousSupply;
  public newMiscellaneousSupply: MaintenanceProcedureMiscellaneousSupply;

  constructor(private loginService: LoginService,
              private permissionService: PermissionService,
              private utilService: UtilService,
              private maintenanceProcedureApiService: MaintenanceProcedureApiService,
              private notificationService: NotificationService) {
    super();
  }

  public ngOnInit(): void {
    this.loadMiscellaneousSupplies();
    this.loadDropdownOptions();
    this.populateDataWrapperHeaderButtons();
    this.specialCharacters$ = this.maintenanceProcedureApiService.getSpecialCharacters();
  }

  protected editDisabledHasChanged(): void {
    this.populateDataWrapperHeaderButtons();
  }

  private loadMiscellaneousSupplies(): void {
    this.mapExtraFields();
    if (this.miscellaneousSuppliesDataWrapper && this.miscellaneousSuppliesDataWrapper.populateDataList) {
      this.miscellaneousSuppliesDataWrapper.populateDataList(this.displaySupplies);
    }
  }

  private mapExtraFields(): void {
    this.displaySupplies = this.maintenanceProcedure.miscellaneousSupplies
      ?.map(miscellaneousSupply => {
        return {
          ...miscellaneousSupply,
          description: miscellaneousSupply.miscellaneousSupplyRef.description,
          isMarkedForEdit: false,
          isMarkedForDelete: false
        }
      });
  }

  private loadDropdownOptions(): void {
    this.maintenanceProcedureApiService.getMiscellaneousSupplies()
      .pipe(takeUntil(this.destroy$))
      .subscribe(miscellaneousSupplyOptions => this.miscellaneousSupplyOptions = miscellaneousSupplyOptions);
  }

  private populateDataWrapperHeaderButtons(): void {
    this.isAllowedToEdit = this.permissionService.checkElements(ElementConstants.MAINTENANCE_PROCEDURES_MISCELLANEOUS_SUPPLY_EDIT) && this.isMaintenanceProcedureAtUsersNode(this.loginService.getCurrentUserProfileNodeRefId()) && this.maintenanceProcedure.isActive;
    this.miscellaneousSuppliesDataWrapperSettings.headerButtons = [];

    if (this.isAllowedToEdit) {
      this.addMiscellaneousSupplyHeaderButton.isDisabled = this.isEditDisabled || !this.utilService.isNullOrEmpty(this.miscellaneousSupply);
      this.newMiscellaneousSupplyHeaderButton.isDisabled = this.isEditDisabled;
      this.miscellaneousSuppliesDataWrapperSettings.headerButtons.push(this.addMiscellaneousSupplyHeaderButton);
      this.miscellaneousSuppliesDataWrapperSettings.headerButtons.push(this.newMiscellaneousSupplyHeaderButton);
    }
  }

  public trackIndex(index: number): number {
    return index;
  }

  public onNew(): void {
    this.newMiscellaneousSupply = new MaintenanceProcedureMiscellaneousSupply();
    this.newMiscellaneousSupply.miscellaneousSupplyRef = new MiscellaneousSupply();
    this.onEdit();
  }

  public onSaveNew(): void {
    if (this.newMiscellaneousSupplyForm.valid) {
      this.saveNewTestEquipmentSpecialToolAndAddToMaintenanceProcedure();
    } else {
      this.showInvalidFormMessageForNew();
    }
  }

  public onCancelNew(): void {
    this.newMiscellaneousSupply = null;
    this.cancelEdit();
  }

  private cancelEdit(): void {
    this.onCancelEdit();
    this.populateDataWrapperHeaderButtons();
  }

  private saveNewTestEquipmentSpecialToolAndAddToMaintenanceProcedure(): void {
    this.maintenanceProcedureApiService
      .createMaintenanceProcedureMiscellaneousSupply(this.maintenanceProcedure.id, this.newMiscellaneousSupply)
      .pipe(takeUntil(this.destroy$))
      .subscribe(maintenanceProcedure => {
        this.notificationService.successMsg(`New ${this.MISCELLANEOUS_SUPPLY} created and added successfully`);
        this.reload(maintenanceProcedure);
        this.loadDropdownOptions();
      });
  }

  public onAdd(): void {
    this.miscellaneousSuppliesDataWrapperSettings.headerButtons = [];
    this.miscellaneousSupply = new MaintenanceProcedureMiscellaneousSupply();
    this.onEdit();
  }

  public onSaveAdd(miscellaneousSupply: MaintenanceProcedureMiscellaneousSupply): void {
    if (this.isAddOrUpdateFormValid()) {
      this.addMiscellaneousSupply(miscellaneousSupply);
    }
  }

  public onCancelAdd(): void {
    this.miscellaneousSupply = null;
    this.cancelEdit();
  }

  private isAddOrUpdateFormValid(): boolean {
    const isAddOrUpdateFormValid: boolean = this.miscellaneousSupplyForm.valid;

    if (!isAddOrUpdateFormValid) {
      this.showInvalidFormMessageForAddOrUpdate();
    }

    return isAddOrUpdateFormValid;
  }

  private addMiscellaneousSupply(miscellaneousSupply: MaintenanceProcedureMiscellaneousSupply) {
    this.maintenanceProcedureApiService
      .addMaintenanceProcedureMiscellaneousSupply(this.maintenanceProcedure.id, miscellaneousSupply)
      .pipe(takeUntil(this.destroy$))
      .subscribe(maintenanceProcedure => {
        this.notificationService.successMsg(`${this.MISCELLANEOUS_SUPPLY} added successfully`);
        this.reload(maintenanceProcedure);
      });
  }

  public onEditRow(miscellaneousSupply: MaintenanceProcedureMiscellaneousSupply) {
    this.miscellaneousSuppliesDataWrapperSettings.headerButtons = [];
    this.miscellaneousSupplyInEdit = this.utilService.deepCopy(miscellaneousSupply);
    miscellaneousSupply.isMarkedForEdit = true;
    this.onEdit();
  }

  public onSaveUpdate(miscellaneousSupply: MaintenanceProcedureMiscellaneousSupply): void {
    if (this.isAddOrUpdateFormValid()) {
      this.updateMiscellaneousSupply(miscellaneousSupply);
    }
  }

  public onCancelUpdate(miscellaneousSupply: MaintenanceProcedureMiscellaneousSupply): void {
    const index = this.displaySupplies.findIndex(displayMiscellaneousSupply => miscellaneousSupply.miscellaneousSupplyId === displayMiscellaneousSupply.miscellaneousSupplyId);
    this.displaySupplies[index] = this.miscellaneousSupplyInEdit;
    this.miscellaneousSupplyInEdit = null;
    miscellaneousSupply.isMarkedForEdit = false;
    this.cancelEdit();
  }

  private updateMiscellaneousSupply(miscellaneousSupply: MaintenanceProcedureMiscellaneousSupply) {
    this.maintenanceProcedureApiService
      .updateMaintenanceProcedureMiscellaneousSupply(this.maintenanceProcedure.id, miscellaneousSupply)
      .pipe(takeUntil(this.destroy$))
      .subscribe((maintenanceProcedure) => {
        this.notificationService.successMsg(`${this.MISCELLANEOUS_SUPPLY} updated successfully`);
        this.reload(maintenanceProcedure);
      });
  }

  public onRemove(miscellaneousSupply: MaintenanceProcedureMiscellaneousSupply): void {
    this.miscellaneousSuppliesDataWrapperSettings.headerButtons = [];
    miscellaneousSupply.isMarkedForDelete = true;
    this.onEdit();
  }

  public onCancelRemove(miscellaneousSupply: MaintenanceProcedureMiscellaneousSupply): void {
    miscellaneousSupply.isMarkedForDelete = false;
    this.cancelEdit();
  }

  public onConfirmRemove(miscellaneousSupply: MaintenanceProcedureMiscellaneousSupply): void {
    this.maintenanceProcedureApiService
      .deleteMaintenanceProcedureMiscellaneousSupply(this.maintenanceProcedure.id, miscellaneousSupply)
      .pipe(takeUntil(this.destroy$))
      .subscribe(maintenanceProcedure => {
        this.notificationService.successMsg(`${this.MISCELLANEOUS_SUPPLY} Tool removed successfully`);
        this.reload(maintenanceProcedure);
      });
  }

  private showInvalidFormMessageForNew(): void {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.newMiscellaneousSupplyForm));
  }

  private showInvalidFormMessageForAddOrUpdate(): void {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.miscellaneousSupplyForm));
  }

  private reload(maintenanceProcedure: MaintenanceProcedure): void {
    this.maintenanceProcedure = maintenanceProcedure;
    this.miscellaneousSupply = null;
    this.newMiscellaneousSupply = null;
    this.miscellaneousSupplyInEdit = null;
    this.loadMiscellaneousSupplies();
    this.cancelEdit();
  }
}
