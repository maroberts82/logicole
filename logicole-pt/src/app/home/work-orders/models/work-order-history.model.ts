export class WorkOrderHistory {
  public id: string;
  public workOrderNumber;
  public subject: string;
  public completionDate: Date;
  public closeOutReason: string;
  public currentStateName: string;
  public totalActualCosts: number;
}
