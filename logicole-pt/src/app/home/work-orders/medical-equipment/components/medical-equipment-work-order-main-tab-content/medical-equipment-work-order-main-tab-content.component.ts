import {Component} from '@angular/core';
import {MedicalEquipmentWorkOrderService} from '../../services/medical-equipment-work-order.service';
import {WorkflowItem} from '../../../../../common-components/lc-workflow/models/workflow-item';
import {BaseWorkOrderComponent} from '../../../core-work-orders/components/base-work-order/base-work-order.component';
import {WorkOrder} from '../../../models/work-order.model';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-medical-equipment-work-order-main-tab-content',
  templateUrl: './medical-equipment-work-order-main-tab-content.component.html'
})
export class MedicalEquipmentWorkOrderMainTabContentComponent extends BaseWorkOrderComponent<WorkOrder> {
  public readonly MEDICAL_EQUIPMENT_WORK_ORDERS_WORKFLOW_ACTIONS: string = ElementConstants.MEDICAL_EQUIPMENT_WORK_ORDERS_WORKFLOW_ACTIONS;

  constructor(public workOrderService: MedicalEquipmentWorkOrderService) {
    super();
  }

  public onActionSuccess(workflowItem: WorkflowItem): void {
    this.refresh.emit();
  }
}
