import {WorkOrder} from '../../../work-orders/models/work-order.model';

export class ProjectWorkOrder extends WorkOrder {
  public selected: boolean;

  constructor(obj?: ProjectWorkOrder) {
    super();
    this.selected = obj && obj.selected || false;
  }
}
