import {HelpAssetFormat} from './help-asset-format.model';
import {AssetManager} from './asset-manager';
import {HelpAsset} from './help-asset.model';
import {HelpContentStatus} from './help-content-status.enum';
import {Release} from './release.model';
import {HelpUtil} from './help-util';
import {ReleaseMode} from './release-mode.enum';
import {DisplayMode} from './display-mode.enum';
import {AssetFormatManager} from './asset-format-manager';

export class HelpLink {
  public formatType: string;
  public category: string;
  public name: string;
  public assetMgr: AssetManager;
  public helpAsset: HelpAsset;
  public helpAssetFormat: HelpAssetFormat;
  public isPublished: boolean;

  constructor(obj?: any) {
    this.formatType = obj && obj.formatType || null;
    this.category = obj && obj.category || null;
    this.name = obj && obj.name || 'None';
    this.assetMgr = obj && obj.assetMgr || null;
    this.helpAsset = obj && obj.helpAsset || null;
    this.helpAssetFormat = obj && obj.helpAssetFormat || null;
    this.isPublished = (obj && obj.helpAssetFormat && (obj.helpAssetFormat.status === HelpContentStatus.PUBLISHED));
  }


  public static createTargetedHelpLink(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat): HelpLink {
    const helpLink: HelpLink = new HelpLink();
    const release: Release = HelpUtil.getRelease(helpAssetFormat.release);
    let helpAsset = assetMgr.getHelpAssetInEffect(release);
    if (!helpAsset) {
      helpAsset = assetMgr.getFirstVersion();
      if (!helpAsset) {
//        this.logger.warn('Unable to identify a HelpAsset for asset Id ' + this.assetId + ', release ' + ((release) ? release.name : release));
        helpAsset = new HelpAsset({assetId: assetMgr.assetId, name: this.name});
      }
    }
    helpLink.helpAsset = helpAsset;
    helpLink.name = helpAsset.name;
    helpLink.formatType = helpAssetFormat.formatType;
    helpLink.category = HelpUtil.getCategoryForContentType(helpAssetFormat.formatType);
    helpLink.assetMgr = assetMgr;
    helpLink.helpAssetFormat = helpAssetFormat;
    helpLink.isPublished = (helpAssetFormat.status === HelpContentStatus.PUBLISHED);
    return helpLink;
  }

  public static getDefaultHelpLink(assetMgr: AssetManager, release: Release, releaseMode: ReleaseMode, displayMode: DisplayMode): HelpLink {
    for (const format of HelpUtil.formatList) {
      if (format) {
        let link: HelpLink = HelpLink.getHelpLink(assetMgr, format, release, releaseMode, displayMode);
        if (link) {
          return link;
        }
      }
    }
    return null;
  }

  public static getHelpLink(assetMgr: AssetManager, formatType: string, release: Release, releaseMode: ReleaseMode, displayMode: DisplayMode): HelpLink {
    if (!formatType) {
      return HelpLink.getDefaultHelpLink(assetMgr, release, releaseMode, displayMode);
    }
    let helpAsset = assetMgr.getHelpAssetVersion(release, releaseMode, displayMode);
    if (helpAsset && formatType && assetMgr.formatMgrHash.hasOwnProperty(formatType)) {
      const assetFormatMgr = assetMgr.formatMgrHash[formatType];
      return HelpLink._getHelpLink(assetMgr, assetFormatMgr, helpAsset, release, releaseMode, displayMode);
    }
    return null;
  }

  public static getHelpLinks(assetMgr: AssetManager, release: Release, releaseMode: ReleaseMode, displayMode: DisplayMode): HelpLink[] {
    const list: HelpLink[] = [];
    const helpAsset = assetMgr.getHelpAssetVersion(release, releaseMode, displayMode);
    if (helpAsset) {
      for (const key in assetMgr.formatMgrHash) {
        if (assetMgr.formatMgrHash.hasOwnProperty(key)) {
          const assetFormatMgr = assetMgr.formatMgrHash[key];
          const link = HelpLink._getHelpLink(assetMgr, assetFormatMgr, helpAsset, release, releaseMode, displayMode);
          if (link) {
            list.push(link);
          }
        }
      }
    }
    return list;
  }

  public static getHelpLinksForEditing(assetMgr: AssetManager): HelpLink[] {
    const list: HelpLink[] = [];
    let helpAsset = assetMgr.getHelpAssetInEffect(HelpUtil.currentRelease);
    if (!helpAsset) {
      helpAsset = assetMgr.getFirstVersion();
      if (!helpAsset) {
//        this.logger.warn('Unable to identify a HelpAsset for asset Id ' + this.assetId + ', release ' + HelpUtil.currentRelease.name);
        helpAsset = new HelpAsset({assetId: assetMgr.assetId, name: this.name});
      }
    }
    for (const key in assetMgr.formatMgrHash) {
      if (assetMgr.formatMgrHash.hasOwnProperty(key)) {
        const assetFormatMgr = assetMgr.formatMgrHash[key];
        const link = HelpLink.getHelpLinkForEditing(assetMgr, assetFormatMgr, helpAsset, HelpUtil.currentRelease);
        if (link) {
          list.push(link);
        }
      }
    }
    return list;
  }

  private static _getHelpLink(assetMgr: AssetManager, assetFormatMgr: AssetFormatManager, helpAsset: HelpAsset, release: Release, releaseMode: ReleaseMode, displayMode: DisplayMode): HelpLink {
    const helpAssetFormat = assetFormatMgr.getHelpAssetFormat(release, releaseMode, displayMode);

    if (helpAssetFormat && helpAssetFormat.show) {
      const helpLink = new HelpLink();
      helpLink.helpAsset = helpAsset;
      helpLink.formatType = assetFormatMgr.format;
      helpLink.category = HelpUtil.getCategoryForContentType(assetFormatMgr.format);
      helpLink.name = helpAsset.name;
      helpLink.assetMgr = assetMgr;
      helpLink.helpAssetFormat = helpAssetFormat;
      helpLink.isPublished = (helpAssetFormat.status === HelpContentStatus.PUBLISHED);
      return helpLink;
    }
    return null;
  }

  private static getHelpLinkForEditing(assetMgr: AssetManager, assetFormatMgr: AssetFormatManager, helpAsset: HelpAsset, release: Release): HelpLink {
    let helpAssetFormat: HelpAssetFormat = assetFormatMgr.getInEffectVer(assetFormatMgr.helpAssetFormatsPub, release, true);
    if (!helpAssetFormat) {
      helpAssetFormat = assetFormatMgr.getInEffectVer(assetFormatMgr.helpAssetFormatsReview, release, true);
    }
    if (!helpAssetFormat) {
      helpAssetFormat = assetFormatMgr.getFirstVersion(DisplayMode.BEST_DEV_OR_PUB);
    }

    if (helpAssetFormat) {
      const helpLink = new HelpLink();
      helpLink.helpAsset = helpAsset;
      helpLink.formatType = assetFormatMgr.format;
      helpLink.category = HelpUtil.getCategoryForContentType(assetFormatMgr.format);
      helpLink.name = helpAsset.name;
      helpLink.assetMgr = assetMgr;
      helpLink.helpAssetFormat = helpAssetFormat;
      helpLink.isPublished = (helpAssetFormat.status === HelpContentStatus.PUBLISHED);
      return helpLink;
    }
    return null;
  }

}


