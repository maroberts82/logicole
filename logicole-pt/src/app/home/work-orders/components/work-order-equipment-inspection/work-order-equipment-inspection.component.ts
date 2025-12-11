import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcExportSettings, LcHeaderButton} from '@lc-common-components';
import {WorkOrdersService} from '../../services/work-orders.service';
import {EquipmentInspection} from '../../models/equipment-inspection.model';
import {Comment} from '../../models/comment.model';
import {EquipmentInspectionStatusEnum} from '../../models/equipment-inspection-status.enum';
import {takeUntil} from 'rxjs/operators';
import {LoggerService, NotificationService} from '../../../../services/core';
import {UtilService} from '../../../../services/util.service';
import {WorkflowService} from '../../../../services/workflow.service';
import {DatePipe} from '@angular/common';
import {ContentConstants, ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../services/permission.service';
import {WorkOrder} from '../../models/work-order.model';

@Component({
  selector: 'lc-work-order-equipment-inspection',
  templateUrl: './work-order-equipment-inspection.component.html'
})
export class WorkOrderEquipmentInspectionComponent implements OnInit, OnChanges, OnDestroy {

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public isEditDisabled: boolean;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public displayEquipmentList: Array<EquipmentInspection> = [];
  public entireEquipmentList: Array<EquipmentInspection> = [];
  public originalInspectionList: Array<EquipmentInspection> = [];
  public editingEquipmentInspectionList: boolean = false;

  private EDIT_WORK_ORDERS_ACTION_ID = 'editWorkOrders';
  private CANCEL_EDIT_WORK_ORDERS_ACTION_ID = 'cancelEditWorkOrders';
  private SAVE_WORK_ORDERS_ACTION_ID = 'saveWorkOrders';

  public PASSED: string = EquipmentInspectionStatusEnum.PASSED;
  public FAILED: string = EquipmentInspectionStatusEnum.FAILED;
  public UNDETERMINED: string = EquipmentInspectionStatusEnum.UNDETERMINED;
  public isAllowedToEditEquipmentInspectionElement: boolean;

  private editEquipmentHeaderButton: LcHeaderButton = {
    actionId: this.EDIT_WORK_ORDERS_ACTION_ID,
    text: 'Edit',
    icon: 'fas fa-pencil-alt',
    tooltipSettings: {
      text: 'Edit Work Order Selections',
      placement: 'right',
      ariaLabel: 'Edit Work Order Selections'
    }
  };
  private cancelEditHeaderButton: LcHeaderButton = {
    actionId: this.CANCEL_EDIT_WORK_ORDERS_ACTION_ID,
    text: 'Cancel',
    icon: 'fas fa-times',
    tooltipSettings: {
      text: 'Cancel Work Order Edit',
      placement: 'right',
      ariaLabel: 'Cancel Work Order Edit'
    }
  };
  private saveEquipmentHeaderButton: LcHeaderButton = {
    actionId: this.SAVE_WORK_ORDERS_ACTION_ID,
    text: 'Save',
    icon: 'fas fa-save',
    tooltipSettings: {
      text: 'Save Work Order Selections',
      placement: 'right',
      ariaLabel: 'Save Work Order Selections'
    }
  };

  private equipmentExportSettings: LcExportSettings = {
    generateHeaders: true,
    fileName: 'equipmentInspectionStatus',
    columns: [
      {fieldName: 'equipmentIdentifier', header: 'Equipment Identifier'},
      {fieldName: 'equipmentInspectionStatus', header: 'Inspection Status'},
      {fieldName: 'comment', header: 'Comment'},
      {fieldName: 'displayDate', header: 'Status Change Date'}
    ]
  };

  @ViewChild('equipmentInspectionDataWrapper', {static: true})
  public equipmentInspectionDataWrapper: LcDataWrapperComponent;
  public equipmentDataWrapperSettings: LcDataWrapperSettings = {
    id: 'equipmentDataWrapper',
    title: 'Equipment Inspections',
    headerButtons: [],
    isInnerObject: true,
    dataFields: [
      {label: 'Equipment Identifier', name: 'equipmentIdentifier', sortable: true, filterable: true, exportable: true},
      {label: 'Inspection Status', name: 'equipmentInspectionStatus', sortable: true, filterable: true, exportable: true},
      {label: 'Comment', name: 'comment', sortable: true, filterable: true, exportable: true},
      {label: 'Status Change Date', name: 'displayDate', sortable: true, filterable: true, exportable: true}
    ],
    paginationSettings: {
      itemsPerPage: 10
    },
    exportSettings: this.equipmentExportSettings,
    isCollapsible: true
  };

  constructor(
    public workOrdersService: WorkOrdersService,
    private datePipe: DatePipe,
    private notificationService: NotificationService,
    private utilService: UtilService,
    private workflowService: WorkflowService,
    private logger: LoggerService,
    private permissionService: PermissionService,
  ) {
  }

  public ngOnInit(): void {
    this.updatePermissions();
    this.updateDataList();

    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrdersService.refreshWorkOrders$,
      this.updateDataList.bind(this));

    this.workflowService.$refreshWorkflowDependentButtons
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => this.resetHeaderButtons());

    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrdersService.updatePermissions$,
      this.updatePermissions.bind(this));
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.workOrder) {
      this.updateDataList();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private updateDataList(): void {
    const equipmentInspectionList: Array<EquipmentInspection> = this.workOrder.equipmentInspectionList || [];
    this.entireEquipmentList = this.mapExtraFields(equipmentInspectionList);
    this.displayEquipmentList = this.entireEquipmentList;
  }

  public updateEquipmentIdentifier(equipmentItem: EquipmentInspection) {
    try {
      return this.workOrder.assetRefs.find(e => e.id === equipmentItem.equipmentId).identifier;
    } catch {
      return '';
    }
  }

  public onHeaderButtonClicked(actionId: string) {
    if (actionId === this.EDIT_WORK_ORDERS_ACTION_ID) {
      if (this.isEditDisabled) {
        this.notificationService.warningMsg('Cannot edit while another area is being edited');
        return;
      }
      this.editEquipmentInspectionList();
    } else if (actionId === this.SAVE_WORK_ORDERS_ACTION_ID) {
      this.saveEquipmentInspectionList();
    } else if (actionId === this.CANCEL_EDIT_WORK_ORDERS_ACTION_ID) {
      this.cancelEditEquipmentInspectionList();
    } else {
      this.logger.error('unknown action id');
    }
  }

  private mapExtraFields(equipment: EquipmentInspection[]): EquipmentInspection[] {
    return equipment.map(e => ({
      ...e,
      equipmentIdentifier: this.updateEquipmentIdentifier(e),
      originalEquipmentInspectionStatus: e.equipmentInspectionStatus,
      originalComment: e.comment,
      'displayDate': this.datePipe.transform(e.statusDate, ContentConstants.FORMAT_DATE_TIME)
    }));
  }

  private resetHeaderButtons(): void {
    this.removeHeaderButton(this.saveEquipmentHeaderButton);
    this.removeHeaderButton(this.cancelEditHeaderButton);
    if (this.workOrder.workflowState.currentPosition < 2 && this.isAllowedToEditEquipmentInspectionElement) {
      this.addHeaderButton(this.editEquipmentHeaderButton);
    } else {
      this.removeHeaderButton(this.editEquipmentHeaderButton);
    }
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    if (!this.equipmentDataWrapperSettings.headerButtons.includes(lcHeaderButton)) {
      this.equipmentDataWrapperSettings.headerButtons.push(lcHeaderButton);
    }
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.equipmentDataWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  public editEquipmentInspectionList() {
    this.editingEquipmentInspectionList = true;
    this.removeHeaderButton(this.editEquipmentHeaderButton);
    this.addHeaderButton(this.saveEquipmentHeaderButton);
    this.addHeaderButton(this.cancelEditHeaderButton);

    this.originalInspectionList = this.utilService.deepCopy(this.mapExtraFields(this.workOrder.equipmentInspectionList));
    this.editTriggered.emit(true);
  }

  public saveEquipmentInspectionList() {
    this.entireEquipmentList.forEach(equipment => {
      const origEquip = this.originalInspectionList.find(e => e.equipmentId === equipment.equipmentId);
      if (equipment.comment !== origEquip.comment || equipment.equipmentInspectionStatus !== origEquip.equipmentInspectionStatus) {
        equipment.statusDate = new Date();
      }
    });
    this.workOrdersService.startWorkOrderEdit(this.workOrder);
    this.workOrdersService.editWorkOrder.equipmentInspectionList = this.entireEquipmentList.map(e => ({...e}));
    this.workOrdersService.updateWorkOrderEquipmentInspections()
      .pipe(takeUntil(this.destroy$))
      .subscribe(data => {
          this.workOrder = data;
          this.resetHeaderButtons();
          this.editingEquipmentInspectionList = false;
          this.equipmentInspectionDataWrapper.populateDataList(this.mapExtraFields(this.entireEquipmentList));
          this.originalInspectionList = [];
        this.notificationService.successMsg('Equipment Inspection update saved successfully');
        this.editTriggered.emit(false);
        }, error => {
          this.cancelEditEquipmentInspectionList();
        }
      );
  }

  public cancelEditEquipmentInspectionList() {
    this.resetHeaderButtons();
    this.equipmentInspectionDataWrapper.populateDataList(this.originalInspectionList);
    this.editingEquipmentInspectionList = false;
    this.editTriggered.emit(false);
  }

  private updatePermissions(): void {
    this.isAllowedToEditEquipmentInspectionElement = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_EDIT_EQUIPMENT_INSPECTION)
      && this.workOrdersService.isAllowedToEditWorkOrder;

    this.resetHeaderButtons();
  }

  private resetComponent(): void {
    this.originalInspectionList = [];
  }

  public onClickInspectionStatus(equipment: EquipmentInspection, value: string): void {
    equipment.equipmentInspectionStatus = value;
    equipment.manuallyClicked = true;
  }

  public onApplyStatusToAll(value: string): void {
    this.entireEquipmentList.forEach(e => {
      e.equipmentInspectionStatus = value;
    });
    this.equipmentInspectionDataWrapper.populateDataList(this.mapExtraFields(this.entireEquipmentList));
  }

  public onApplyCommentToAll(value: string): void {
    this.entireEquipmentList.forEach(e => {
      e.comment = value;
    });
    this.equipmentInspectionDataWrapper.populateDataList(this.mapExtraFields(this.entireEquipmentList));
  }

  public trackByEquipmentId(index: number, equipment: EquipmentInspection) {
    return equipment.equipmentId;
  }
}
