export class WorkflowProcessingRef {
  public id: string;
  public dmlssStatus: string;
  public dmlssStatusMsg: string;
  public dmlssReceivedDate: Date;

  constructor(obj?: WorkflowProcessingRef) {
    this.id = obj && obj.id || null;
    this.dmlssStatus = obj && obj.dmlssStatus || null;
    this.dmlssStatusMsg = obj && obj.dmlssStatusMsg || null;
    this.dmlssReceivedDate = obj && obj.dmlssReceivedDate || null;
  }
}
