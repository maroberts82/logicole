import {Injectable} from '@angular/core';
import {forkJoin, Observable, of, Subject} from 'rxjs';
import {HelpCenterService} from '../help-center/help-center.service';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {LoggerService} from '@lc-logger-service';
import {StateService} from '@uirouter/core';
import {AssetManager} from '../models/asset-manager';
import {HelpAssetFormat} from '../models/help-asset-format.model';
import {RouteConstants, RouteInfo} from '@lc-constants/*';
import {HelpUtil} from '../models/help-util';
import {HelpFileType} from '../models/help-file-type.enum';
import {HelpAsset} from '../models/help-asset.model';
import {flatMap, take} from 'rxjs/operators';
import {AssetManagerCacheService} from '../help-center/asset-manager-cache.service';
import {FileRef} from '@lc-app-models';
import {MainNavService, NotificationService} from '@lc-services/*';
import {Release} from '../models/release.model';
import {AssetChangeEvent} from '../models/asset-change-event.model';
import {DisplayMode} from '../models/display-mode.enum';
import {HelpContextMap} from '../models/help-context-map.model';
import {HelpContentStatus} from '../models/help-content-status.enum';
import {PackageUploadSummary} from '../models/package-upload-summary.model';
import {PermissionApiService} from '../../access/permission-management/services/permission-api.service';
import {UploadJobMonitorService} from './upload-job-monitor.service';

@Injectable({
  providedIn: 'root'
})
export class HelpBuilderService {
  public itemsPerPage: number;

  public allStateKeys: string[] = [];
  public selectedCellKey: string;
  public selectedRelease: Release;
  public editingAssetMgr: AssetManager;
  public editingHelpAsset: HelpAsset;
  public editingHelpAssetFormat: HelpAssetFormat;
  public helpAssetFormatForUpload: HelpAssetFormat;
  public helpAssetManagerForUpload: AssetManager;
  public selectedContextMap: HelpContextMap;

  public returnToRouteInfo: RouteInfo;
  public returnToRouteInfoForUpload: RouteInfo;
  public contentUploadPath: string;
  public contentUploadFileName: string;
  public contentUploadFileType: string;

  public assetChangeSource: Subject<AssetChangeEvent> = new Subject<AssetChangeEvent>();
  public assetChange$ = this.assetChangeSource.asObservable();

  constructor(private logger: LoggerService,
              private stateService: StateService,
              private permissionService: PermissionApiService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private mainNavService: MainNavService,
              private assetManagerCacheService: AssetManagerCacheService,
              private uploadJobMonitorService: UploadJobMonitorService,
              private helpCenterService: HelpCenterService) {

    const keys = [];
    this.permissionService.getStates().pipe(take(1)).subscribe((states) => {
      for (const state of states) {
        keys.push(state.name + '.*');
      }
      this.allStateKeys = keys;
    });

  }

  //
  // Event Handling Methods
  //

  public fireAssetChange(assetMgr: AssetManager, helpAsset: HelpAsset, helpAssetFormat: HelpAssetFormat, release: Release) {
    this.logger.debug('fireAssetChange() -> ' + ((helpAssetFormat) ? helpAssetFormat.id + ', ' +  helpAssetFormat.status + ', ' + helpAssetFormat.release + ', ' + release.name + ', ' + helpAssetFormat.isOnOffMarker + ', ' + helpAssetFormat.show : null));
    const status = (helpAssetFormat) ? helpAssetFormat.status : ((helpAsset) ? helpAsset.status : 'NA');
    const key = ((helpAssetFormat) ? helpAssetFormat.formatType : 'NA') + '.' + status + '.' + release.index;
    const event = new AssetChangeEvent(key, helpAsset, helpAssetFormat, release, assetMgr);
    this.selectedCellKey = event.key;
    this.selectedRelease = event.release;
    this.editingAssetMgr = event.assetMgr;
    this.editingHelpAsset = event.helpAsset;
    this.editingHelpAssetFormat = event.helpAssetFormat;
    this.assetChangeSource.next(event);
  }


  //
  // Navigation actions
  //

