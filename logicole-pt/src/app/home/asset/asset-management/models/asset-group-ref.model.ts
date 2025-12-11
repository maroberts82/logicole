export class AssetGroupRef {
  public id: string = '';
  public assetGroupName: string = '';
  public riskFactor: string = '';

  constructor(obj?: AssetGroupRef) {
    this.id = obj && obj.id || '';
    this.assetGroupName = obj && obj.assetGroupName || '';
    this.riskFactor = obj && obj.riskFactor || '';
  }
}
