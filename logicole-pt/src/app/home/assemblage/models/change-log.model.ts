export class ChangeLog{
  public id: string = '';
  public changedBy: string;
  public fieldChanged: string;
  public oldValue: string;
  public newValue: string;
  public dateTime: Date;

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.changedBy = obj && obj.changedBy || '';
    this.fieldChanged = obj && obj.fieldChanged || '';
    this.oldValue = obj && obj.oldValue || '';
    this.newValue = obj && obj.newValue || '';
    this.dateTime = obj && obj.dateTime || null;
  }
}
