import {Component, OnInit, ViewChild} from '@angular/core';
import {BaseMaintenanceProcedureComponent} from '../base-maintenance-procedure/base-maintenance-procedure.component';
import {GenericPart, MaintenanceProcedureGenericPart} from '@lc-maintenance-procedure-models';
import {NgForm} from '@angular/forms';
import {ElementConstants} from '@lc-constants/*';
import {LoginService, NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {map, takeUntil} from 'rxjs/operators';
import {PermissionService} from '../../../../../services/permission.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';

class GenericPartOption extends GenericPart {
  public displayText: string;

  constructor(genericPart: GenericPart) {
    super(genericPart);
    this.displayText = `${genericPart.number} - ${genericPart.description}`;
  }
}

@Component({
  selector: 'lc-procedure-generic-parts',
  templateUrl: './procedure-generic-parts.component.html'
})
export class ProcedureGenericPartsComponent extends BaseMaintenanceProcedureComponent implements OnInit {

  @ViewChild('genericPartsDataWrapper', {static: true})
  public genericPartsDataWrapper: LcDataWrapperComponent;
  public genericPartsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'genericPartsDataWrapper',
    title: 'Generic Parts',
    sortSettings: {
      defaultSortField: 'genericPartRef.number',
      sortDirection: ''
    },
    dataFields: [
      {name: 'genericPartRef.number', label: 'Number', filterable: true, sortable: true},
      {name: 'genericPartRef.description', label: 'Description', filterable: true, sortable: true},
      {name: 'genericPartRef.manufacturer', label: 'Manufacturer', filterable: true, sortable: true},
      {name: 'quantity', label: 'Quantity', filterable: true, sortable: true},
      {name: 'maintenanceIntervalType', label: 'Maintenance Interval Type', filterable: true, sortable: true},
    ],
    paginationSettings: {
      itemsPerPage: 10
    },
    headerButtons: [],
    isCollapsible: true,
    isInnerObject: true
  };

  public displayGenericParts: MaintenanceProcedureGenericPart[] = [];

  private NEW_GENERIC_PART_ACTION_ID = 'newGenericPart';
  private ADD_GENERIC_PART_ACTION_ID = 'addGenericPart';

  private newGenericPartHeaderButton: LcHeaderButton = {
    actionId: this.NEW_GENERIC_PART_ACTION_ID, text: 'New', icon: 'fa-plus', isDisabled: this.isEditDisabled,
    tooltipSettings: {
      text: 'New',
      ariaLabel: 'New Generic Part',
      placement: 'top'
    }
  };

  private addGenericPartHeaderButton: LcHeaderButton = {
    actionId: this.ADD_GENERIC_PART_ACTION_ID, text: 'Add', icon: 'fa-plus', isDisabled: this.isEditDisabled,
    tooltipSettings: {
      text: 'Add',
      ariaLabel: 'Add Generic Part',
      placement: 'top'
    }
  };

  @ViewChild('newGenericPartForm')
  public newGenericPartForm: NgForm;

  @ViewChild('genericPartsForm')
  public genericPartsForm: NgForm;

  public genericPartDropdownOptions: GenericPartOption[] = [];
  public maintenanceIntervalTypeDropdownOptions: string[] = [];
  public isAllowedToEdit: boolean;
  public showDeleteActions: boolean = false;

  public newGenericPart: GenericPart;
  public newGenericPartQuantity: number;
  public newGenericPartMaintenanceIntervalType: string;

  public addGenericPart: MaintenanceProcedureGenericPart;
  public genericPartsInEdit: Map<string, MaintenanceProcedureGenericPart> = new Map<string, MaintenanceProcedureGenericPart>();

  constructor(private loginService: LoginService,
              private maintenanceProcedureApiService: MaintenanceProcedureApiService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              public utilService: UtilService) {
    super();
  }

  private static mapExtraFields(maintenanceProcedureGenericParts: MaintenanceProcedureGenericPart[]): any {
    return maintenanceProcedureGenericParts.map(maintenanceProcedureGenericPart => {
      return {
        ...maintenanceProcedureGenericPart,
        isMarkedForDelete: false,
        isMarkedForEdit: false
      };
    });
  }

  public ngOnInit(): void {
    this.isAllowedToEdit = this.permissionService.checkElements(ElementConstants.MAINTENANCE_PROCEDURES_GENERIC_PARTS_EDIT) && this.isMaintenanceProcedureAtUsersNode(this.loginService.getCurrentUserProfileNodeRefId());
    this.loadMaintenanceProcedureGenericParts();
    this.loadGenericPartDropdownOptions();
    this.loadMaintenanceIntervalTypeDropdownOptions();
    this.populateDataWrapperHeaderButtons();
  }

  protected editDisabledHasChanged(): void {
    this.populateDataWrapperHeaderButtons();
  }

  public loadMaintenanceProcedureGenericParts(): void {
    this.displayGenericParts = ProcedureGenericPartsComponent.mapExtraFields(this.maintenanceProcedure.genericParts);
    if (this.genericPartsDataWrapper && this.genericPartsDataWrapper.populateDataList) {
      this.genericPartsDataWrapper.populateDataList(this.displayGenericParts);
    }
  }

  private loadGenericPartDropdownOptions(): void {
    this.maintenanceProcedureApiService.getGenericParts().pipe(
      takeUntil(this.destroy$),
      map(genericParts => genericParts.map(genericPart => new GenericPartOption(genericPart)))
    ).subscribe(genericPartOptions => this.genericPartDropdownOptions = genericPartOptions);
  }

  private loadMaintenanceIntervalTypeDropdownOptions(): void {
    this.maintenanceProcedureApiService.getMaintenanceIntervalTypes().pipe(
      takeUntil(this.destroy$),
    ).subscribe(maintenanceIntervalTypes => this.maintenanceIntervalTypeDropdownOptions = maintenanceIntervalTypes);
  }

  private populateDataWrapperHeaderButtons(): void {
    this.genericPartsDataWrapperSettings.headerButtons = [];

    if (this.isAllowedToEdit) {
      this.addGenericPartHeaderButton.isDisabled = this.isEditDisabled || !this.utilService.isNullOrEmpty(this.addGenericPart);
      this.newGenericPartHeaderButton.isDisabled = this.isEditDisabled;
      this.genericPartsDataWrapperSettings.headerButtons.push(this.addGenericPartHeaderButton);
      this.genericPartsDataWrapperSettings.headerButtons.push(this.newGenericPartHeaderButton);
    }
  }

  public onGenericPartsHeaderButtonClick(actionId: string): void {
    if (actionId === this.ADD_GENERIC_PART_ACTION_ID) {
      this.onAdd();
    } else if (actionId === this.NEW_GENERIC_PART_ACTION_ID) {
      this.onNew();
    }
  }

  public onAdd(): void {
    this.genericPartsDataWrapperSettings.headerButtons = [];
    this.addGenericPart = new MaintenanceProcedureGenericPart();
    this.onEdit();
  }

  public onNew(): void {
    this.newGenericPart = new GenericPart();
    this.newGenericPartMaintenanceIntervalType = null;
    this.newGenericPartQuantity = null;
    this.onEdit();
  }

  public onEditRow(maintenanceProcedureGenericPart: MaintenanceProcedureGenericPart) {
    this.genericPartsDataWrapperSettings.headerButtons = [];
    this.showDeleteActions = true;
    this.genericPartsInEdit.set(maintenanceProcedureGenericPart.genericPartId, this.utilService.deepCopy(maintenanceProcedureGenericPart));
    maintenanceProcedureGenericPart.genericPartRef['displayText'] = `${maintenanceProcedureGenericPart.genericPartRef.number} - ${maintenanceProcedureGenericPart.genericPartRef.description}`;
    this.onEdit();
  }

  public onSave(maintenanceProcedureGenericPart: MaintenanceProcedureGenericPart): void {
    if (this.genericPartsForm.valid) {
      if (maintenanceProcedureGenericPart.genericPartId) {
        this.updateMaintenanceProcedureGenericPart(maintenanceProcedureGenericPart);
      } else {
        this.addMaintenanceProcedureGenericPart(maintenanceProcedureGenericPart);
      }
    } else {
      this.showInvalidFormMessageForAddOrUpdate();
    }
  }

  public onSaveNewGenericPart(): void {
    if (this.newGenericPartForm.valid) {
      this.saveNewGenericPartAndAddToMaintenanceProcedure();
    } else {
      this.showInvalidFormMessageForNew();
    }
  }

  public trackIndex(index: number, value: MaintenanceProcedureGenericPart): string {
    return value.genericPartId;
  }

  public onRemove(genericPart: MaintenanceProcedureGenericPart): void {
    this.genericPartsDataWrapperSettings.headerButtons = [];
    genericPart.isMarkedForDelete = true;
    this.showDeleteActions = true;
    this.onEdit();
  }

  public onCancelRemove(genericPart: MaintenanceProcedureGenericPart): void {
    genericPart.isMarkedForDelete = false;
    this.showDeleteActions = false;
    this.onCancelEdit();
    this.populateDataWrapperHeaderButtons();
  }

  public onConfirmRemove(maintenanceProcedureGenericPart: MaintenanceProcedureGenericPart): void {
    const procedureGenericParts = this.displayGenericParts.filter(genericPart => !genericPart.isMarkedForDelete);
    this.showDeleteActions = false;
    this.displayGenericParts = procedureGenericParts;
    this.maintenanceProcedureApiService.deleteMaintenanceProcedureGenericPart(this.maintenanceProcedure.id, maintenanceProcedureGenericPart).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.showDeleteActions = false;
      this.onSuccessRefresh(maintenanceProcedure);
      this.loadMaintenanceProcedureGenericParts();
      this.populateDataWrapperHeaderButtons();
      this.notificationService.successMsg('Generic Part removed successfully');
    });
  }

  private showInvalidFormMessageForNew(): void {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.newGenericPartForm));
  }

  private showInvalidFormMessageForAddOrUpdate(): void {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.genericPartsForm));
  }

  private addMaintenanceProcedureGenericPart(maintenanceProcedureGenericPart: MaintenanceProcedureGenericPart) {
    this.maintenanceProcedureApiService.addMaintenanceProcedureGenericPart(this.maintenanceProcedure.id, maintenanceProcedureGenericPart).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.onSuccessRefresh(maintenanceProcedure);
      this.notificationService.successMsg('Generic Part added successfully');
      this.addGenericPart = null;
      this.loadMaintenanceProcedureGenericParts();
      this.populateDataWrapperHeaderButtons();
    });
  }

  private saveNewGenericPartAndAddToMaintenanceProcedure(): void {
    this.maintenanceProcedureApiService.newMaintenanceProcedureGenericPart(
      this.maintenanceProcedure.id,
      this.newGenericPartQuantity,
      this.newGenericPartMaintenanceIntervalType,
      this.newGenericPart).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.onSuccessRefresh(maintenanceProcedure);
      this.notificationService.successMsg('New Generic Part created and added successfully');
      this.newGenericPart = null;
      this.newGenericPartQuantity = null;
      this.newGenericPartMaintenanceIntervalType = null;
      this.loadMaintenanceProcedureGenericParts();
      this.populateDataWrapperHeaderButtons();
      this.loadGenericPartDropdownOptions();
    });
  }

  public onCancelAdd(): void {
    this.addGenericPart = null;
    this.populateDataWrapperHeaderButtons();
    this.onCancelEdit();
  }

  public onCancelNew(): void {
    this.newGenericPart = null;
    this.onCancelEdit();
  }

  private updateMaintenanceProcedureGenericPart(maintenanceProcedureGenericPart: MaintenanceProcedureGenericPart) {
    this.maintenanceProcedureApiService.updateMaintenanceProcedureGenericPart(this.maintenanceProcedure.id, maintenanceProcedureGenericPart).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.showDeleteActions = false;
      this.onSuccessRefresh(maintenanceProcedure);
      this.notificationService.successMsg('Generic Part updated successfully');
      this.genericPartsInEdit.delete(maintenanceProcedureGenericPart.genericPartId);
      this.loadMaintenanceProcedureGenericParts();
      this.populateDataWrapperHeaderButtons();
    });
  }

  public onCancelUpdate(maintenanceProcedureGenericPart: MaintenanceProcedureGenericPart): void {
    this.showDeleteActions = false;
    const index = this.displayGenericParts.findIndex(displayGenericPart => maintenanceProcedureGenericPart.genericPartId === displayGenericPart.genericPartId);
    this.displayGenericParts[index] = this.genericPartsInEdit.get(maintenanceProcedureGenericPart.genericPartId);
    this.genericPartsInEdit.delete(maintenanceProcedureGenericPart.genericPartId);
    this.populateDataWrapperHeaderButtons();
    this.onCancelEdit();
  }
}
