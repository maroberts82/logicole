import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {Subject} from 'rxjs';
import {StateService} from '@uirouter/angular';
import {HelpContextMap} from '../models/help-context-map.model';
import {AuthenticationService, LoggerService, LoginService, ProfileService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants, ElementConstants, RouteConstants} from '@lc-constants/*';
import {ApiService} from '../../../services/api.service';
import {PermissionService} from '../../../services/permission.service';
import {HelpToc} from '../models/help-toc.model';
import {CurrentUserProfile, FileRef, LcNodeTree, Organization, Role} from '@lc-app-models';
import {HelpUtil} from '../models/help-util';
import {flatMap, take} from 'rxjs/operators';
import {HelpFileType} from '../models/help-file-type.enum';
import {HelpContentStatus} from '../models/help-content-status.enum';
import {HelpContentType} from '../models/help-content-type.enum';
import {saveAs} from 'file-saver';
import {PackageUploadHistory} from '../models/package-upload-history.model';
import {HelpAssetFormat} from '../models/help-asset-format.model';
import {Release} from '../models/release.model';
import {AssetManager} from '../models/asset-manager';
import {HelpLink} from '../models/help-link.model';
import {DisplayMode} from '../models/display-mode.enum';
import {AssetManagerCacheService} from './asset-manager-cache.service';
import {HelpCenterInitService} from './help-center-init.service';

@Injectable({
  providedIn: 'root'
})
export class HelpCenterService extends ApiService {

  private static nextID = 1;
  private serviceName: string = 'HelpCenterService';
  private filenameHash: { [key: string]: string };

  public id: number = HelpCenterService.nextID++;
  public applicationState: string = '';
  public canEditContent: boolean = false;
  public canReviewContent: boolean = false;
  public currentUserName: string = '';
  public currentUserProfileId: string = '';
  public currentOrgAncestryStr: string = '';
  public ancestryOrgIds: Array<string> = [];
  public userRoleIds: Array<string> = [];

  public canGoForward: boolean = false;
  public canGoBack: boolean = false;

  public helpWindow: any;
  public standAlone: boolean;
  public maximized: boolean;

  public tocMgr: AssetManager;
  public eligibleOrgs: Array<Organization> = [];
  public allRoles: Array<Role> = [];
  public reviewerOrgOptions: Array<Organization> = [];
  public reviewerRoleOptions: Array<Role> = [];
  public reviewerDevPubOptions: Array<any> = [];

  public isReady: boolean = false;

  private openHelpSource: Subject<string> = new Subject<string>();
  private selectedContentSource: Subject<HelpLink> = new Subject<HelpLink>();
  private revisitContentSource: Subject<HelpLink> = new Subject<HelpLink>();
  private setHelpTocSource: Subject<HelpToc> = new Subject<HelpToc>();

