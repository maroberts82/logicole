import {AssetManager} from './asset-manager';
import {HelpAsset} from './help-asset.model';
import {HelpAssetFormat} from './help-asset-format.model';
import {LoggerService} from '@lc-logger-service';
import {AssetFormatManager} from './asset-format-manager';
import {HelpContentType} from './help-content-type.enum';
import {HelpUtil} from './help-util';
import {HelpContentStatus} from './help-content-status.enum';
import {HelpSearchCriteria} from './help-search-criteria.model';
import {ReleaseMode} from './release-mode.enum';
import {DisplayMode} from './display-mode.enum';
import {AssetIdCriteria} from './asset-id-criteria';

export class AssetManagerSet {

  private assetMgrList: AssetManager[] = [];
  private assetMgrHash: {[key: string]: AssetManager} = {};
  private assetFormatMgrList: AssetFormatManager[] = [];
  private helpAssetList: HelpAsset[] = [];
  private helpAssetFormatList: HelpAssetFormat[] = [];
  private logger: LoggerService;

  private tocAssetMgr: AssetManager;
  private tocAssetFormatList: HelpAssetFormat[] = [];

  constructor(logger: LoggerService) {
    this.logger = logger;
  }

  public setHelpAssetList(list: HelpAsset[]) {
    this.helpAssetList = list;
    this.joinLists();
  }

  public setHelpAssetFormatList(list: HelpAssetFormat[]) {
    this.helpAssetFormatList = list;
    this.joinLists();
  }

  public getAssetManagers(): AssetManager[] {
    return this.assetMgrList;
  }

  public getAssetManagersForCriteria(searchCriteria: HelpSearchCriteria): AssetManager[] {
    searchCriteria.clearAnyValues();
    const inclIds = (searchCriteria.includeAssetIds && (searchCriteria.includeAssetIds.length > 0)) ? new AssetIdCriteria(searchCriteria.includeAssetIds) : null;
    const exclIds = (searchCriteria.excludeAssetIds && (searchCriteria.excludeAssetIds.length > 0)) ? new AssetIdCriteria(searchCriteria.excludeAssetIds) : null;
    const relList = HelpUtil.getReleaseListForSearchCriteria(searchCriteria);
    const releaseMode: ReleaseMode = HelpUtil.getReleaseMode(searchCriteria.releaseMode);
    const displayMode: DisplayMode = DisplayMode.BEST_PUB;
    const list: AssetManager[] = [];
    for (const assetMgr of this.assetMgrList) {
      if (assetMgr.meetsCriteria(searchCriteria, inclIds, exclIds, relList, releaseMode, displayMode)) {
        list.push(assetMgr);
      }
    }
    return list;
  }

  public getAssetManagerForId(assetId: string): AssetManager {
    return this.assetMgrHash[assetId];
  }

  public getAssetManagerForIds(assetIds: string[]): AssetManager[] {
    const list: AssetManager[] = [];
    for (const assetId of assetIds) {
      list.push(this.assetMgrHash[assetId]);
    }
    return list;
  }


  public getAssetFormatManagers(): AssetFormatManager[] {
    return this.assetFormatMgrList;
  }


  public getTOCAssetManager(): AssetManager {
    if (!this.tocAssetMgr) {
      // No HelpAsset with a primary type of 'TOC' was found when the HelpAssets and HelpAssetFormats
      // were added to this set.  Create a default HelpAsset and AssetManager for managing all TOC HelpAssetFormats.

      // TODO I'm sure sure if we want the TOC manager hashed.  If we don't we need to check for format === TOC when adding and removing TOC versions.
      this.tocAssetMgr = this.getAssetManager('toc', true);

      const tocHelpAsset = new HelpAsset({name: 'Default  Table of Contents', primaryType: HelpContentType.TOC, assetId: 'toc'});
      this.tocAssetMgr.addHelpAsset(tocHelpAsset, 0);

      if (this.tocAssetFormatList && (this.tocAssetFormatList.length > 0)) {
        for (const tocAssetFormat of this.tocAssetFormatList) {
          this.tocAssetMgr.addHelpAssetFormat(tocAssetFormat, HelpUtil.getReleaseIndex(tocAssetFormat.release));
        }
      } else {
        // No TOC HelpAssetFormat exist.  Create a default one so there will be at least one valid TOC.
        const firstRelease = HelpUtil.releases[0];
        const newTOCAssetFormat = new HelpAssetFormat({formatType: HelpContentType.TOC, assetId: 'toc', release: firstRelease.name, status: HelpContentStatus.PUBLISHED});
        this.tocAssetMgr.addHelpAssetFormat(newTOCAssetFormat, 0);
      }
      this.tocAssetMgr.setCurrentRelease(HelpUtil.currentRelease);
    }
    return this.tocAssetMgr;
  }

