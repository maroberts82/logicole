
export class TocNode {
  public name: string;
  public children: TocNode[];
  public id: number;
  public parentId: number;
  public assetId: string;
  public formatType: string;
  public dfltAssetId: string;
  public appliesToOrgIds: string[];
  public appliesToRoleIds: string[];
  public suppressed: boolean;

  constructor(obj?: any) {
    this.name = obj && obj.name || null;
    this.children = obj && obj.children || [];
    this.id = obj && obj.id || 0;
    this.parentId = obj && obj.parentId || 0;
    this.assetId = obj && obj.assetId || 0;
    this.formatType = obj && obj.formatType || 0;
    this.dfltAssetId = obj && obj.dfltAssetId || 0;
    this.appliesToOrgIds = obj && obj.appliesToOrgIds || [];
    this.appliesToRoleIds = obj && obj.appliesToRoleIds || [];
    this.suppressed = obj && obj.suppressed || false;
  }

}
