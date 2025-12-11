export class FailedItem {
  public procedureIdentifier: string;
  public errorMsg: string;

  constructor(obj?: FailedItem) {
    this.procedureIdentifier = obj && obj.procedureIdentifier;
    this.errorMsg = obj && obj.errorMsg;
  }

}