  public goToAssetEditor(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat) {
    if (helpAssetFormat) {
      const rel: Release = HelpUtil.getRelease(helpAssetFormat.release);
      this.selectedCellKey = helpAssetFormat.formatType + '.' + helpAssetFormat.status + '.' + rel.index;
      this.selectedRelease = rel;
    }
    this.editingAssetMgr = assetMgr;
    this.editingHelpAssetFormat = helpAssetFormat;
    this.returnToRouteInfo = this.getCurrentStateRouteInfo();
    this.navigationService.navigateToState(RouteConstants.HELP_ASSET_EDIT);
  }

  public goToContextMapEditor(contextMap: HelpContextMap) {
    this.selectedContextMap = contextMap;
    this.returnToRouteInfo = this.getCurrentStateRouteInfo();
    this.navigationService.navigateToState(RouteConstants.HELP_BUILDER);
  }

  public goToContentUpload(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileType: string) {
    this.helpAssetManagerForUpload = assetMgr;
    this.helpAssetFormatForUpload = helpAssetFormat;
    this.contentUploadFileType = fileType;
    this.contentUploadPath = this.helpCenterService.getFilePath(assetMgr, helpAssetFormat, fileType);
    // If we don't pass a filename to the upload service, it will use the name of the file as it exists on the source.
    this.contentUploadFileName = (fileType === HelpFileType.IMG) ? '' : this.helpCenterService.getFileName(helpAssetFormat, fileType);
    this.returnToRouteInfoForUpload = this.getCurrentStateRouteInfo();
    this.navigationService.navigateToState(RouteConstants.HELP_CONTENT_UPLOAD);
  }

  public returnToPrevious() {
    this.navigationService.navigateToState(this.returnToRouteInfo);
  }
  public returnFromUpload() {
    this.navigationService.navigateToState(this.returnToRouteInfoForUpload);
  }

  private getCurrentStateRouteInfo(): RouteInfo {
    const state = this.stateService.$current.name;
    if (state === RouteConstants.HELP_BUILDER.name) {
      return RouteConstants.HELP_BUILDER;
    } else if (state === RouteConstants.HELP_ASSET_EDIT.name) {
      return RouteConstants.HELP_ASSET_EDIT;
    } else if (state === RouteConstants.HELP_TOC_EDITOR.name) {
      return RouteConstants.HELP_TOC_EDITOR;
    } else if (state === RouteConstants.HELP_CONTENT_REPORT.name) {
      return RouteConstants.HELP_CONTENT_REPORT;
    } else if (state === RouteConstants.HELP_CONTEXT_MAP_REPORT.name) {
      return RouteConstants.HELP_CONTEXT_MAP_REPORT;
    }
  }



  public getAppAreas(): string[] {
    const masterNav = (this.mainNavService.masterNav) ? this.mainNavService.masterNav : [];
    const vals = [];
    for (let i = 0; i < masterNav.length; i++) {
      const mainArea = masterNav[i].tooltip;
      vals.push(mainArea);
      if (masterNav[i].navChoices) {
        for (let j = 0; j < masterNav[i].navChoices.length; j++) {
          const subArea = masterNav[i].navChoices[j].breadcrumb;
          if (subArea !== mainArea) {
            vals.push(mainArea + ' - ' + subArea);
          }
        }
      }
    }
    vals.sort();
    return vals;
  }

  public uploadJobComplete2(pkgUploadSummary: PackageUploadSummary) {
    if ((pkgUploadSummary.uploadType === 'Content Pkg') ||(pkgUploadSummary.uploadType === 'Clear')) {
      this.assetManagerCacheService.recacheAll();
    }
  }

  public addAssetFormatOnOffMarker(assetMgr: AssetManager, formatType: string, release: Release, val: boolean) {
    const existingPublishedVersion: HelpAssetFormat = assetMgr.getPublishedFormat(formatType, release);
    if (!existingPublishedVersion) {
      const newMarker: HelpAssetFormat = this.assetManagerCacheService.createNewHelpAssetFormatVersion(assetMgr, release, formatType, null, true, val);
      this.assetManagerCacheService.saveHelpAssetFormat(assetMgr, newMarker).pipe(take(1)).subscribe((updatedHelpAssetFormat) => {
        this.fireAssetChange(assetMgr, null, updatedHelpAssetFormat, release);
      });
    }
  }

