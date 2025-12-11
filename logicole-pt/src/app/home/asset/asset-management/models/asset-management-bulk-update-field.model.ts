import {AssetManagementBulkUpdateAction} from './asset-management-bulk-update-action.model';

export class AssetManagementBulkUpdateField {
  public fieldName: string;
  public actions: Array<AssetManagementBulkUpdateAction>;

  constructor(obj?: any) {
    this.fieldName = (obj && obj.hasOwnProperty('fieldName')) ? obj.fieldName : null;
    this.actions = (obj && obj.hasOwnProperty('actions'))
      ? obj.actions.map(action => new AssetManagementBulkUpdateAction(action)) : [];
  }

}
