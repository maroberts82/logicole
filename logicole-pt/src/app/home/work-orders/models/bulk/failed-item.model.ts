export class FailedItem {
  public workOrderNumber: string;
  public errorMsg: string;

  constructor(obj?: FailedItem) {
    this.workOrderNumber = obj && obj.workOrderNumber;
    this.errorMsg = obj && obj.errorMsg;
  }

}
