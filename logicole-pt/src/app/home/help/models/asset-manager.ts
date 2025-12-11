import {HelpAsset} from './help-asset.model';
import {HelpAssetFormat} from './help-asset-format.model';
import {Release} from './release.model';
import {AssetFormatManager} from './asset-format-manager';
import {HelpContentStatus} from './help-content-status.enum';
import {HelpUtil} from './help-util';
import {DisplayMode} from './display-mode.enum';
import {HelpContentType} from './help-content-type.enum';
import {ReleaseMode} from './release-mode.enum';
import {HelpSearchCriteria} from './help-search-criteria.model';
import {LoggerService} from '@lc-logger-service';
import {AssetIdCriteria} from './asset-id-criteria';

export class AssetManager {

  public assetId: string;
  private helpAssetPub: HelpAsset[] = [];
  private helpAssetReview: HelpAsset[] = [];
  public formatMgrHash: {[key: string]: AssetFormatManager} = {};
  public name: string;
  public description: string;
  public appArea: string;
  public currentRelease: Release;
  public firstRel: string;
  private logger: LoggerService;

  constructor(assetId: string, logger: LoggerService) {
    this.assetId = assetId;
    this.logger = logger;
  }

  public setCurrentRelease(release: Release) {
    this.currentRelease = release;
    if (release) {
      let sampleHelpAsset = this.getHelpAssetInEffect(release);
      if (!sampleHelpAsset) {
        sampleHelpAsset = this.getFirstVersion();
      }
      this.name = (sampleHelpAsset) ? sampleHelpAsset.name : 'Training Asset ' + this.assetId;
      this.description = (sampleHelpAsset) ? sampleHelpAsset.description : '';
      this.appArea = (sampleHelpAsset) ? sampleHelpAsset.appArea : '';
      for (const key in this.formatMgrHash) {
        if (this.formatMgrHash.hasOwnProperty(key)) {
          this.formatMgrHash[key].setCurrentRelease(this.name, release);
        }
      }
    } else {
      this.name = 'Training Asset ' + this.assetId;
    }
  }

  private setFirstVerRel() {
    const helpAsset: HelpAsset = this.getFirstVersion();
    this.firstRel = (helpAsset) ? helpAsset.release : '';
  }

  public addHelpAsset(helpAsset: HelpAsset, relIdx: number) {
    if (relIdx >= 0) {
      if (helpAsset.status === HelpContentStatus.PUBLISHED) {
        this.helpAssetPub[relIdx] = helpAsset;
      } else if (helpAsset.status === HelpContentStatus.DEVELOPMENT) {
        this.helpAssetReview[relIdx] = helpAsset;
      } else {
        HelpUtil.warn('WARNING:  Unrecognized HelpAsset status: \'' + helpAsset.status + '\'');
      }
    } else {
      HelpUtil.warn('WARNING:  Unable to determine release index for \'' + helpAsset.release + '\'');
    }

    if (this.currentRelease) {
      // Re-invoke setCurrentRelease() in case the addition of the help asset changes  current and edit Assets.
      this.setCurrentRelease(this.currentRelease);
    }
    this.setFirstVerRel();
  }

  public removeHelpAsset(helpAsset: HelpAsset) {
    const relIdx = HelpUtil.getReleaseIndex(helpAsset.release);
    const hash = (helpAsset.status === HelpContentStatus.PUBLISHED) ? this.helpAssetPub : this.helpAssetReview;
    delete(hash[relIdx]);
    this.setFirstVerRel();
  }

  public addHelpAssetFormat(helpAssetFormat: HelpAssetFormat, relIdx: number): AssetFormatManager {
    if (!this.formatMgrHash[helpAssetFormat.formatType]) {
      this.formatMgrHash[helpAssetFormat.formatType] = new AssetFormatManager(this.assetId, helpAssetFormat.formatType);
    }
    this.formatMgrHash[helpAssetFormat.formatType].add(helpAssetFormat, relIdx);
    if (this.currentRelease) {
      // Re-invoke setCurrentRelease() in case the addition of the help asset format changes current values.
      this.setCurrentRelease(this.currentRelease);
    }
    return this.formatMgrHash[helpAssetFormat.formatType];
  }

  public removeHelpAssetFormat(helpAssetFormat: HelpAssetFormat) {
    const formatMgr = this.formatMgrHash[helpAssetFormat.formatType];
    if (formatMgr) {
      const relIdx = HelpUtil.getReleaseIndex(helpAssetFormat.release);
      formatMgr.remove(helpAssetFormat, relIdx);
      if (formatMgr.noPubVerExits() && formatMgr.noReviewVerExits()) {
        delete(this.formatMgrHash[helpAssetFormat.formatType]);
      }
    }
  }

  public getFormatList(): string[] {
    const list = [];
    for (const item of HelpUtil.formatList) {
      if (this.formatMgrHash.hasOwnProperty(item)) {
        list.push(item);
      }
    }
    return list;
  }

