export class FailedItem {
  public scheduleIdentifier: string;
  public errorMsg: string;

  constructor(obj?: FailedItem) {
    this.scheduleIdentifier = obj && obj.scheduleIdentifier;
    this.errorMsg = obj && obj.errorMsg;
  }

}