  public addNewHelpAsset(helpAsset: HelpAsset, createIfNull?: boolean) {
    const assetMgr = this.getAssetManager(helpAsset.assetId, createIfNull);
    if (assetMgr) {
      const relIdx = HelpUtil.getReleaseIndex(helpAsset.release);
      assetMgr.addHelpAsset(helpAsset, relIdx);
    }
  }

  public removeHelpAsset(helpAsset: HelpAsset) {
    const assetMgr = this.getAssetManager(helpAsset.assetId, false);
    if (assetMgr) {
      assetMgr.removeHelpAsset(helpAsset);
    }
  }

  public addNewHelpAssetFormat(helpAssetFormat: HelpAssetFormat, createIfNull?: boolean) {
    const assetMgr = this.getAssetManager(helpAssetFormat.assetId, createIfNull);
    if (assetMgr) {
      const relIdx = HelpUtil.getReleaseIndex(helpAssetFormat.release);
      let assetFormatMgr = assetMgr.getFormatMgrForFormat(helpAssetFormat.formatType);
      const isNew = !assetFormatMgr;
      assetFormatMgr = assetMgr.addHelpAssetFormat(helpAssetFormat, relIdx);
      if (isNew) {
        this.assetFormatMgrList.push(assetFormatMgr);
      }
    }
  }

  public removeHelpAssetFormat(helpAssetFormat: HelpAssetFormat) {
    const assetMgr = this.getAssetManager(helpAssetFormat.assetId, false);
    if (assetMgr) {
      assetMgr.removeHelpAssetFormat(helpAssetFormat);
    } else {
      this.logger.warn('No AssetManager found while trying to remove HelpAssetFormat \'' + helpAssetFormat.assetId + '\'');
    }
  }

  private getAssetManager(assetId: string, createIfNull: boolean): AssetManager {
    let assetMgr = this.assetMgrHash[assetId];
    if (!assetMgr && createIfNull) {
      // We don't have an AssetManager for this assetId, create one.
      assetMgr = new AssetManager(assetId, this.logger);
      assetMgr.setCurrentRelease(HelpUtil.currentRelease);
      this.assetMgrList.push(assetMgr);
      this.assetMgrHash[assetId] = assetMgr;
    }
    return assetMgr;
  }

  private joinLists() {
    // TOOD Understand why this is being invoked twice
    //console.log('!!!!!!!!!!!!!!!!!!!!!!!!  joinLists() !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!');
    if (this.helpAssetList && this.helpAssetFormatList) {

      // Create a single AssetManager for each unique assetId.
      for (let i = 0; i < this.helpAssetList.length; i++) {
        const helpAsset = this.helpAssetList[i];
        const relIdx    = HelpUtil.getReleaseIndex(helpAsset.release);
        const assetMgr  = this.getAssetManager(helpAsset.assetId, true);

        // Track all HelpAssets in the AssetManager for it's assetId.
        assetMgr.addHelpAsset(helpAsset, relIdx);

        // Special handling for TOC
        if (helpAsset.primaryType === HelpContentType.TOC) {
          if (this.tocAssetMgr) {
            this.logger.warn('Found more than one TOC HelpAsset, asset Ids \'' + this.tocAssetMgr.assetId + '\' and \'' + helpAsset.assetId + '\'.');
          } else {
            this.tocAssetMgr = assetMgr;
          }
        }
      }

      // Add all HelpAssetFormat records to AssetManager for its assetId.
      for (let i = 0; i < this.helpAssetFormatList.length; i++) {
        const helpAssetFormat = this.helpAssetFormatList[i];

        if (helpAssetFormat.formatType === HelpContentType.TOC) {
          this.tocAssetFormatList.push(helpAssetFormat);
        }

        const assetMgr2 = this.getAssetManager(helpAssetFormat.assetId, false);
        if (assetMgr2) {
          const relIdx = HelpUtil.getReleaseIndex(helpAssetFormat.release);
          assetMgr2.addHelpAssetFormat(helpAssetFormat, relIdx);
        } else {
          if (helpAssetFormat.formatType === HelpContentType.TOC) {
            this.logger.debug('Found HelpAssetFormat for TOC with no corresponding HelpAsset: \'' + helpAssetFormat.assetId + '\'');
          } else {
            this.logger.warn('Found HelpAssetFormat with no corresponding HelpAsset: \'' + helpAssetFormat.assetId + '\', \'' + helpAssetFormat.formatType + '\'');
          }
        }
      }

      for (const assetMgr of this.assetMgrList) {
        // Set the current release for each AssetManager now that its data is complete.
        assetMgr.setCurrentRelease(HelpUtil.currentRelease);

        // As we add HelpAssetFormat objects to each AssetManager, it builds up a list of AssetFormatManager objects.
        // Collect all AssetFormatManagers from each AssetManager into a single list.
        this.assetFormatMgrList.push.apply(this.assetFormatMgrList, assetMgr.getFormatMgrList());
      }

      this.assetMgrList.sort((a, b) => a.name.localeCompare(b.name));
      this.assetFormatMgrList.sort((a, b) => a.currentName.localeCompare(b.currentName));
    }
  }


}
