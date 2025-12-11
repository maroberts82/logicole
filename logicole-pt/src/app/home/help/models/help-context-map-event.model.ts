import {HelpContextMap} from './help-context-map.model';
import {HelpAssetFormat} from './help-asset-format.model';
import {AssetManager} from './asset-manager';

export class HelpContextMapEvent {
  public action: number;
  public helpContextMap: HelpContextMap;
  public assetMgr: AssetManager;
  public helpAssetFormat: HelpAssetFormat;

  constructor(action: number, helpContextMap: HelpContextMap, assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat) {
    this.action = action;
    this.helpContextMap = helpContextMap;
    this.assetMgr = assetMgr;
    this.helpAssetFormat = helpAssetFormat;
  }
}