  public getFormatMgrList(): AssetFormatManager[] {
    const list: AssetFormatManager[] = [];
    for (const key in this.formatMgrHash) {
      if (this.formatMgrHash.hasOwnProperty(key)) {
        list.push(this.formatMgrHash[key]);
      }
    }
    return list;
  }

  public isTableOrTOCFormatOnly() {
    for (const key in this.formatMgrHash) {
      if (this.formatMgrHash.hasOwnProperty(key)) {
        if ((key !== HelpContentType.TABLE) && (key !== HelpContentType.TOC)) {
          return false;
        }
      }
    }
    return true;
  }

  public isForToc(): boolean {
    return !!this.formatMgrHash[HelpContentType.TOC];
  }

  public getFormatMgrForFormat(formatType: string): AssetFormatManager {
    return this.formatMgrHash[formatType];
  }

  public getHelpAssetInEffect(release: Release): HelpAsset {
    let idx = release.index;
    while (idx >= 0) {
      if ((idx < this.helpAssetPub.length) && this.helpAssetPub[idx]) {
        return this.helpAssetPub[idx];
      }
      idx--;
    }
    return null;
  }

  public getHelpAssetUnderReview(release: Release): HelpAsset {
    return this.helpAssetReview[release.index];
  }

  public getHelpAssetFormatInEffect(format: string, forRelease: Release, displayMode: DisplayMode, ignoreOnOffMarkers?: boolean): HelpAssetFormat {
    return (this.formatMgrHash[format]) ? this.formatMgrHash[format].getHelpAssetFormatInEffect(forRelease, displayMode, ignoreOnOffMarkers) : null;
  }

  public getHelpAssetFormatUnderReview(format: string, release: Release): HelpAssetFormat {
    return (this.formatMgrHash[format]) ? this.formatMgrHash[format].getHelpAssetFormatUnderReview(release) : null;
  }

  public noAssetPubVerExits(): boolean {
    return !HelpUtil.arrContainsNonNull(this.helpAssetPub);
  }

  public noAssetReviewVerExits(): boolean {
    return !HelpUtil.arrContainsNonNull(this.helpAssetReview);
  }

  public helpAssetFormatVerExists(helpAssetFormat: HelpAssetFormat): boolean {
    return (this.formatMgrHash[helpAssetFormat.formatType]) ? this.formatMgrHash[helpAssetFormat.formatType].helpAssetFormatVerExists(helpAssetFormat) : false;
  }

  // TODO Consolidation opportunity
  public formatReviewVerExists(format: string, release: Release): boolean {
    return !!this.getHelpAssetFormatUnderReview(format, release);
  }
  public noFormatReviewVerExits(format: string): boolean {
    return (this.formatMgrHash[format]) ? this.formatMgrHash[format].noReviewVerExits() : true;
  }
  public noFormatPubVerExits(format: string): boolean {
    return (this.formatMgrHash[format]) ? this.formatMgrHash[format].noPubVerExits() : true;
  }
/////////////////////

  public getPublishedFormat(format: string, release: Release): HelpAssetFormat {
    return (this.formatMgrHash[format]) ? this.formatMgrHash[format].getPublishedForRelease(release) : null;
  }

  private hasContentForRelease(release: Release, releaseMode: ReleaseMode, displayMode: DisplayMode): boolean {
    for (const key in this.formatMgrHash) {
      if (this.formatMgrHash.hasOwnProperty(key)) {
        const assetFormatMgr: AssetFormatManager = this.formatMgrHash[key];
        if (assetFormatMgr.hasContentForRelease(this.name, release, releaseMode, displayMode)) {
          return true;
        }
      }
    }
    return false;
  }

  public getHelpAssetFormatForMarker(marker: HelpAssetFormat): HelpAssetFormat {
    let helpAssetFormat = (this.formatMgrHash[marker.formatType]) ? this.formatMgrHash[marker.formatType].getHelpAssetFormatForMarker(marker) : null;
    if (!helpAssetFormat) {
      this.logger.warn('Unable to find HelpAssetFormat for on/off marker, asset Id \'' + this.assetId + '\', format ' + marker.formatType);
      // Do not return null
      helpAssetFormat = marker;
    }
    return helpAssetFormat;
  }

  public getRedundantFormatMarkers(formatType: string): HelpAssetFormat[] {
    return (this.formatMgrHash[formatType]) ? this.formatMgrHash[formatType].getRedundantFormatMarkers() : [];
  }

