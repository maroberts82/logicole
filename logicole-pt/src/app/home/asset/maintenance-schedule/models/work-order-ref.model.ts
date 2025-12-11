export class WorkOrderRef {
  public id: string;
  public estimatedStartDate: Date;
  public isDeferred: boolean;
  public deferredBy: string;
  public isSectionInspection: boolean;
  public workOrderNumber: string;

  // Extra "PT Only" fields
  public estimatedCost: number;

  constructor(obj?: WorkOrderRef) {
    this.id = obj && obj.id;
    this.estimatedStartDate = obj && obj.estimatedStartDate;
    this.isDeferred = obj && obj.isDeferred;
    this.deferredBy = obj && obj.deferredBy;
    this.isSectionInspection = obj && obj.isSectionInspection;
    this.workOrderNumber = obj && obj.workOrderNumber;
  }
}
