export class AssetGroupRef {
  public id: string;
  public assetGroupName: string;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.assetGroupName = obj && obj.assetGroupName;
  }
}
