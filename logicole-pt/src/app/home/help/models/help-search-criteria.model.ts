import {ReleaseMode} from './release-mode.enum';

export class HelpSearchCriteria {
  public containsTxt: string;
  public module: string;
  public formatType: string;
  public assetId: string;
  public assetIdList: string[];
  public excludeAssetIds: string[];
  public includeAssetIds: string[];
  public status: string;
  public release: string;
  public releaseLike: string;
  public releaseList: string[];
  public releaseMode: string;
  public appArea: string;
  public appAreaLike: string;
  public appAreaList: string[];

  constructor(obj?: any) {
    this.containsTxt = obj && obj.containsTxt || '';
    this.module = obj && obj.module || 'Any';
    this.formatType = obj && obj.formatType || 'Any';
    this.assetId = obj && obj.assetId || 'Any';
    this.assetIdList = obj && obj.assetIdList || null;
    this.excludeAssetIds = obj && obj.excludeAssetIds || [];
    this.includeAssetIds = obj && obj.includeAssetIds || [];
    this.status = obj && obj.status || 'Any';
    this.release = obj && obj.release || 'Any';
    this.releaseLike = obj && obj.releaseLike || '';
    this.releaseList = obj && obj.releaseList || null;
    this.releaseMode = obj && obj.releaseMode || ReleaseMode.DEFAULT;
    this.appArea = obj && obj.appArea || 'Any';
    this.appAreaLike = obj && obj.appAreaLike || '';
    this.appAreaList = obj && obj.appAreaList || null;
  }

  public clearAnyValues() {
    this.clearAny('module');
    this.clearAny('formatType');
    this.clearAny('assetId');
    this.clearAny('status');
    this.clearAny('release');
    this.clearAny('appArea');
  }

  private clearAny(key) {
    if (this[key] === 'Any') {
      this[key] = '';
    }
  }

}
