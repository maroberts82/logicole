import {Component, OnInit, ViewChild} from '@angular/core';
import {BaseMaintenanceProcedureComponent} from '../base-maintenance-procedure/base-maintenance-procedure.component';
import {MaintenanceProcedure, MaintenanceProcedureTestEquipmentSpecialTool, SpecialCharacter, TestEquipmentSpecialTool} from '@lc-maintenance-procedure-models';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from '../../../../../services/util.service';
import {NgForm} from '@angular/forms';
import {TestEquipmentSpecialToolRef} from '../../../../../models/maintenance/procedure/test-equipment-special-tool-ref.model';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {takeUntil} from 'rxjs/operators';
import {Observable} from 'rxjs';

@Component({
  selector: 'lc-procedure-test-equipment-special-tools',
  templateUrl: './procedure-test-equipment-special-tools.component.html'
})
export class ProcedureTestEquipmentSpecialToolsComponent extends BaseMaintenanceProcedureComponent implements OnInit {
  private NEW_TEST_EQUIPMENT_SPECIAL_TOOL_ACTION_ID = 'newTestEquipmentSpecialTool';
  private ADD_TEST_EQUIPMENT_SPECIAL_TOOL_ACTION_ID = 'addTestEquipmentSpecialTool';
  public readonly TEST_EQUIPMENT_SPECIAL_TOOLS = 'Test Equipment/Special Tools';
  public readonly TEST_EQUIPMENT_SPECIAL_TOOLS_DESCRIPTION = 'Description';
  public isAllowedToEdit: boolean = false;
  public testEquipmentSpecialToolInEdit: MaintenanceProcedureTestEquipmentSpecialTool;
  public testEquipmentSpecialTool: MaintenanceProcedureTestEquipmentSpecialTool;
  public newTestEquipmentSpecialTool: MaintenanceProcedureTestEquipmentSpecialTool;
  public displayTestEquipmentSpecialTools: MaintenanceProcedureTestEquipmentSpecialTool[] = [];
  public testEquipmentSpecialToolOptions: TestEquipmentSpecialTool[] = [];
  public specialCharacters$: Observable<SpecialCharacter[]>;

  @ViewChild('newTestEquipmentSpecialToolForm')
  public newTestEquipmentSpecialToolForm: NgForm;
  @ViewChild('testEquipmentSpecialToolForm')
  public testEquipmentSpecialToolForm: NgForm;

  @ViewChild('testEquipmentSpecialToolsDataWrapper')
  public testEquipmentSpecialToolsDataWrapper: LcDataWrapperComponent;
  public testEquipmentSpecialToolsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'testEquipmentSpecialToolsDataWrapper',
    title: this.TEST_EQUIPMENT_SPECIAL_TOOLS,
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

  private newTestEquipmentSpecialToolHeaderButton: LcHeaderButton = {
    actionId: this.NEW_TEST_EQUIPMENT_SPECIAL_TOOL_ACTION_ID,
    text: 'New', icon: 'fa-plus', isDisabled: this.isEditDisabled,
    callback: () => this.onNew(),
    tooltipSettings: {
      text: 'New',
      ariaLabel: 'New ' + this.TEST_EQUIPMENT_SPECIAL_TOOLS,
      placement: 'top'
    }
  };

  private addTestEquipmentSpecialToolHeaderButton: LcHeaderButton = {
    actionId: this.ADD_TEST_EQUIPMENT_SPECIAL_TOOL_ACTION_ID,
    text: 'Add', icon: 'fa-plus', isDisabled: this.isEditDisabled,
    callback: () => this.onAdd(),
    tooltipSettings: {
      text: 'Add',
      ariaLabel: 'Add ' + this.TEST_EQUIPMENT_SPECIAL_TOOLS,
      placement: 'top'
    }
  };

  constructor(private loginService: LoginService,
              private permissionService: PermissionService,
              private utilService: UtilService,
              private maintenanceProcedureApiService: MaintenanceProcedureApiService,
              private notificationService: NotificationService) {
    super();
  }

  public ngOnInit(): void {
    this.loadTestEquipmentSpecialTools();
    this.loadDropdownOptions();
    this.populateDataWrapperHeaderButtons();
    this.specialCharacters$ = this.maintenanceProcedureApiService.getSpecialCharacters();
  }

  protected editDisabledHasChanged(): void {
    this.populateDataWrapperHeaderButtons();
  }

  private loadTestEquipmentSpecialTools(): void {
    this.mapExtraFields();
    if (this.testEquipmentSpecialToolsDataWrapper && this.testEquipmentSpecialToolsDataWrapper.populateDataList) {
      this.testEquipmentSpecialToolsDataWrapper.populateDataList(this.displayTestEquipmentSpecialTools);
    }
  }

