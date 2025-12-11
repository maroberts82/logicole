export class AssetManagementBulkUpdateFailedItem {
  public id: string;
  public identifier: string;
  public nomenclatureText: string;
  public facilityName: string;
  public errorMsg: string;

  constructor(obj?: any) {
    this.id = obj && obj.id || null;
    this.identifier = obj && obj.identifier || null;
    this.nomenclatureText = obj && obj.nomenclatureText || null;
    this.facilityName = obj && obj.facilityName || null;
    this.errorMsg = obj && obj.errorMsg || null;
  }
}
