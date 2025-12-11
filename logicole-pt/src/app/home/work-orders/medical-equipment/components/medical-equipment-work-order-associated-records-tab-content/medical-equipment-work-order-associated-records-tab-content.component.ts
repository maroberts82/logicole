import {Component, ViewChild} from '@angular/core';
import {AssociatedWorkOrdersComponent} from '../../../core-work-orders/components/associated-work-orders/associated-work-orders.component';
import {ElementConstants} from '@lc-constants/*';
import {BaseWorkOrderComponent} from '../../../core-work-orders/components/base-work-order/base-work-order.component';
import {WorkOrder} from '../../../models/work-order.model';

@Component({
  selector: 'lc-medical-equipment-work-order-associated-records-tab-content',
  templateUrl: './medical-equipment-work-order-associated-records-tab-content.component.html'
})
export class MedicalEquipmentWorkOrderAssociatedRecordsTabContentComponent extends BaseWorkOrderComponent<WorkOrder> {
  @ViewChild(AssociatedWorkOrdersComponent)
  public associatedWorkOrdersComponent: AssociatedWorkOrdersComponent;
  public editAssociatedWorkOrdersElement: string = ElementConstants.MEDICAL_EQUIPMENT_WORK_ORDERS_ASSOCIATED_WORK_ORDERS_EDIT;

  public loadData(): void {
    this.associatedWorkOrdersComponent.loadData();
  }
}
