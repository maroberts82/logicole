import {LoggerService} from '@lc-logger-service';
import {CurrentUserProfile} from '@lc-app-models';
import {HelpContentType} from './help-content-type.enum';
import {HelpFileType} from './help-file-type.enum';
import {HelpAssetFormat} from './help-asset-format.model';
import {Constants} from './constants.model';
import {Release} from './release.model';
import {HelpSearchCriteria} from './help-search-criteria.model';
import {ReleaseMode} from './release-mode.enum';

export class HelpUtil {

  public static formatList = [HelpContentType.HTML, HelpContentType.SXS, HelpContentType.XW, HelpContentType.VIDEO, HelpContentType.WF,
                              HelpContentType.PE, HelpContentType.JKO, HelpContentType.PDF, HelpContentType.TABLE, HelpContentType.TOC];

  private static fileLabelHash: { [key: string]: string };
  private static formatCategoryHash: { [key: string]: string };
  public static releases: Release[] = [];
  public static currentRelStr: string;
  public static currentRelease: Release;
  public static logger: LoggerService;


  public static warn(msg: string) {
    if (HelpUtil.logger) {
      HelpUtil.logger.warn(msg);
    }
  }

  public static arrContainsNonNull(arr: any[]): boolean {
    for (const item of arr) {
      if (item) {
        return true;
      }
    }
    return false;
  }

  public static arrContainsString(arr: string[], tgt: string): boolean {
    for (const item of arr) {
      if (item === tgt) {
        return true;
      }
    }
    return false;
  }

  public static getReleaseIndex(rel: string): number {
    for (let i = 0; i < HelpUtil.releases.length; i++) {
      if (HelpUtil.releases[i].matches(rel)) {
        return HelpUtil.releases[i].index;
      }
    }
    return HelpUtil.createDummyRelease(rel, rel).index;
  }

  public static getRelease(rel: string): Release {
    const relIdx = HelpUtil.getReleaseIndex(rel);
    if (relIdx >= 0) {
      return HelpUtil.releases[relIdx];
    }
    return HelpUtil.createDummyRelease(rel, rel);
  }

  public static getDirNameForRelease(rel: string): string {
    const relIdx = HelpUtil.getReleaseIndex(rel);
    if (relIdx >= 0) {
      return HelpUtil.releases[relIdx].dirName;
    }
    return '';
  }

  public static getReleaseListForSearchCriteria(searchCriteria: HelpSearchCriteria): Release[] {
    const arr: Release[] = [];
    if (searchCriteria.release) {
      if (searchCriteria.release.toUpperCase() === 'FUTURE') {
        for (const rel of HelpUtil.releases) {
          if (rel.index > HelpUtil.currentRelease.index) {
            arr.push(rel);
          }
        }
      } else {
        const rel: Release = HelpUtil.getRelease(searchCriteria.release);
        if (rel) {
          arr.push(rel);
        }
      }
    }
    if (searchCriteria.releaseList) {
      for (const relStr of searchCriteria.releaseList) {
        const rel: Release = HelpUtil.getRelease(relStr);
        if (rel) {
          arr.push(rel);
        }
      }
    }
    if (searchCriteria.releaseLike) {
      const regex = new RegExp(searchCriteria.releaseLike);
      for (const rel of HelpUtil.releases) {
        if (rel.name.match(regex)) {
          arr.push(rel);
        }
      }
    }
    if (!searchCriteria.release && (!searchCriteria.releaseList || (searchCriteria.releaseList.length === 0 )) && !searchCriteria.releaseLike) {
      arr.push(HelpUtil.currentRelease);
    }
    return arr;
  }

  public static setReleaseData(relList: Release[]) {
    // Ensure releases are in the correct order and the index values are in sequence.
    // Also identify teh current release.
    relList.sort((a, b) => a.index - b.index);
    HelpUtil.releases = [];
    let nextIdx = 0;
    for (const rel of relList) {
      const release: Release = new Release(rel);
      release.index = nextIdx++;
      HelpUtil.releases.push(release);

      // Set current release.
      if (release.isCurrent) {
        if (!HelpUtil.currentRelease) {
          HelpUtil.currentRelease = release;
        } else if (HelpUtil.currentRelease.name !== release.name) {
          release.isCurrent = false;
        }
      }
    }

    // Ensure that there is always a current release designated.
    if (!HelpUtil.currentRelease) {
      if (HelpUtil.releases.length === 0) {
        HelpUtil.currentRelease = HelpUtil.createDummyRelease('1.x', '');
      } else {
        HelpUtil.currentRelease = HelpUtil.releases[0];
      }
      HelpUtil.currentRelease.isCurrent = true;
      HelpUtil.currentRelStr = HelpUtil.currentRelease.name;
    }
  }

