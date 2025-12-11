import {HelpAssetFormat} from './help-asset-format.model';
import {Release} from './release.model';
import {HelpContentStatus} from './help-content-status.enum';
import {HelpUtil} from './help-util';
import {DisplayMode} from './display-mode.enum';
import {ReleaseMode} from './release-mode.enum';

export class AssetFormatManager {

  public assetId: string;
  public format: string;
  public helpAssetFormatsPub: HelpAssetFormat[] = [];
  public helpAssetFormatsReview: HelpAssetFormat[] = [];

  public currentRelease: Release;
  public currentName: string;
  public sampleAssetFormat: HelpAssetFormat;
  public pubVerCount: number;
  public reviewVerCount: number;
  public firstRel: string;

  constructor(assetId: string, format: string) {
    this.assetId = assetId;
    this.format = format;
  }

  public setCurrentRelease(currentName: string, release: Release) {
    this.currentRelease = release;
    this.currentName = currentName;
    this.pubVerCount = this.getVerCount(this.helpAssetFormatsPub);
    this.reviewVerCount = this.getVerCount(this.helpAssetFormatsReview);
    this.updateSample();
  }

  private getVerCount(arr: HelpAssetFormat[]): number {
    let count = 0;
    for (const helpAsstFormat of arr) {
      if (helpAsstFormat) {
        count++;
      }
    }
    return count;
  }

  private setFirstVerRel() {
    const helpAssetFormat: HelpAssetFormat = this.getFirstVersion(DisplayMode.BEST_DEV_OR_PUB);
    this.firstRel = (helpAssetFormat) ? helpAssetFormat.release : '';
  }

  // TODO Figure out how to invoke this as objects are updated.
  private updateSample() {
    const tickets: string[] = [];
    let lastMod: number = 0;
    let lastModBy: string = '';
    let vals: any[] = this.updateLastModAndTicket(this.helpAssetFormatsPub, lastMod, lastModBy, tickets);
    vals = this.updateLastModAndTicket(this.helpAssetFormatsReview, vals[0], vals[1], tickets);

    const placeHolder = new HelpAssetFormat();
    placeHolder.assetId = this.assetId;
    placeHolder.formatType = this.format;
    placeHolder.ticket = tickets.join(', ');
    placeHolder.lastModifiedBy = vals[1];
    this.sampleAssetFormat = placeHolder;
  }

  private updateLastModAndTicket(arr: HelpAssetFormat[], lastMod: number, lastModBy: string, tickets: string[]): any[] {
    for (const item of arr) {
      if (item && item.ticket) {
        tickets.push(item.ticket);
      }
      if (item && item._metadata && item._metadata.modifiedDate) {
        const time = new Date(item._metadata.modifiedDate).getTime();
        if (time > lastMod) {
          lastMod = time;
          lastModBy = item.lastModifiedBy;
        }
      }
    }
    return [lastMod, lastModBy];
  }

  public add(helpAssetFormat: HelpAssetFormat, relIdx: number) {
    if (relIdx >= 0) {
      if (helpAssetFormat.status === HelpContentStatus.PUBLISHED) {
        this.helpAssetFormatsPub[relIdx] = helpAssetFormat;
      } else if (helpAssetFormat.status === HelpContentStatus.DEVELOPMENT) {
        this.helpAssetFormatsReview[relIdx] = helpAssetFormat;
      } else {
        HelpUtil.warn('WARNING:  Unrecognized HelpAssetFormat status on add: \'' + helpAssetFormat.status + '\'');
      }
    } else {
      HelpUtil.warn('WARNING:  Unable to determine release index on add for \'' + helpAssetFormat.release + '\'');
    }
    this.setFirstVerRel();
  }

  public remove(helpAssetFormat: HelpAssetFormat, relIdx: number) {
    if (relIdx >= 0) {
      if (helpAssetFormat.status === HelpContentStatus.PUBLISHED) {
        this.helpAssetFormatsPub[relIdx] = null;
      } else if (helpAssetFormat.status === HelpContentStatus.DEVELOPMENT) {
        this.helpAssetFormatsReview[relIdx] = null;
      } else {
        HelpUtil.warn('WARNING:  Unrecognized HelpAssetFormat status on remove: \'' + helpAssetFormat.status + '\'');
      }
    } else {
      HelpUtil.warn('WARNING:  Unable to determine release index on remove for \'' + helpAssetFormat.release + '\'');
    }
    this.setFirstVerRel();
  }

