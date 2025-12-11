import {HelpAssetFormat} from './help-asset-format.model';
import {HelpAsset} from './help-asset.model';
import {AssetManager} from './asset-manager';
import {Release} from './release.model';

export class AssetChangeEvent {

  public key: string;
  public helpAsset: HelpAsset;
  public helpAssetFormat: HelpAssetFormat;
  public release: Release;
  public assetMgr: AssetManager;

  constructor(key: string, helpAsset: HelpAsset, helpAssetFormat: HelpAssetFormat, release: Release, assetMgr: AssetManager) {
    this.key = key;
    this.helpAsset = helpAsset;
    this.helpAssetFormat = helpAssetFormat;
    this.release = release;
    this.assetMgr = assetMgr;
  }
}