  public meetsCriteria(searchCriteria: HelpSearchCriteria, inlcIds: AssetIdCriteria, exclIds: AssetIdCriteria, relList: Release[], releaseMode: ReleaseMode, displayMode: DisplayMode): boolean {
    let match: boolean = true
    let failedOn: string;

    if (match && searchCriteria.assetId && (searchCriteria.assetId !== 'Any')) {
      match = (this.assetId === searchCriteria.assetId);
      failedOn = (!match) ? 'assetId' : null;
    }
    if (match && searchCriteria.assetIdList) {
      match = HelpUtil.arrContainsString(searchCriteria.assetIdList, this.assetId);
      failedOn = (!match) ? 'assetIdList' : null;
    }
    if (match && inlcIds) {
      match = inlcIds.meetsCriteria(this.assetId);
      failedOn = (!match) ? 'includeAssetIds' : null;
    }
    if (match && relList && (relList.length > 0)) {
      let meetsRelCriteria = false;
      for (const release of relList) {
        if (this.hasContentForRelease(release, releaseMode, displayMode)) {
          meetsRelCriteria = true;
          break;
        }
      }
      match = meetsRelCriteria;
      failedOn = (!match) ? 'release' : null;
    }
    if (match && (searchCriteria.appArea || searchCriteria.appAreaList || searchCriteria.appAreaLike || searchCriteria.containsTxt)) {
      const helpAssetList: HelpAsset[] = []
      if (relList && (relList.length > 0)) {
        for (const release of relList) {
          const helpAsset = this.getHelpAssetVersion(release, releaseMode, displayMode);
          if (helpAsset) {
            helpAssetList.push(helpAsset);
          }
        }
      } else {
        const helpAsset = this.getHelpAssetInEffect(this.currentRelease);
        if (helpAsset) {
          helpAssetList.push(helpAsset);
        }
      }

      let meetsHelpAssetCriteria = false;
      for (const helpAsset of helpAssetList) {
        failedOn = this.helpAssetMeetsCriteria(helpAsset, searchCriteria)
        if (!failedOn) {
          meetsHelpAssetCriteria = true;
          break;
        }
        match = meetsHelpAssetCriteria;
      }
    }

    if (match && exclIds) {
      if (exclIds.meetsCriteria(this.assetId)) {
        match = false;
        failedOn = 'excludeAssetIds';
      }
    }

//    this.logger.debug('meetsCriteria(), asset ' + this.assetId + ' match = ' + match + ', failedOn = ' + failedOn);
    return match;
  }

  private helpAssetMeetsCriteria(helpAsset: HelpAsset, searchCriteria: HelpSearchCriteria): string {
    let match: boolean = true;
    let failedOn: string = null;

    if (searchCriteria.containsTxt) {
      const regex = new RegExp(searchCriteria.containsTxt, 'i');
      match = (helpAsset) ? !!(helpAsset.name.match(regex)) : false;
      failedOn = (!match) ? 'containsTxt' : null;
    }
    if (match && searchCriteria.appArea) {
      match = (helpAsset) ? (helpAsset.appArea === searchCriteria.appArea) : false;
      failedOn = (!match) ? 'appArea' : null;
    }
    if (match && searchCriteria.appAreaList) {
      match = (helpAsset) ? HelpUtil.arrContainsString(searchCriteria.appAreaList, helpAsset.appArea) : false;
      failedOn = (!match) ? 'appAreaList' : null;
    }
    if (match && searchCriteria.appAreaLike) {
      const regex = new RegExp(searchCriteria.appAreaLike, 'i');
      match = (helpAsset && helpAsset.appArea) ? !!(helpAsset.appArea.match(regex)) : false;
      failedOn = (!match) ? 'appAreaLike' : null;
    }
    return failedOn;
  }

  public getHelpAssetVersion(release: Release, releaseMode: ReleaseMode, displayMode: DisplayMode): HelpAsset {
    release = (release) ? release : HelpUtil.currentRelease;
    const pubVer = this.getHelpAssetVerAtOrBefore(this.helpAssetPub, release);
    if (displayMode === DisplayMode.BEST_PUB) {
      return pubVer;
    }
    const devVer = this.getHelpAssetVerAtOrBefore(this.helpAssetReview, release);
    if (devVer && pubVer) {
      return (HelpUtil.getReleaseIndex(devVer.release) > HelpUtil.getReleaseIndex(pubVer.release)) ? devVer : pubVer;
    }
    return (pubVer) ? pubVer : devVer;
  }

  private getHelpAssetVerAtOrBefore(arr: HelpAsset[], tgtRel: Release): HelpAsset {
    let idx = tgtRel.index;
    while (idx >= 0) {
      if (arr[idx]) {
        return arr[idx];
      }
      idx--;
    }
    return null;
  }

  public getFirstVersion(): HelpAsset {
    const maxLen = (this.helpAssetPub.length > this.helpAssetReview.length) ? this.helpAssetPub.length : this.helpAssetReview.length;
    for (let i = 0; i < maxLen; i++) {
      if (this.helpAssetPub[i]) {
        return this.helpAssetPub[i];
      }
      if (this.helpAssetReview[i]) {
        return this.helpAssetReview[i];
      }
    }
    const placeHolder = new HelpAsset();
    placeHolder.assetId = this.assetId;
    placeHolder.name = 'TBD';
    return placeHolder;
  }


}