  public getHelpAssetFormatInEffect(release: Release, displayMode: DisplayMode, ignoreOnOffMarkers?: boolean): HelpAssetFormat {
    const pubVer = this.getInEffectVer(this.helpAssetFormatsPub, release, ignoreOnOffMarkers);
    if (displayMode === DisplayMode.BEST_PUB) {
      return pubVer;
    }
    const devVer = this.getInEffectVer(this.helpAssetFormatsReview, release, ignoreOnOffMarkers);
    if (devVer && pubVer) {
      return (HelpUtil.getReleaseIndex(pubVer.release) > HelpUtil.getReleaseIndex(devVer.release)) ? pubVer : devVer;
    }
    return (devVer) ? devVer : pubVer;
  }

  public getPublishedForRelease(release: Release): HelpAssetFormat {
    return this.helpAssetFormatsPub[release.index];
  }

  public getHelpAssetFormatUnderReview(release: Release): HelpAssetFormat {
    return this.helpAssetFormatsReview[release.index];
  }

  public noPubVerExits(): boolean {
    return !HelpUtil.arrContainsNonNull(this.helpAssetFormatsPub);
  }
  public noReviewVerExits(): boolean {
    return !HelpUtil.arrContainsNonNull(this.helpAssetFormatsReview);
  }

  public helpAssetFormatVerExists(helpAssetFormat: HelpAssetFormat): boolean {
    const arr: HelpAssetFormat[] = (helpAssetFormat.status === HelpContentStatus.PUBLISHED) ? this.helpAssetFormatsPub : this.helpAssetFormatsReview;
    for (const item of arr) {
      if (item && (item.id === helpAssetFormat.id)) {
        return true
      }
    }
    return false;
  }

  // TODO Revisit.  Probably not the best guess as the first candidate for editing.
  public getVersionToEdit(): HelpAssetFormat {
    let helpAssetFormat: HelpAssetFormat = this.getHelpAssetFormatInEffect(HelpUtil.currentRelease, DisplayMode.BEST_DEV_OR_PUB);
    if (!helpAssetFormat) {
      helpAssetFormat = this.getFirstVersion(DisplayMode.BEST_DEV_OR_PUB);
    }
    return helpAssetFormat;
  }

  public hasContentForRelease(name: string, release: Release, releaseMode: ReleaseMode, displayMode: DisplayMode): boolean {
    const helpAssetFormat = this.getHelpAssetFormat(release, releaseMode, displayMode);
    return (helpAssetFormat) ? helpAssetFormat.show : false;
  }

  public getHelpAssetFormatForMarker(marker: HelpAssetFormat): HelpAssetFormat {
    let idx = HelpUtil.getRelease(marker.release).index - 1;
    while (idx >= 0) {
      const helpAssetFormat = this.helpAssetFormatsPub[idx];
      if (helpAssetFormat && !helpAssetFormat.isOnOffMarker) {
        return helpAssetFormat;
      }
      idx--;
    }
    return marker;
  }

  public getRedundantFormatMarkers(): HelpAssetFormat[] {
    const list: HelpAssetFormat[] = [];
    let isOn: boolean;
    let firstNonMarker: HelpAssetFormat;
    for (const helpAssetFormat of this.helpAssetFormatsPub) {
      if (helpAssetFormat && !helpAssetFormat.isOnOffMarker) {
        isOn = helpAssetFormat.show;
        if (!firstNonMarker) {
          firstNonMarker = helpAssetFormat;
        }
      } else if (helpAssetFormat && helpAssetFormat.isOnOffMarker) {
        if (!firstNonMarker) {
          list.push(helpAssetFormat);
        } else if (helpAssetFormat.show === isOn) {
          list.push(helpAssetFormat);
        } else {
          isOn = helpAssetFormat.show;
        }
      }
    }
    return list;
  }

