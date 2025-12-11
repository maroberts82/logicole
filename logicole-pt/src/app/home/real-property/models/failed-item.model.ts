export class FailedItem {
  public id: string;
  public errorMsg: string;

  constructor(obj?: FailedItem) {
    this.id = obj && obj.id || null;
    this.errorMsg = obj && obj.errorMsg || null;
  }
}