  private mapExtraFields(): void {
    this.displayTestEquipmentSpecialTools = this.maintenanceProcedure.testEquipmentSpecialTools
      ?.map(testEquipmentSpecialTool => {
        return {
          ...testEquipmentSpecialTool,
          description: testEquipmentSpecialTool.testEquipmentSpecialToolRef.description,
          isMarkedForEdit: false,
          isMarkedForDelete: false
        }
      });
  }

  private loadDropdownOptions(): void {
    this.maintenanceProcedureApiService.getTestEquipmentSpecialTools()
      .pipe(takeUntil(this.destroy$))
      .subscribe(testEquipmentSpecialToolOptions => this.testEquipmentSpecialToolOptions = testEquipmentSpecialToolOptions);
  }

  private populateDataWrapperHeaderButtons(): void {
    this.isAllowedToEdit = this.permissionService.checkElements(ElementConstants.MAINTENANCE_PROCEDURES_TEST_EQUIPMENT_SPECIAL_TOOLS_EDIT) && this.isMaintenanceProcedureAtUsersNode(this.loginService.getCurrentUserProfileNodeRefId()) && this.maintenanceProcedure.isActive;
    this.testEquipmentSpecialToolsDataWrapperSettings.headerButtons = [];

    if (this.isAllowedToEdit) {
      this.addTestEquipmentSpecialToolHeaderButton.isDisabled = this.isEditDisabled || !this.utilService.isNullOrEmpty(this.testEquipmentSpecialTool);
      this.newTestEquipmentSpecialToolHeaderButton.isDisabled = this.isEditDisabled;
      this.testEquipmentSpecialToolsDataWrapperSettings.headerButtons.push(this.addTestEquipmentSpecialToolHeaderButton);
      this.testEquipmentSpecialToolsDataWrapperSettings.headerButtons.push(this.newTestEquipmentSpecialToolHeaderButton);
    }
  }

  public trackIndex(index: number): number {
    return index;
  }

  public onNew(): void {
    this.newTestEquipmentSpecialTool = new MaintenanceProcedureTestEquipmentSpecialTool();
    this.newTestEquipmentSpecialTool.testEquipmentSpecialToolRef = new TestEquipmentSpecialToolRef();
    this.onEdit();
  }

  public onSaveNew(): void {
    if (this.newTestEquipmentSpecialToolForm.valid) {
      this.saveNewTestEquipmentSpecialToolAndAddToMaintenanceProcedure();
    } else {
      this.showInvalidFormMessageForNew();
    }
  }

  public onCancelNew(): void {
    this.newTestEquipmentSpecialTool = null;
    this.cancelEdit();
  }

  private cancelEdit(): void {
    this.onCancelEdit();
    this.populateDataWrapperHeaderButtons();
  }

  private saveNewTestEquipmentSpecialToolAndAddToMaintenanceProcedure(): void {
    this.maintenanceProcedureApiService
      .createMaintenanceProcedureTestEquipmentSpecialTool(this.maintenanceProcedure.id, this.newTestEquipmentSpecialTool)
      .pipe(takeUntil(this.destroy$))
      .subscribe(maintenanceProcedure => {
        this.notificationService.successMsg(`New ${this.TEST_EQUIPMENT_SPECIAL_TOOLS} created and added successfully`);
        this.reload(maintenanceProcedure);
        this.loadDropdownOptions();
      });
  }

  public onAdd(): void {
    this.testEquipmentSpecialToolsDataWrapperSettings.headerButtons = [];
    this.testEquipmentSpecialTool = new MaintenanceProcedureTestEquipmentSpecialTool();
    this.onEdit();
  }

  public onSaveAdd(maintenanceProcedureTestEquipmentSpecialTool: MaintenanceProcedureTestEquipmentSpecialTool): void {
    if (this.isAddOrUpdateFormValid()) {
      this.addTestEquipmentSpecialTool(maintenanceProcedureTestEquipmentSpecialTool);
    }
  }

  public onCancelAdd(): void {
    this.testEquipmentSpecialTool = null;
    this.cancelEdit();
  }

  private isAddOrUpdateFormValid(): boolean {
    const isAddOrUpdateFormValid: boolean = this.testEquipmentSpecialToolForm.valid;

    if (!isAddOrUpdateFormValid) {
      this.showInvalidFormMessageForAddOrUpdate();
    }

    return isAddOrUpdateFormValid;
  }