  public getFirstVersion(displayMode: DisplayMode): HelpAssetFormat {
    const pubVer = this.getFirstVer(this.helpAssetFormatsPub);
    if (displayMode === DisplayMode.BEST_PUB) {
      return pubVer;
    }
    const devVer = this.getFirstVer(this.helpAssetFormatsReview);
    if (pubVer && devVer) {
      return (HelpUtil.getReleaseIndex(pubVer.release) < HelpUtil.getReleaseIndex(devVer.release)) ? pubVer : devVer;
    }
    return (devVer) ? devVer : pubVer;
  }

  private getFirstVer(arr: HelpAssetFormat[]): HelpAssetFormat {
    for (let i = 0; i < arr.length; i++) {
      if (arr[i]) {
        return arr[i];
      }
    }
    return null;
  }

  public getHelpAssetFormat(release: Release, releaseMode: ReleaseMode, displayMode: DisplayMode): HelpAssetFormat {
    let helpAssetFormat: HelpAssetFormat;
    if (releaseMode === ReleaseMode.NEW_FOR_REL) {
      helpAssetFormat = this.getNewForRelease(release, displayMode);
    } else if (releaseMode === ReleaseMode.UPDATED_FOR_REL) {
      helpAssetFormat = this.getUpdatedForRelease(release, displayMode);
    } else if (releaseMode === ReleaseMode.NEW_OR_UPDATED_FOR_REL) {
      helpAssetFormat = this.getNewOrUpdatedForRelease(release, displayMode);
    } else {
      helpAssetFormat = this.getHelpAssetFormatInEffect(release, displayMode);
    }
    return helpAssetFormat;
  }

  private getNewForRelease(release: Release, displayMode: DisplayMode): HelpAssetFormat {
    const pubVer = this.helpAssetFormatsPub[release.index];
    const priorPubExists = this.priorVerExists(this.helpAssetFormatsPub, release);

    if (displayMode === DisplayMode.BEST_PUB) {
      return (!priorPubExists) ? pubVer : null;
    }
    const devVer = this.helpAssetFormatsReview[release.index];
    const priorDevExists = this.priorVerExists(this.helpAssetFormatsReview, release);
    if (priorPubExists || priorDevExists) {
      return null;
    }
    return (devVer) ? devVer : pubVer;
  }

  private getUpdatedForRelease(release: Release, displayMode: DisplayMode): HelpAssetFormat {
    const pubVer = this.helpAssetFormatsPub[release.index];
    const priorPubExists = this.priorVerExists(this.helpAssetFormatsPub, release);
    if (displayMode === DisplayMode.BEST_PUB) {
      return (priorPubExists) ? pubVer : null;
    }
    const devVer = this.helpAssetFormatsReview[release.index];
    const priorDevExists = this.priorVerExists(this.helpAssetFormatsReview, release);
    if (!priorPubExists && !priorDevExists) {
      return null;
    }
    return (devVer) ? devVer : pubVer;
  }

  private getNewOrUpdatedForRelease(release: Release, displayMode: DisplayMode): HelpAssetFormat {
    const pubVer = this.helpAssetFormatsPub[release.index];
    if (displayMode === DisplayMode.BEST_PUB) {
      return pubVer;
    }
    const devVer = this.helpAssetFormatsReview[release.index];
    return (devVer) ? devVer : pubVer;
  }

  public getInEffectVer(arr: HelpAssetFormat[], forRelease: Release, ignoreOnOffMarkers: boolean): HelpAssetFormat {
    let idx = forRelease.index;
    while (idx >= 0) {
      if (arr[idx] && (!ignoreOnOffMarkers || !arr[idx].isOnOffMarker)) {
        return arr[idx];
      }
      idx--;
    }
    return null;
  }

  // TODO Does this also need a parameter for ignoreOnOffMarkers?
  private priorVerExists(arr: HelpAssetFormat[], priorToRelease: Release): boolean {
    let idx = priorToRelease.index - 1;
    while (idx >= 0) {
      if (arr[idx]) {
        return true;
      }
      idx--;
    }
    return false;
  }

}
