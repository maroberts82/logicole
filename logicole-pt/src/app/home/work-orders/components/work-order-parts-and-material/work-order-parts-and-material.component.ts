import {Component, EventEmitter, Input, Output} from '@angular/core';
import {WorkOrder} from '../../models/work-order.model';

@Component({
  selector: 'lc-work-order-parts-and-material',
  templateUrl: './work-order-parts-and-material.component.html'
})
export class WorkOrderPartsAndMaterialComponent {

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public isEditDisabled: boolean;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();

  constructor() {
  }

  public onEditTriggered($event: boolean): void {
    this.isEditDisabled = $event;
    this.editTriggered.emit(this.isEditDisabled);
  }
}
