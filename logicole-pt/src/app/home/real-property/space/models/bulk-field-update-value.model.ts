export class BulkFieldUpdateValue {
  public updateAction: string = '';
  public updateValues: Object = new Object();

  constructor(obj?: BulkFieldUpdateValue) {
    this.updateAction = obj && obj.updateAction || '';
    this.updateValues = obj && obj.updateValues || new Object();
  }
}
