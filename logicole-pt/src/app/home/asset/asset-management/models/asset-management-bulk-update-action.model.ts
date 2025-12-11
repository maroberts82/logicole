export class AssetManagementBulkUpdateAction {
  public actionName: string;
  public value: string;

  constructor(obj?: any) {
    this.actionName = (obj && obj.hasOwnProperty('actionName')) ? obj.actionName : 'UPDATE';
    this.value = (obj && obj.hasOwnProperty('value')) ? obj.value : null;
  }

}