  private addTestEquipmentSpecialTool(maintenanceProcedureTestEquipmentSpecialTool: MaintenanceProcedureTestEquipmentSpecialTool) {
    this.maintenanceProcedureApiService
      .addMaintenanceProcedureTestEquipmentSpecialTool(this.maintenanceProcedure.id, maintenanceProcedureTestEquipmentSpecialTool)
      .pipe(takeUntil(this.destroy$))
      .subscribe(maintenanceProcedure => {
        this.notificationService.successMsg(`${this.TEST_EQUIPMENT_SPECIAL_TOOLS} added successfully`);
        this.reload(maintenanceProcedure);
      });
  }

  public onEditRow(maintenanceProcedureTestEquipmentSpecialTool: MaintenanceProcedureTestEquipmentSpecialTool) {
    this.testEquipmentSpecialToolsDataWrapperSettings.headerButtons = [];
    this.testEquipmentSpecialToolInEdit = this.utilService.deepCopy(maintenanceProcedureTestEquipmentSpecialTool);
    maintenanceProcedureTestEquipmentSpecialTool.isMarkedForEdit = true;
    this.onEdit();
  }

  public onSaveUpdate(maintenanceProcedureTestEquipmentSpecialTool: MaintenanceProcedureTestEquipmentSpecialTool): void {
    if (this.isAddOrUpdateFormValid()) {
      this.updateTestEquipmentSpecialTool(maintenanceProcedureTestEquipmentSpecialTool);
    }
  }

  public onCancelUpdate(maintenanceProcedureTestEquipmentSpecialTool: MaintenanceProcedureTestEquipmentSpecialTool): void {
    const index = this.displayTestEquipmentSpecialTools.findIndex(displayTestEquipmentSpecialTool => maintenanceProcedureTestEquipmentSpecialTool.testEquipmentSpecialToolId === displayTestEquipmentSpecialTool.testEquipmentSpecialToolId);
    this.displayTestEquipmentSpecialTools[index] = this.testEquipmentSpecialToolInEdit;
    this.testEquipmentSpecialToolInEdit = null;
    maintenanceProcedureTestEquipmentSpecialTool.isMarkedForEdit = false;
    this.cancelEdit();
  }

  private updateTestEquipmentSpecialTool(maintenanceProcedureTestEquipmentSpecialTool: MaintenanceProcedureTestEquipmentSpecialTool) {
    this.maintenanceProcedureApiService
      .updateMaintenanceProcedureTestEquipmentSpecialTool(this.maintenanceProcedure.id, maintenanceProcedureTestEquipmentSpecialTool)
      .pipe(takeUntil(this.destroy$))
      .subscribe((maintenanceProcedure) => {
        this.notificationService.successMsg(`${this.TEST_EQUIPMENT_SPECIAL_TOOLS} updated successfully`);
        this.reload(maintenanceProcedure);
      });
  }

  public onRemove(maintenanceProcedureTestEquipmentSpecialTool: MaintenanceProcedureTestEquipmentSpecialTool): void {
    this.testEquipmentSpecialToolsDataWrapperSettings.headerButtons = [];
    maintenanceProcedureTestEquipmentSpecialTool.isMarkedForDelete = true;
    this.onEdit();
  }

  public onCancelRemove(maintenanceProcedureTestEquipmentSpecialTool: MaintenanceProcedureTestEquipmentSpecialTool): void {
    maintenanceProcedureTestEquipmentSpecialTool.isMarkedForDelete = false;
    this.cancelEdit();
  }

  public onConfirmRemove(maintenanceProcedureTestEquipmentSpecialTool: MaintenanceProcedureTestEquipmentSpecialTool): void {
    this.displayTestEquipmentSpecialTools = this.displayTestEquipmentSpecialTools.filter(testEquipmentSpecialTool => !testEquipmentSpecialTool.isMarkedForDelete);
    this.maintenanceProcedureApiService
      .deleteMaintenanceProcedureTestEquipmentSpecialTool(this.maintenanceProcedure.id, maintenanceProcedureTestEquipmentSpecialTool)
      .pipe(takeUntil(this.destroy$))
      .subscribe(maintenanceProcedure => {
        this.notificationService.successMsg(`${this.TEST_EQUIPMENT_SPECIAL_TOOLS} Tool removed successfully`);
        this.reload(maintenanceProcedure);
      });
  }

  private showInvalidFormMessageForNew(): void {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.newTestEquipmentSpecialToolForm));
  }

  private showInvalidFormMessageForAddOrUpdate(): void {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.testEquipmentSpecialToolForm));
  }

  private reload(maintenanceProcedure: MaintenanceProcedure): void {
    this.maintenanceProcedure = maintenanceProcedure;
    this.testEquipmentSpecialTool = null;
    this.newTestEquipmentSpecialTool = null;
    this.testEquipmentSpecialToolInEdit = null;
    this.loadTestEquipmentSpecialTools();
    this.cancelEdit();
  }
}