  public openHelp$ = this.openHelpSource.asObservable();
  public selectedContent$ = this.selectedContentSource.asObservable();
  public revisitContent$ = this.revisitContentSource.asObservable();
  public setHelpToc$ = this.setHelpTocSource.asObservable();

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              private loginService: LoginService,
              private profileService: ProfileService,
              private permissionService: PermissionService,
              private stateService: StateService,
              protected loaderService: LoaderService,
              private helpCenterInitService: HelpCenterInitService,
              private assetManagerCacheService: AssetManagerCacheService) {

    super(ApiConstants.HELP_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);

    this.initFilenameHash();

    HelpUtil.logger = this.logger;
    this.checkCurrentUser();
    this.helpCenterInitService.serviceReady$.pipe(take(1)).subscribe((ready) => {
      if (ready) {
        this.isReady = true;
        this.eligibleOrgs = this.helpCenterInitService.eligibleOrgs;
        this.allRoles = this.helpCenterInitService.allRoles;
        this.reviewerOrgOptions = this.helpCenterInitService.reviewerOrgOptions;
        this.reviewerRoleOptions = this.helpCenterInitService.reviewerRoleOptions;
        this.reviewerDevPubOptions = this.helpCenterInitService.reviewerDevPubOptions;
      }

    });
    this.helpCenterInitService.tocMgrReady$.pipe(take(1)).subscribe((tocMgr) => {
      this.tocMgr = tocMgr;
    });
  }

  public checkCurrentUser() {
    const currentUser: CurrentUserProfile = this.loginService.getCurrentUser();
    if (currentUser && (this.currentUserProfileId !== currentUser.profile.id)) {
      this.currentUserName = currentUser.profile.lastName + ', ' + currentUser.profile.firstName;
      this.currentUserProfileId = currentUser.profile.id;
      this.canEditContent = this.permissionService.checkElements(ElementConstants.HELP_EDIT_CONTENT);
      this.canReviewContent = this.permissionService.checkElements(ElementConstants.HELP_REVIEW_CONTENT);
      this.currentOrgAncestryStr = currentUser.profile.currentNodeRef.ancestry;
      this.ancestryOrgIds = HelpUtil.getAncestryOrgIds(currentUser);
      this.userRoleIds = [];
      for (let i = 0; i < this.profileService.currRoles.length; i++) {
        this.userRoleIds[i] = this.profileService.currRoles[i].id;
      }
      this.logger.debug('Help, checkCurrentUser,\n    canEditContent = ' + this.canEditContent +
        ',\n    canReviewContent = ' + this.canReviewContent + ',\n    role count = ' + this.userRoleIds.length);
    }
  }

  public makeStandAlone() {
    this.standAlone = true;
    this.maximized = true;
    this.openHelp(false);
  }

  public setHelpToc(helpToc: HelpToc) {
    this.setHelpTocSource.next(helpToc);
  }

  public createProdHelpToc(): Observable<HelpToc> {
    const tocAssetFormat: HelpAssetFormat = this.tocMgr.getHelpAssetFormatInEffect('TOC', HelpUtil.currentRelease, DisplayMode.BEST_PUB);
    return this.createHelpToc(tocAssetFormat);
  }

  public createHelpToc(tocAssetFormat: HelpAssetFormat): Observable<HelpToc> {
    if (this.tocMgr) {
      if (!tocAssetFormat) {
        this.logger.warn('No HelpAssetFormat found for TOC, using a blank object');
        tocAssetFormat = new HelpAssetFormat({assetId: 'toc', formatType: HelpContentType.TOC});

      }
      return this.getFileContents(this.tocMgr, tocAssetFormat, HelpFileType.JSON).pipe(
        flatMap((data) => {
          const jsonStr = (data && data.length > 0) ? HelpUtil.bin2String(data) : HelpUtil.getEmptyTocString();
          const helpToc = new HelpToc(jsonStr, null, tocAssetFormat);
          this.logger.debug('HelpCenterComponent toc set: ' + ((helpToc) ? tocAssetFormat.id + '-' + tocAssetFormat.status : 'null'));
          return of(helpToc);
        }),
        take(1)
      );
    } else {
      this.logger.warn('No TOC Manager available to set table of contents.');
      return of(null);
    }
  }

  public revisitContent(helpLink: HelpLink) {
      this.revisitContentSource.next(helpLink);
  }

  public goToLinkNoHistory(helpLink: HelpLink) {
    // Help Center should not add an entry to the visit history
    // when it received a revisit conet t notice.
    this.revisitContentSource.next(helpLink);
  }
  public goToLink(helpLink: HelpLink) {
    this.selectedContentSource.next(helpLink);
  }

  public getCurrentUser(): Observable<any> {
    return this.get(`getCurrentUser`);
  }

  public getCacheSizeLimit(): Observable<number> {
    return this.get('getCacheSizeLimit');
  }

  public getCullingAgeThresholdMin(): Observable<number> {
    return this.get('getCullingAgeThresholdMin');
  }

  public getAllHelpContextMaps(): Observable<Array<HelpContextMap>> {
    return this.get('getAllHelpContextMaps');
  }

  public getHelpContextMapList(state: string, exactState: boolean, status: number): Observable<Array<HelpContextMap>> {
    return this.get(`getHelpContextMapList?state=` + state + `&exactState=` + exactState + `&status=` + status);
  }

  public updateReleaseList(releaseList: Release[]): Observable<Release[]> {
    return this.post(`updateReleaseList`, releaseList);
  }

  public getFileInfo(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileType: string): Observable<FileRef> {
    return this.get(`getFileInfo?relativePath=` + this.getFilePath(assetMgr, helpAssetFormat, fileType) + '&uploadedFileName=' + this.getFileName(helpAssetFormat, fileType));
  }

  public getPackageUploadHistory(): Observable<PackageUploadHistory> {
    return this.get(`getPackageUploadHistory`);
  }

  public clearHelpCenterContent(key: string): Observable<string> {
    return this.post(`clearHelpCenterContent?key=` + key, null);
  }

  public clearUploadHistory(key: string): Observable<string> {
    return this.post(`clearUploadHistory?key=` + key, null);
  }

  public downloadFile(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileType: string): Observable<BlobPart> {
    this.logger.debug(`${this.serviceName} - downloadFile`);
    const query = 'downloadFile?relativeFilePath=' + this.getFilePathAndName(assetMgr, helpAssetFormat, fileType) + '&useFileName=' + this.getFileName(helpAssetFormat, fileType);
    return this.getArrayBuffer(query);
  }

  public downloadPrintablePDF(helpAssetFormat: HelpAssetFormat, assetMgr: AssetManager, displayMode: DisplayMode) {
    if (helpAssetFormat) {
      this.downloadFile(assetMgr, helpAssetFormat, HelpFileType.PDF).pipe(take(1)).subscribe((response) => {
        const file = new Blob([response], {type: 'text/plain;charset=utf-8'});
        const fileName = this.getValidFileNameForTitle(assetMgr, helpAssetFormat, HelpFileType.PDF);
        saveAs(file, fileName);
      });
    } else {
      this.logger.warn('No PDF found for asset \'' + assetMgr.assetId + '\' for release ' + HelpUtil.currentRelease.name + '.');
    }
  }

  public getHelpContentFiles(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat): Observable<FileRef[]> {
    return this.get(`getRelatedFiles?relativePath=` + this.getFilePath(assetMgr, helpAssetFormat, 'ALL'));
  }

  public getImageFiles(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat): Observable<FileRef[]> {
    return this.get(`getRelatedFiles?relativePath=` + this.getFilePath(assetMgr, helpAssetFormat, HelpFileType.IMG));
  }

  public getFileContents(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileType: string, fileName?: string): Observable<any> {
    const path = (fileName) ? this.getFilePath(assetMgr, helpAssetFormat, fileType) + '/' + fileName : this.getFilePathAndName(assetMgr, helpAssetFormat, fileType);
    return this.get(`getFileContents?relativePath=` + path);
  }

  public copyFileContents(srcPath: string, tgtPath: string, fileName: string): Observable<any> {
    srcPath = srcPath.replace(/\\/g, '/');
    tgtPath = tgtPath.replace(/\\/g, '/');
    return this.post(`copyFileContents?srcFilePath=` + srcPath + `&fileName=` + fileName + `&tgtFilePath=` + tgtPath, '');
  }

  public getFileContentsBase64(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileType: string, fileName?: string): Observable<any> {
    const path = (fileName) ? this.getFilePath(assetMgr, helpAssetFormat, fileType) + '/' + fileName : this.getFilePathAndName(assetMgr, helpAssetFormat, fileType);
    return this.get(`getFileContentsBase64?relativePath=` + path);
  }

  public updateFileContents(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileType: string, fileData: string): Observable<any> {
    return this.post(`updateFileContents?filePath=` + this.getFilePath(assetMgr, helpAssetFormat, fileType) + '&fileName=' + this.getFileName(helpAssetFormat, fileType), fileData);
  }

  public saveHelpContextMap(helpContextMap: HelpContextMap): Observable<HelpContextMap> {
    if (!helpContextMap.id) {
      helpContextMap._metadata.createdDate = new Date();
    }
    helpContextMap.lastModifiedBy = this.currentUserName;
    helpContextMap._metadata.modifiedDate = new Date();
    return this.post(`updateHelpContextMap`, helpContextMap);
  }

  public deleteHelpContextMap(helpContextMap: HelpContextMap): Observable<HelpContextMap> {
    return this.post(`deleteHelpContextMap`, helpContextMap);
  }

  public openHelp(openInNewWindow: boolean) {
    if (openInNewWindow) {
      this.openHelpTab();
    } else {
      this.applicationState = this.stateService.$current.name;

      if (!this.applicationState.endsWith('*')) {
        this.applicationState += '.*';
      }

      this.openHelpSource.next(this.applicationState);
    }
  }

  private openHelpTab() {
    if (this.isHelpTabOpen()) {
      this.helpWindow.focus();
    } else {
      const loc = window.location;
      const baseUrl: string = loc.protocol + '//' + loc.hostname + ((loc.port) ? ':' + loc.port : '');
      const logicoleToken: string = this.authenticationService.getToken();

      let url: string = baseUrl + RouteConstants.HOME_ROOT.url + RouteConstants.HELP.url;

      if (logicoleToken) {
        url += '?logicoleToken=' + logicoleToken;
      }

      this.helpWindow = window.open(url, '_blank');
    }
  }

  private isHelpTabOpen(): boolean {
    return (this.helpWindow != null && !this.helpWindow.closed);
  }


  // Utility functions

  public createNewMap(forState: string): HelpContextMap {
    const newMap = new HelpContextMap();

    newMap.id = null;
    newMap.appliesToState = forState;
    newMap.status = HelpContentStatus.DEVELOPMENT;
    newMap.ticket = null;
    newMap.lastModifiedBy = this.currentUserName;
    newMap._metadata.modifiedDate = new Date();
    newMap._metadata.createdDate = newMap._metadata.modifiedDate;

    return newMap;
  }

  public createNewMapFromExisting(oldMap: HelpContextMap): HelpContextMap {
    const newMap = new HelpContextMap(oldMap);

    newMap.id = null;
    newMap.status = HelpContentStatus.DEVELOPMENT;
    newMap.ticket = null;
    newMap.lastModifiedBy = this.currentUserName;
    newMap._metadata.modifiedDate = new Date();
    newMap._metadata.createdDate = newMap._metadata.modifiedDate;

    return newMap;
  }

  public getFilePath(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileType: string): string {
    helpAssetFormat = (!helpAssetFormat.isOnOffMarker) ? helpAssetFormat : assetMgr.getHelpAssetFormatForMarker(helpAssetFormat);
    const relDir = HelpUtil.getDirNameForRelease(helpAssetFormat.release);
    let path = '/help/';
    path += (relDir) ? relDir + '/' : '';
    path += ((helpAssetFormat.assetId.length >= 4) ? helpAssetFormat.assetId.substring(0, 2) + '/' + helpAssetFormat.assetId.substring(2, 4) : helpAssetFormat.assetId) + '/';
    path += helpAssetFormat.formatType + '/' + helpAssetFormat.id;
    path += (fileType === HelpFileType.IMG) ? '/images' : '';
    return path;
  }

  public getFilePathAndName(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileType: string): string {
    return this.getFilePath(assetMgr, helpAssetFormat, fileType) + '/' + this.getFileName(helpAssetFormat, fileType);
  }

  public getFileName(helpAssetFormat: HelpAssetFormat, fileType: string): string {
//    if (!this.filenameHash) {
//      this.initFilenameHash();
//    }
    let filename = this.filenameHash[helpAssetFormat.formatType + '.' + fileType];
    if (!filename) {
      filename = this.filenameHash[helpAssetFormat.formatType + '.' + fileType];
    }
    if (!filename) {
      filename = 'unknown' + fileType;
    }
    return filename;
  }

  public getValidFileNameForTitle(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileType: string) {
    const name = (assetMgr && assetMgr.name) ? assetMgr.name : null;
    let s = (name) ? name + '.' + fileType.toLowerCase() : this.getFileName(helpAssetFormat, fileType);
    s = s.replace(new RegExp(/[\\/:\*\?"<>\|]/, 'g'), '-');
    return s.replace(new RegExp(/\s/, 'g'), '_');
  }

  private initFilenameHash() {
    this.filenameHash = {};
    // TODO Define constants for these or move to a config file
    this.filenameHash[HelpContentType.TOC + '.' + HelpFileType.JSON] = 'toc.json';
    this.filenameHash[HelpContentType.XW + '.' + HelpFileType.JSON] = 'xw.json';
    this.filenameHash[HelpContentType.TABLE + '.' + HelpFileType.JSON] = 'tbl.json';
    this.filenameHash[HelpContentType.FAQ + '.' + HelpFileType.JSON] = 'faq.json';
    this.filenameHash[HelpContentType.IMG + '.' + HelpFileType.JSON] = 'img.json';
    this.filenameHash[HelpContentType.SXS + '.' + HelpFileType.JSON] = 'sxs.json';
    this.filenameHash[HelpContentType.PDF + '.' + HelpFileType.PDF] = 'index.pdf';
    this.filenameHash[HelpContentType.WF + '.' + HelpFileType.XML] = 'wf.xml';
    this.filenameHash[HelpContentType.WF + '.' + HelpFileType.JSON] = 'wf.json';
    this.filenameHash[HelpContentType.HTML + '.' + HelpFileType.HTML] = 'index.html';
    this.filenameHash[HelpContentType.VIDEO + '.' + HelpFileType.JSON] = 'video.json';
    this.filenameHash[HelpContentType.PE + '.' + HelpFileType.JSON] = 'pe.json';
    this.filenameHash[HelpContentType.JKO + '.' + HelpFileType.JSON] = 'jko.json';
  }

  public getContextMapList(context: string, exactState: boolean, status: number): Observable<HelpContextMap[]> {
    let pubMap: HelpContextMap;
    let devMap: HelpContextMap;

    return this.getHelpContextMapList(context, exactState, status).pipe(
      flatMap((list) => {
        for (let i = 0; i < list.length; i++) {
          if (list[i].status === HelpContentStatus.PUBLISHED) {
            pubMap = HelpContextMap.compareMaps(pubMap, list[i], 'published', this.logger);
          } else if (list[i].status === HelpContentStatus.DEVELOPMENT) {
            devMap = HelpContextMap.compareMaps(devMap, list[i], 'development', this.logger);
          }
        }
        pubMap = (pubMap) ? new HelpContextMap(pubMap) : null;
        devMap = (devMap) ? new HelpContextMap(devMap) : null;
        if (pubMap) {
          return this.assetManagerCacheService.getAssetMgrsForIds(pubMap.assetIds);
        } else {
          return of([])
        }
      }),
      flatMap((assetMgrs) => {
        if (pubMap) {
          pubMap.assetMgrs = assetMgrs;
        }
        if (devMap) {
          return this.assetManagerCacheService.getAssetMgrsForIds(devMap.assetIds);
        } else {
          return of([]);
        }
      }),
      flatMap((assetMgrs) => {
        if (devMap) {
          devMap.assetMgrs = assetMgrs;
        }
        return of([pubMap, devMap]);
      }),
      take(1)
    );
  }

}
