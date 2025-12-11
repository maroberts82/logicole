import {WorkOrderSummary} from '../../../work-orders/models/work-order-summary.model';

export class WorkOrderSummaryContextWrapperModel {
  public workOrderSummaries: WorkOrderSummary[] = new Array<WorkOrderSummary>();
  public contexts: string[] = new Array<string>();
  public ids: string[] = new Array<string>();

  constructor(obj?: WorkOrderSummaryContextWrapperModel) {
    this.workOrderSummaries = obj && obj.workOrderSummaries || [];
    this.contexts = obj && obj.contexts || [];
    this.ids = obj && obj.ids || [];
  }
}
