import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Observable} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBox2Component} from '@lc-common-components';
import {NgForm} from '@angular/forms';
import {SpecialCharacter, TestEquipmentSpecialTool} from '@lc-maintenance-procedure-models';
import {MessageBoxConfiguration} from '@lc-app-models';
import {MaintenanceProcedureApiService} from '../../../../maintenance-procedure/services/maintenance-procedure-api.service';
import {PermissionService} from '../../../../../../services/permission.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {ElementConstants} from '@lc-constants/*';
import {takeUntil} from 'rxjs/operators';
import {BaseReferenceDataComponent} from "../../base-reference-data/base-reference-data.component";

@Component({
  selector: 'lc-test-equipment-special-tools',
  templateUrl: './test-equipment-special-tools.component.html'
})
export class TestEquipmentSpecialToolsComponent extends BaseReferenceDataComponent<TestEquipmentSpecialTool> implements OnInit, OnDestroy {

  @ViewChild('equipmentAndToolsDataWrapper', {static: true})
  public equipmentAndToolsDataWrapper: LcDataWrapperComponent;
  @ViewChild('newEquipmentAndToolForm', {static: false})
  public newEquipmentAndToolForm: NgForm;

  public displayedEquipmentAndTools: Array<TestEquipmentSpecialTool> = [];
  public readonly dataReferenceTitle: string = 'Test Equipment/Special Tools';
  public isAllowedToCreate: boolean;
  public newEquipmentAndTool: TestEquipmentSpecialTool;
  public editEquipmentAndTool: TestEquipmentSpecialTool;
  public isAllowedToEdit: boolean;
  public isAllowedToDelete: boolean;
  public specialCharacters$: Observable<SpecialCharacter[]>;

  public equipmentAndToolsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'equipmentAndToolsDataWrapper',
    title: 'Test Equipment/Special Tools',
    dataFields: [
      {name: 'description', label: 'Description', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Description', fieldName: 'description'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}
      ],
      generateHeaders: true,
      fileName: 'testEquipmentSpecialTools',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBox2Component;
  public messageConfig: MessageBoxConfiguration = {
    showButtons: 'showYesNoButtons',
  };

  constructor(private maintenanceProcedureApiService: MaintenanceProcedureApiService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
    super();
  }

  public ngOnInit(): void {
    this.isAllowedToCreate = this.permissionService.checkElements(ElementConstants.MAINTENANCE_REFERENCE_DATA_TEST_EQUIPMENT_SPECIAL_TOOLS_CREATE);
    this.isAllowedToEdit = this.permissionService.checkElements(ElementConstants.MAINTENANCE_REFERENCE_DATA_TEST_EQUIPMENT_SPECIAL_TOOLS_EDIT);
    this.isAllowedToDelete = this.permissionService.checkElements(ElementConstants.MAINTENANCE_REFERENCE_DATA_TEST_EQUIPMENT_SPECIAL_TOOLS_DELETE);

    this.loadEquipmentAndTools();

    this.specialCharacters$ = this.maintenanceProcedureApiService.getSpecialCharacters();
  }

  private loadEquipmentAndTools(): void {
    this.maintenanceProcedureApiService.getTestEquipmentSpecialTools()
      .pipe(takeUntil(this.destroy$))
      .subscribe(equipmentAndTools => this.equipmentAndToolsDataWrapper.populateDataList(equipmentAndTools));
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onDataDisplayUpdated(equipmentAndTools: TestEquipmentSpecialTool[]): void {
    this.displayedEquipmentAndTools = equipmentAndTools || [];
  }

  public trackEquipmentAndTools(index: number, equipmentAndTool: TestEquipmentSpecialTool) {
    return equipmentAndTool.id;
  }

  public onNewEquipmentAndTool(): void {
    this.newEquipmentAndTool = new TestEquipmentSpecialTool();
    this.onNew();
  }

  public onCancelNewEquipmentAndTool(): void {
    this.newEquipmentAndTool = null;
    this.onCancelNew();
  }

  public onSaveNewEquipmentAndTool(): void {
    if (this.newEquipmentAndToolForm.valid) {
      this.createNewEquipmentAndTool();
      this.onSaveNew();
    } else {
      this.showInvalidFormMessage();
    }
  }

  private createNewEquipmentAndTool(): void {
    this.maintenanceProcedureApiService.createTestEquipmentSpecialTool(this.newEquipmentAndTool)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Test Equipment/Special Tool was successfully added');
        this.loadEquipmentAndTools();
        this.newEquipmentAndTool = null;
      });
  }

  private showInvalidFormMessage(): void {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.newEquipmentAndToolForm));
  }

  public onEditEquipmentTool(equipmentAndTool: TestEquipmentSpecialTool): void {
    this.editEquipmentAndTool = this.utilService.deepCopy(equipmentAndTool);
    this.onEdit();
  }

  public onSaveEdit(): void {
    this.maintenanceProcedureApiService.updateTestEquipmentSpecialTool(this.editEquipmentAndTool)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Test Equipment/Special Tool was successfully updated');
        this.loadEquipmentAndTools();
        this.onEditSave();
        this.editEquipmentAndTool = null;
      });
  }

  public onRemove(): void {
    this.onEdit();
  }

  public onCancelRemove(): void {
    this.onCancelEdit();
  }

  public onCancelEditEquipmentTool(): void {
    this.editEquipmentAndTool = null;
    this.onCancelEdit();
  }

  public onConfirmRemove(equipmentAndTool: TestEquipmentSpecialTool): void {
    this.maintenanceProcedureApiService.deleteTestEquipmentSpecialToolById(equipmentAndTool.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Test Equipment/Special Tool was successfully deleted');
        this.loadEquipmentAndTools();
        this.onRemoveConfirm();
      });
  }

}