  private static createDummyRelease(name: string, dirName: string): Release {
    const dummy = new Release();
    dummy.name = name;
    dummy.repoName = name;
    dummy.dirName = dirName;
    dummy.index = HelpUtil.releases.length;
    this.releases.push(dummy);
    if (!HelpUtil.currentRelease) {
      HelpUtil.currentRelease = dummy;
    }
    return dummy;
  }

  public static getReleaseMode(relModeStr): ReleaseMode {
    for (const key in ReleaseMode) {
      if (ReleaseMode.hasOwnProperty(key)) {
        if (ReleaseMode[key] === relModeStr) {
          return ReleaseMode[key];
        }
      }
    }
    return ReleaseMode.DEFAULT;
  }

  public static bin2String(byteArray): string {
    let result = '';
    for (let i = 0; i < byteArray.length; i++) {
      result += String.fromCharCode(parseInt(byteArray[i], 10));
    }
    return result;
  }

  public static getEmptyTocString(): string {
    return JSON.stringify([{name: 'New  Table of Contents', children: [{name: 'Child 1'}]}]);
  }

  public static getPackagePath(): string {
    return 'help/pkg';
  }

  public static getFileLabel(helpAssetFormat: HelpAssetFormat, fileType: string): string {
    if (!HelpUtil.fileLabelHash) {
      HelpUtil.initFileLabelHash();
    }
    let fileLabel = HelpUtil.fileLabelHash[helpAssetFormat.formatType + '.' + fileType];
    if (!fileLabel) {
      fileLabel = HelpUtil.fileLabelHash[helpAssetFormat.formatType + '.' + fileType];
    }
    if (!fileLabel) {
      fileLabel = 'Unrecognized file Type: ' + helpAssetFormat.formatType + ', ' + fileType;
    }
    return fileLabel;
  }

  public static getCategoryForContentType(formatType: string) {
    if (!HelpUtil.formatCategoryHash) {
      HelpUtil.initFormatCategoryHash();
    }
    let category = HelpUtil.formatCategoryHash[formatType];
    if (!category) {
      category = formatType;
    }
    return category;
  }

  public static getCategorySortOrder(category: string): number {
    for (let i = 0; i < Constants.stdCategoryOptions.length; i++) {
      if (Constants.stdCategoryOptions[i] === category) {
        return i;
      }
    }
    return Constants.stdCategoryOptions.length;
  }

  private static initFormatCategoryHash() {
    HelpUtil.formatCategoryHash = {};
    HelpUtil.formatCategoryHash[HelpContentType.XW] = Constants.CATEGORY_XW;
    HelpUtil.formatCategoryHash[HelpContentType.JKO] = Constants.CATEGORY_EXTERNAL_TNG;
    HelpUtil.formatCategoryHash[HelpContentType.PE] = Constants.CATEGORY_PE;
    HelpUtil.formatCategoryHash[HelpContentType.SXS] = Constants.CATEGORY_SXS;
    HelpUtil.formatCategoryHash[HelpContentType.VIDEO] = Constants.CATEGORY_VIDEO;
    HelpUtil.formatCategoryHash[HelpContentType.WF] = Constants.CATEGORY_WF;
    HelpUtil.formatCategoryHash[HelpContentType.TABLE] = Constants.CATEGORY_OVERVIEW;
    HelpUtil.formatCategoryHash[HelpContentType.HTML] = Constants.CATEGORY_OVERVIEW;
// TODO Add support for selecting a category for HelpAssetFormat
//    HelpUtil.formatCategoryHash[HelpContentType.HTML] = Constants.CATEGORY_REFERENCE;
//    HelpUtil.formatCategoryHash[HelpContentType.HTML] = Constants.CATEGORY_TNG_GUIDE;
//    HelpUtil.formatCategoryHash[HelpContentType.HTML] = Constants.CATEGORY_INFOGRAPHIC;
  }

