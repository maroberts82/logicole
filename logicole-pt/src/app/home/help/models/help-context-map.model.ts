import {Metadata} from '../../../models/metadata.model';
import {HelpUtil} from './help-util';
import {HelpContentStatus} from './help-content-status.enum';
import {AssetManager} from './asset-manager';
import {HelpLink} from './help-link.model';
import {DisplayMode} from './display-mode.enum';
import {ReleaseMode} from './release-mode.enum';
import {Release} from './release.model';
import {HelpContentType} from './help-content-type.enum';
import {LoggerService} from '@lc-logger-service';

export class HelpContextMap {
  public static helpContentStatus = HelpContentStatus;

  public id: string;
  public name: string;
  public appliesToState: string;
  public release: string;
  public appArea: string;
  public assetIds: Array<string>;
  public assetMgrs: Array<AssetManager>;
  public description: string;
  public status: string;
  public ticket: string;
  public lastModifiedBy: string;
  public _metadata: Metadata;

  public categories: string[] = [];
  public helpLinks: HelpLink[] = []

  constructor(obj?: any) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
    this.appliesToState = obj && obj.appliesToState || null;
    this.release = obj && obj.release || null;
    this.appArea = obj && obj.appArea || null;
    this.description = obj && obj.description || null;
    this.status = obj && obj.status || null;
    this.ticket = obj && obj.ticket || null;
    this.lastModifiedBy = obj && obj.lastModifiedBy || null;
    this.assetMgrs = obj && obj.assetMgrs || [];
    this.assetIds = obj && obj.assetIds || [];
    this._metadata = new Metadata((obj) ? obj._metadata : null);
  }

  public getTabName() {
    return (this.name) ? this.name : 'Context';
  }

  public addContent(assetMgr: AssetManager) {
    let found = false;
    for (let i = 0; i < this.assetIds.length; i++) {
      if (this.assetIds[i] === assetMgr.assetId) {
        found = true;
      }
    }
    if (!found) {
      this.assetIds.push(assetMgr.assetId);
      this.assetMgrs.push(assetMgr);
    }
  }

  public getAssetManager(assetId: string): AssetManager {
    for (let i = 0; i < this.assetMgrs.length; i++) {
      if (this.assetMgrs[i].assetId === assetId) {
        return this.assetMgrs[i];
      }
    }
    return null;
  }

  public removeContent(assetMgr: AssetManager) {
    for (let i = 0; i < this.assetIds.length; i++) {
      if (this.assetIds[i] === assetMgr.assetId) {
        this.assetIds.splice(i, 1);
        break;
      }
    }

    for (let i = 0; i < this.assetMgrs.length; i++) {
      if (this.assetMgrs[i].assetId === assetMgr.assetId) {
        this.assetMgrs.splice(i, 1);
        break;
      }
    }
  }

  public containsAssetId(assetId: string): boolean {
    for (let i = 0; i < this.assetIds.length; i++) {
      if (this.assetIds[i] === assetId) {
        return true;
      }
    }
    return false;
  }

  public canBePublished(): boolean {
    if (this.status !== HelpContextMap.helpContentStatus.DEVELOPMENT) {
      return false;
    }
    // A map must have a valid Jira ticket before it can be published.
    if (!this.ticket || (this.ticket.length < 6)) {
      return false;
    }

    // A map must have at least one published piece
    // of content before it can be published.
    for (let i = 0; i < this.assetIds.length; i++) {
      // TODO Revisit how to implement this.
//      if (this.assetMgrs[i].status === HelpContextMap.helpContentStatus.PUBLISHED) {
        return true;
//      }
    }
    return false;
  }

  public getFirstLink(): HelpLink {
    for (const category of this.categories) {
      for (const helpLink of this.helpLinks) {
        if (helpLink.category === category) {
          return helpLink;
        }
      }
    }
    return null;
  }

  public getConfiguredMap(forOrgIds: string[], forRoleIds: string[], release: Release, releaseMode: ReleaseMode, displayMode: DisplayMode): HelpContextMap {
    const map: HelpContextMap = new HelpContextMap(this);
    map.configure(forOrgIds, forRoleIds, release, releaseMode, displayMode);
    return map;
  }

  public configureForEditing() {
    this.helpLinks = this.createHelpLinksForEditing();
    this.categories = this.createCategories();
    this.sort();
  }

  private configure(forOrgIds: string[], forRoleIds: string[], release: Release, releaseMode: ReleaseMode, displayMode: DisplayMode) {
    this.helpLinks = this.createHelpLinks(forOrgIds, forRoleIds, release, releaseMode, displayMode);
    this.categories = this.createCategories();
    this.sort();
  }

  private createHelpLinks(userAncestry: Array<string>, userRoles: Array<string>, release: Release, releaseMode: ReleaseMode, displayMode: DisplayMode): HelpLink[] {
    const list: HelpLink[] = [];
    for (const assetMgr of this.assetMgrs) {
      if (assetMgr) {
        const helpLinks = HelpLink.getHelpLinks(assetMgr, release, releaseMode, displayMode);
        for (const helpLink of helpLinks) {
          const helpAsset = helpLink.helpAsset;
          const notPDF = (helpLink.formatType !== HelpContentType.PDF);
          const orgOK  = (!helpAsset.appliesToOrgIds  || (helpAsset.appliesToOrgIds.length === 0))  ? true : HelpUtil.isUserInOrgs(helpAsset.appliesToOrgIds, userAncestry);
          const roleOK = (!helpAsset.appliesToRoleIds || (helpAsset.appliesToRoleIds.length === 0)) ? true :  HelpUtil.userHasRole(helpAsset.appliesToRoleIds, userRoles);
          if (notPDF && orgOK && roleOK) {
            list.push(helpLink);
          }
        }
      }
    }
    return list;
  }

  private createHelpLinksForEditing(): HelpLink[] {
    const list: HelpLink[] = [];
    for (const assetMgr of this.assetMgrs) {
      if (assetMgr) {
        const helpLinks = HelpLink.getHelpLinksForEditing(assetMgr);
        for (const helpLink of helpLinks) {
          const helpAsset = helpLink.helpAsset;
          const notPDF = (helpLink.formatType !== HelpContentType.PDF);
          if (notPDF) {
            list.push(helpLink);
          }
        }
      }
    }
    return list;
  }

  private createCategories(): string[] {
    const list: string[] = [];
    const categoryHash = {};
    for (let i = 0; i < this.helpLinks.length; i++) {
      categoryHash[this.helpLinks[i].category] = this.helpLinks[i].category;
    }

    for (const key in categoryHash) {
      if (categoryHash.hasOwnProperty(key)) {
        list.push(key);
      }
    }
    return list;
  }

  private sort() {
    this.categories.sort((a, b) => {
      return HelpUtil.getCategorySortOrder(a) - HelpUtil.getCategorySortOrder(b);
    });

    this.helpLinks.sort((a, b) => {
      if (a.category === b.category) {
        return a.name.localeCompare(b.name);
      } else {
        return a.category.localeCompare(b.category);
      }
    });
  }

  public static compareMaps(map1: HelpContextMap, map2: HelpContextMap, typeStr: string, logger?: LoggerService): HelpContextMap {
    let selected;
    let notSelected;

    if (!map1 && map2) {
      return map2;
    } else if (map1 && !map2) {
      return map1;
    } else if (!map1 && !map2) {
      return undefined;
    }

    selected = map1;
    notSelected = map2;
    if (map2.appliesToState.length > map1.appliesToState.length) {
      selected = map2;
      notSelected = map1;
    }
    if (logger) {
      logger.debug('More than one ' + typeStr + ' map found for state. Choose \'' + selected.appliesToState + '\' over \'' + notSelected.appliesToState + '\'.');
    }
    return selected;
  }

}