  public addAssetFormatVersion(assetMgr: AssetManager, formatType: string, release: Release) {
    const existingVersion: HelpAssetFormat = assetMgr.getHelpAssetFormatUnderReview(formatType, release);
    let newVersion: HelpAssetFormat;
    if (!existingVersion) {
      const copyFilesFrom: HelpAssetFormat = assetMgr.getHelpAssetFormatInEffect(formatType, release, DisplayMode.BEST_DEV_OR_PUB, true);
      const newHelpAssetFormat: HelpAssetFormat = this.assetManagerCacheService.createNewHelpAssetFormatVersion(assetMgr, release, formatType, copyFilesFrom);
      let fileList;

      this.assetManagerCacheService.saveHelpAssetFormat(assetMgr, newHelpAssetFormat).pipe(
        flatMap((newVer) => {
          newVersion = newVer;
          if (newVersion && copyFilesFrom) {
            return this.helpCenterService.getHelpContentFiles(assetMgr, copyFilesFrom);
          } else {
            this.logger.warn('No previous ' + formatType + ' version identified when attempting to create a new ' + formatType + ' version.');
            return of([]);
          }
        }),
        flatMap((list) => {
          const result = this.analyzeFileRefs(list, copyFilesFrom, newVersion);
          if (list.length > 0) {
            fileList = result[0];
            const copyCalls: Observable<any>[] = result[1];
            return forkJoin(copyCalls);
          } else {
            fileList = [];
            return of([]);
          }
        }),
        flatMap((copyResults) => {
          this.provideFileCopyNotification(copyResults, fileList);
          return of(newVersion);
        }),
        take(1)
      ).subscribe((updatedHelpAssetFormat) => {
        this.fireAssetChange(assetMgr, null, updatedHelpAssetFormat, release);
      });
    } else {
      this.notificationService.warningMsg('A new ' + formatType + ' version of asset ' + assetMgr.assetId + ' already exists for release ' + release.name + '.');
      this.fireAssetChange(assetMgr, null, existingVersion, release);
    }
  }

  private analyzeFileRefs(fileRefList: FileRef[], oldVer: HelpAssetFormat, newVer: HelpAssetFormat): any[] {
    const oldVerRelDir = (oldVer) ? HelpUtil.getDirNameForRelease(oldVer.release) : '';
    const newVerRelDir = HelpUtil.getDirNameForRelease(newVer.release);
    const newRelDir    = (newVerRelDir) ? newVerRelDir + '/' : '';
    const regex = new RegExp('[\\\\|/]' + oldVerRelDir + '[\\\\|/]');
    const fileList: string[] = [];
    const copyCalls: Observable<any>[] = [];

    for (let i = 0; i < fileRefList.length; i++) {
      const fileRef: FileRef = fileRefList[i];
      fileList.push(fileRef.uploadedFileName);

      let srcPath = fileRef.filePath;
      srcPath = srcPath.replace(fileRef.uploadedFileName, '');

      let tgtPath = srcPath;

      if (!oldVerRelDir && newVerRelDir) {
        tgtPath = tgtPath.replace('help', 'help/' + newVerRelDir + '/');
      } else if (oldVerRelDir && !newVerRelDir) {
        tgtPath = tgtPath.replace(regex, '/');
      } else if (oldVerRelDir && newVerRelDir) {
        tgtPath = tgtPath.replace(regex, '/' + newVerRelDir + '/');
      }

      tgtPath = tgtPath.replace(oldVer.id, newVer.id);
      const fileName = fileRef.uploadedFileName;
      copyCalls.push(this.helpCenterService.copyFileContents(srcPath, tgtPath, fileName));
    }
    return [fileList, copyCalls];
  }

  private provideFileCopyNotification(copyResults: any[], fileList: string[]) {
    let successCount = 0;
    let errFileList = [];

    for (let i = 0; i < copyResults.length; i++) {
      if (copyResults[i].Success) {
        successCount++;
      } else {
        errFileList.push(fileList[i]);
      }
    }

    let msg = 'Copied ' + successCount + ' of ' + fileList.length + ' files';
    if (fileList.length === 0) {
      msg = 'No files to copy';
    } else if (successCount === fileList.length) {
      msg += ' successfully.';
    } else if (errFileList.length === 1) {
      msg += '. One error:\n';
    } else {
      msg += '. ' + errFileList.length + ' errors:\n';
    }

    if (errFileList.length === 0) {
      this.notificationService.successMsg(msg);
    } else {
      msg += 'ERRORS:\n' + errFileList.join('\n');
      this.notificationService.warningMsg(msg);
    }
  }

}
