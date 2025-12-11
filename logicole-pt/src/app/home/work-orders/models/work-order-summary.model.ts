import {CostSummary} from './cost-summary.model';

export class WorkOrderSummary {
  public id: string;
  public workOrderNumber: string;
  public estimatedStartDate: Date;
  public isDeferred: boolean;
  public deferredBy: string;
  public isSectionInspection: boolean;
  public requesterName: string;
  public requesterContactNumber: string;
  public workflowCurrentStepName: string;
  public workflowCurrentPosition: number;
  public estimatedCostSummary: CostSummary;
  public isSectionInspectionAllowed: boolean;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.workOrderNumber = obj && obj.workOrderNumber;
    this.estimatedStartDate = obj && obj.estimatedStartDate;
    this.isDeferred = obj && obj.isDeferred;
    this.deferredBy = obj && obj.deferredBy;
    this.isSectionInspection = obj && obj.isSectionInspection;
    this.requesterName = obj && obj.requesterName;
    this.requesterContactNumber = obj && obj.requesterContactNumber;
    this.workflowCurrentStepName = obj && obj.workflowCurrentStepName;
    this.workflowCurrentPosition = obj && obj.workflowCurrentPosition;
    this.estimatedCostSummary = obj && obj.estimatedCostSummary;
  }
}
