export class WorkOrderRef {
  public id: string;
  public workOrderNumber: string;
  public title: string;
  public estimatedStartDate: string;
  public isDeferred: boolean;
  public deferredBy: string;
  public isSectionInspection: boolean;
  public requesterName: string;
  public requesterContactNumber: string;


  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.workOrderNumber = obj && obj.workOrderNumber;
    this.title = obj && obj.title || null;
    this.estimatedStartDate = obj && obj.estimatedStartDate;
    this.isDeferred = obj && obj.isDeferred;
    this.deferredBy = obj && obj.deferredBy;
    this.isSectionInspection = obj && obj.isSectionInspection;
    this.requesterName = obj && obj.requesterName;
    this.requesterContactNumber = obj && obj.requesterContactNumber;
  }
}