  private static initFileLabelHash() {
    HelpUtil.fileLabelHash = {};
    HelpUtil.fileLabelHash[HelpContentType.TOC + '.' + HelpFileType.JSON] = 'TOC JSON';
    HelpUtil.fileLabelHash[HelpContentType.XW + '.' + HelpFileType.JSON] = 'Crosswalk JSON';
    HelpUtil.fileLabelHash[HelpContentType.TABLE + '.' + HelpFileType.JSON] = 'Help Content Table JSON';
    HelpUtil.fileLabelHash[HelpContentType.SXS + '.' + HelpFileType.JSON] = 'SXS JSON';
    HelpUtil.fileLabelHash[HelpContentType.PDF + '.' + HelpFileType.PDF] = 'PDF';
    HelpUtil.fileLabelHash[HelpContentType.WF + '.' + HelpFileType.XML] = 'BPMN XML';
    HelpUtil.fileLabelHash[HelpContentType.WF + '.' + HelpFileType.JSON] = 'BPMN JSON';
//    HelpUtil.fileLabelHash[HelpContentType.WF + '.' + HelpFileType.PDF] = 'BPMN PDF';
    HelpUtil.fileLabelHash[HelpContentType.HTML + '.' + HelpFileType.HTML] = 'HTML';
    HelpUtil.fileLabelHash[HelpContentType.VIDEO + '.' + HelpFileType.JSON] = 'Video JSON';
    HelpUtil.fileLabelHash[HelpContentType.PE + '.' + HelpFileType.JSON] = 'PE JSON';
    HelpUtil.fileLabelHash[HelpContentType.JKO + '.' + HelpFileType.JSON] = 'JKO JSON';

    HelpUtil.fileLabelHash[HelpContentType.SXS + '.' + HelpFileType.PDF] = 'SXS PDF';
    HelpUtil.fileLabelHash[HelpContentType.WF + '.' + HelpFileType.PDF] = 'BPMN PDF';
    HelpUtil.fileLabelHash[HelpContentType.HTML + '.' + HelpFileType.PDF] = 'HTML pdf';
  }

  public static parseJSONStr(jsonStr: string, logger?: LoggerService) {
    try {
      return JSON.parse(jsonStr);
    } catch (err) {
      const myRegexp = /Unexpected token .+ in JSON at position (\d+)/;
      let newMsg = err.message;
      const match = myRegexp.exec(err.message);
      if (match) {
        const posn = Number(match[1]);
        const startIdx = ((posn - 10) < 0) ? 0 : (posn - 10);
        const endIdx = ((posn + 10) >= jsonStr.length) ? (jsonStr.length - 1) : (posn + 10);
        const s = jsonStr.substring(startIdx, endIdx);
        newMsg = err.message + ' Near text [' + startIdx + ' - ' + endIdx + ']: \'' + s + '\'';
        if (logger) {
          logger.warn(newMsg);
        }
      }
      throw newMsg;
    }
  }

  public static getAncestryOrgIds(currentProfile: CurrentUserProfile): Array<string> {
    const ancestryStr = currentProfile.profile.currentNodeRef.ancestry;
    const orgIds = [];

    if (ancestryStr) {
      const temp = ancestryStr.split(',');
      for (let i = 0; i < temp.length; i++) {
        if (temp[i] !== '') {
          orgIds.push(temp[i]);
        }
      }
    }
    return orgIds;
  }

  public static isUserInOrgs(orgIds: Array<string>, ancestryOrgIds: Array<string>): boolean {
    return HelpUtil.arraysIntersect(orgIds, ancestryOrgIds);
  }

  public static userHasRole(roleIds: Array<string>, userRoleIds: Array<string>): boolean {
    return HelpUtil.arraysIntersect(roleIds, userRoleIds);
  }

  public static formatElapsedTime(elapsedMillisec: number): string {
    let elapsedTime = elapsedMillisec + " ms";
    let elapsedMin: number;
    let sec: string;
    if (elapsedMillisec >= 1000) {
      if (elapsedMillisec < 60000) {
        elapsedTime = (elapsedMillisec/1000).toFixed(0) + " sec";
      }
      else {
        elapsedMin = Math.floor(elapsedMillisec/(60000));
        sec = (elapsedMillisec / 1000 - elapsedMin * 60).toFixed(0);
        elapsedTime = elapsedMin.toFixed(0) + ' min ' + sec + ' sec';
      }
    }
    return elapsedTime
  };


  private static arraysIntersect(array1: Array<string>, array2: Array<string>): boolean {
    for (let i = 0; i < array1.length; i++) {
      for (let j = 0; j < array2.length; j++) {
        if (array1[i] === array2[j]) {
          return true;
        }
      }
    }
    return false;
  }

}
