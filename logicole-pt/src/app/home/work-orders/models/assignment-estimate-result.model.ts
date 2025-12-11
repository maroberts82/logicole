import {WorkOrder} from './work-order.model';

export class AssignmentEstimateResult {
  public workOrder: WorkOrder;
  public financeMessages: string[];

  constructor(obj?: any) {
    this.workOrder = obj?.workOrder ? new WorkOrder(obj.workOrder) : null;
    this.financeMessages = obj?.financeMessages || [];
  }
}
