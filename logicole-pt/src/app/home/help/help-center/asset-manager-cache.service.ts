import {Injectable, OnDestroy} from '@angular/core';
import {ApiService} from '../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {forkJoin, Observable, of, Subject} from 'rxjs';
import {HelpAsset} from '../models/help-asset.model';
import {HelpSearchCriteria} from '../models/help-search-criteria.model';
import {AssetManager} from '../models/asset-manager';
import {HelpAssetFormat} from '../models/help-asset-format.model';
import {takeUntil, flatMap, take} from 'rxjs/operators';
import {AssetFormatManager} from '../models/asset-format-manager';
import {Release} from '../models/release.model';
import {HelpContentStatus} from '../models/help-content-status.enum';
import {AssetManagerSet} from '../models/asset-manager-set';
import {HelpLink} from '../models/help-link.model';
import {DisplayMode} from '../models/display-mode.enum';
import {ReleaseMode} from '../models/release-mode.enum';
import {HelpCenterInitService} from './help-center-init.service';

@Injectable({
  providedIn: 'root'
})
export class AssetManagerCacheService extends ApiService implements OnDestroy {

  private serviceName: string = 'AssetManagerCacheService';
  private allMgrSet: AssetManagerSet;

//  private assetMgrListSource: Subject<AssetManager[]> = new Subject<AssetManager[]>();
//  private assetFormatMgrListSource: Subject<AssetFormatManager[]> = new Subject<AssetFormatManager[]>();
  private cacheChangeSource: Subject<any> = new Subject<any>();
  private recacheCompleteSource: Subject<any> = new Subject<any>();

//  public assetMgrList$ = this.assetMgrListSource.asObservable();
//  public assetFormatMgrList$ = this.assetFormatMgrListSource.asObservable();
  public cacheChange$ = this.cacheChangeSource.asObservable();
  public recacheComplete$ = this.recacheCompleteSource.asObservable();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService,
              private helpCenterInitService: HelpCenterInitService) {

    super(ApiConstants.HELP_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);

//    const cacheAll: boolean = true;

    this.allMgrSet = new AssetManagerSet(this.logger);
    this.helpCenterInitService.notifyReady().pipe(takeUntil(this.destroy$)).subscribe((ready) => {
      if (ready) {
        this.recacheAll();
//        if (this.helpCenterService.canEditContent && cacheAll) {
//          // Since the current user is a Help Developer, go ahead and cache all HelpAsset and HelpAssetFormat data
//          logger.debug('Caching all AssetManagers for Help Developer user.');
//          this.recacheAll();
//        } else {
//          this.getTocAssetManager().pipe(takeUntil(this.destroy$)).subscribe((tocAssetMgr) => {
//            this.onTocManagerReady(tocAssetMgr);
//          });
//        }
      }
    });
  }

  // tslint:disable-next-line:use-lifecycle-interface
  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public recacheAll() {
    const recacheStart = Date.now();
    this.getAssetManagerSet(new HelpSearchCriteria()).pipe(take(1)).subscribe((data) => {
      this.allMgrSet = data;
//      this.assetMgrListSource.next(this.allMgrSet.getAssetManagers());
//      this.assetFormatMgrListSource.next(this.allMgrSet.getAssetFormatManagers());
      this.onTocManagerReady(this.allMgrSet.getTOCAssetManager());
      const recacheFinish = Date.now();
      this.logger.debug('Cache of help assets took ' + ((recacheFinish - recacheStart)/1000) + ' seconds.');
      this.recacheCompleteSource.next();
    });
  }

  private onTocManagerReady(tocAssetMgr: AssetManager) {
    this.helpCenterInitService.onTocManagerReady(tocAssetMgr);
  }

  /////////////////////////////////////////////////
  //
  //  Methods to get AssetManagers
  //
  /////////////////////////////////////////////////

  // Required by asset-list
  public getAssetMgrList(): Observable<AssetManager[]> {
//    if (this.allMgrSet) {
      return of(this.allMgrSet.getAssetManagers());
//    } else {
//      return this.assetMgrList$;
//    }
  }

  public getAssetMgrListForCriteria(helpSearchCriteria: HelpSearchCriteria): Observable<AssetManager[]> {
//    if (this.allMgrSet) {
      return of(this.allMgrSet.getAssetManagersForCriteria(helpSearchCriteria));
//    } else {
//      return this.getAssetManagerSet(helpSearchCriteria).pipe(
//        flatMap((assetMgrSet) => {
//          return of(assetMgrSet.getAssetManagers());
//        }),
//        take(1));
//    }
  }

  // Required by toc-editor-component
  public getAssetMgrForId(assetId: string): Observable<AssetManager> {
//    if (this.allMgrSet) {
      return of(this.allMgrSet.getAssetManagerForId(assetId));
//    } else {
//      return this._getAssetMgrForId(assetId);
//    }
  }

  // Required by context-map-component and help-context-nav-component
  public getAssetMgrsForIds(assetIds: string[]): Observable<AssetManager[]> {
//    if (this.allMgrSet) {
      return of(this.allMgrSet.getAssetManagerForIds(assetIds));
//    } else {
//      return this._getAssetMgrsForIds(assetIds);
//    }
  }

  // Required by help-center-component
//  public getTocAssetManager(): Observable<AssetManager> {
////    if (this.allMgrSet) {
//      return of(this.allMgrSet.getTOCAssetManager());
////    } else {
////      return this._getTOCAssetManagerObs();
////    }
//  }

  public getHelpLink(assetId: string, formatType: string, release: Release, releaseMode: ReleaseMode, displayMode: DisplayMode): Observable<HelpLink> {
    return this.getAssetMgrForId(assetId).pipe(
      flatMap((assetMgr) => {
        if (assetMgr) {
          const helpLink = HelpLink.getHelpLink(assetMgr, formatType, release, releaseMode, displayMode);
          if (helpLink) {
            return of(helpLink);
          } else {
            this.logger.warn('No default format found for \'' + assetId + '\'');
          }
        } else {
          this.logger.warn('No AssetManager found for \'' + assetId + '\'');
        }
        return of(null);
      }),
      take(1)
    );
  }


  /////////////////////////////////////////////////
  //
  //  Methods to get AssetFormatManagers
  //
  /////////////////////////////////////////////////

  // Required by asset-format-list and help-content-report
  public getAssetFormatManagerList(): Observable<AssetFormatManager[]> {
//    if (this.allMgrSet) {
      return of(this.allMgrSet.getAssetFormatManagers());
//    } else {
//      return this.assetFormatMgrList$;
//    }
  }


  ////////////////////////////////////////////////////////////
  //
  //  Methods to get HelpAsset and HelpAssetFormat Lists
  //
  ////////////////////////////////////////////////////////////

  private getHelpAssetList(helpSearchCriteria: HelpSearchCriteria): Observable<HelpAsset[]> {
    return this.post(`getHelpAssetList`, helpSearchCriteria);
  }

  private getHelpAssetFormatList(helpSearchCriteria: HelpSearchCriteria): Observable<HelpAssetFormat[]> {
    return this.post(`getHelpAssetFormatList`, helpSearchCriteria);
  }


  /////////////////////////////////////////////////////
  //
  //  Methods needed for create, update, and delete
  //
  /////////////////////////////////////////////////////

  public publishHelpAsset(helpAsset: HelpAsset): Observable<HelpAsset> {
    return this.updateHelpAsset(helpAsset, true);
  }

  public saveHelpAsset(helpAsset: HelpAsset): Observable<HelpAsset> {
    return this.updateHelpAsset(helpAsset, false);
  }

  private updateHelpAsset(helpAsset: HelpAsset, publish: boolean): Observable<HelpAsset> {
    // Make sure the cache and teh presentation component are using the same instance.
    const isNew = !(helpAsset.id);
    if (this.allMgrSet && !isNew) {
      this.allMgrSet.removeHelpAsset(helpAsset);
    }
    helpAsset.status = (publish) ? HelpContentStatus.PUBLISHED : helpAsset.status;
    return this.post(`saveHelpAsset`, helpAsset).pipe(
      flatMap((updatedHelpAsset) => {
        if (this.allMgrSet) {
          this.allMgrSet.addNewHelpAsset(updatedHelpAsset, isNew);
        }
        return of(updatedHelpAsset);
      }),
      take(1)
    );
  }

  public deleteHelpAsset(helpAsset: HelpAsset): Observable<HelpAsset> {
    if (this.allMgrSet) {
      this.allMgrSet.removeHelpAsset(helpAsset);
    }
    return this.post(`deleteHelpAsset`, helpAsset);
  }



  public publishHelpAssetFormat(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat): Observable<HelpAssetFormat> {
    return this.updateHelpAssetFormat(assetMgr, helpAssetFormat, true);
  }

  public saveHelpAssetFormat(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat): Observable<HelpAssetFormat> {
    return this.updateHelpAssetFormat(assetMgr, helpAssetFormat, false);
  }

  private updateHelpAssetFormat(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, publish: boolean): Observable<HelpAssetFormat> {
    // Make sure the cache and the presentation component are using the same instance.
    let updatedVer: HelpAssetFormat;
    const isNew = !(helpAssetFormat.id);
    if (this.allMgrSet && !isNew) {
      this.allMgrSet.removeHelpAssetFormat(helpAssetFormat);
    }
    helpAssetFormat.status = (publish) ? HelpContentStatus.PUBLISHED : helpAssetFormat.status;
    return this.post(`saveHelpAssetFormat`, helpAssetFormat).pipe(
      flatMap((updatedHelpAssetFormat) => {
        updatedVer = updatedHelpAssetFormat;
        this.fireCacheUpdated('Updated HelpAssetFormat ' + updatedHelpAssetFormat.id);
        if (this.allMgrSet) {
          this.allMgrSet.addNewHelpAssetFormat(updatedHelpAssetFormat);
        }
        return this.performRedundantMarkerChecks(assetMgr, helpAssetFormat.formatType);
      }),
      flatMap(() => {
        return of(updatedVer);
      }),
      take(1)
    );
  }

  public deleteHelpAssetFormat(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, skipRedundantMarkerCheck?: boolean): Observable<HelpAssetFormat> {
    if (this.allMgrSet) {
      this.allMgrSet.removeHelpAssetFormat(helpAssetFormat);
    }
    this.fireCacheUpdated('Deleted HelpAssetFormat ' + helpAssetFormat.id);
    return this.post(`deleteHelpAssetFormat`, helpAssetFormat).pipe(
      flatMap(() => {
        if (!skipRedundantMarkerCheck) {
          return this.performRedundantMarkerChecks(assetMgr, helpAssetFormat.formatType);
        }
        return of(null);
      }),
      flatMap(() => {
        return of(helpAssetFormat);
      }),
      take(1));
  }

  private performRedundantMarkerChecks(assetMgr: AssetManager, formatType: string): Observable<any> {
    const redundantMarkers = assetMgr.getRedundantFormatMarkers(formatType);
    const deleteCalls: Observable<HelpAssetFormat>[] = [];
    for (const marker of redundantMarkers) {
      deleteCalls.push(this.deleteHelpAssetFormat(assetMgr, marker, true));
    }
    if (deleteCalls.length > 0) {
      return forkJoin(deleteCalls);
    }
    return of(null);
  }


  public createNewHelpAssetVersion(assetMgr: AssetManager, release: Release): HelpAsset {
    const existingVersion: boolean = !!assetMgr.getHelpAssetUnderReview(release);
    if (!existingVersion) {
      const newHelpAsset = new HelpAsset(assetMgr.getHelpAssetInEffect(release));
      newHelpAsset.id = null;
      newHelpAsset.assetId = assetMgr.assetId;
      newHelpAsset.release = release.name;
      newHelpAsset.ticket = null;
      newHelpAsset.status = HelpContentStatus.DEVELOPMENT;
      assetMgr.addHelpAsset(newHelpAsset, release.index);
      this.fireCacheUpdated('Added HelpAsset ' + newHelpAsset.id);
      return newHelpAsset;
    }
  }

  // Note:  Caller should first ensure a new version can/should be created.
  public createNewHelpAssetFormatVersion(assetMgr: AssetManager, release: Release, formatType: string, template: HelpAssetFormat, onOffMarker?: boolean, onOffMarkerVal?: boolean): HelpAssetFormat {
    // TODO template isn't really serving much purpose here.  Consider eliminating.
    const newHelpAssetFormat = new HelpAssetFormat(template);
    newHelpAssetFormat.id = null;
    newHelpAssetFormat.assetId = assetMgr.assetId;
    newHelpAssetFormat.formatType = formatType;
    newHelpAssetFormat.release = release.name;
    newHelpAssetFormat.ticket = null;
    newHelpAssetFormat.status = (onOffMarker) ? HelpContentStatus.PUBLISHED : HelpContentStatus.DEVELOPMENT;
    newHelpAssetFormat.show = (onOffMarker) ? onOffMarkerVal : true;
    newHelpAssetFormat.isOnOffMarker = onOffMarker;

    if (this.allMgrSet) {
      this.allMgrSet.addNewHelpAssetFormat(newHelpAssetFormat);
    } else {
      assetMgr.addHelpAssetFormat(newHelpAssetFormat, release.index);
    }
    this.fireCacheUpdated('Added HelpAssetFormat ' + newHelpAssetFormat.id);
    return newHelpAssetFormat;
  }

  private fireCacheUpdated(descr: string) {
    this.cacheChangeSource.next(descr);
  }



  //////////////////////////////////////////////////////////
  //
  //  Private methods to construct AssetManagerSet sets
  //
  //////////////////////////////////////////////////////////

  private getAssetManagerSet(helpSearchCriteria: HelpSearchCriteria): Observable<AssetManagerSet> {
    const newAssetMgrSet = new AssetManagerSet(this.logger);
    return this.getHelpAssetList(helpSearchCriteria).pipe(
      flatMap((data) => {
        newAssetMgrSet.setHelpAssetList(data);
        return this.getHelpAssetFormatList(helpSearchCriteria);
      }),
      flatMap((list) => {
        newAssetMgrSet.setHelpAssetFormatList(list);
        return of(newAssetMgrSet);
      }),
      take(1)
    );
  }

//  private _getTOCAssetManagerObs(): Observable<AssetManager> {
//    const searchCriteria = new HelpSearchCriteria();
//    searchCriteria.clearAnyValues();
//    searchCriteria.formatType = 'TOC';
//    return this.getAssetManagerSet(searchCriteria).pipe(
//      flatMap((tocMgrSet) => {
//        return of (tocMgrSet.getTOCAssetManager());
//      })
//    );
//  }

//  private _getAssetMgrForId(assetId: string): Observable<AssetManager> {
//    const searchCriteria = new HelpSearchCriteria();
//    searchCriteria.clearAnyValues();
//    searchCriteria.assetId = assetId;
//    return this.getAssetManagerSet(searchCriteria).pipe(
//      flatMap((assetMgrSet) => {
//        const list: AssetManager[] = assetMgrSet.getAssetManagers();
//        if (list.length > 1) {
//          this.logger.warn('Unexpected condition, found ' + list.length + ' AssetManagers for assetId \'' + assetId + '\'.');
//        }
//        return of(list[0]);
//      }),
//      take(1)
//    );
//  }

//  private _getAssetMgrsForIds(assetIds: string[]): Observable<AssetManager[]> {
//    const searchCriteria = new HelpSearchCriteria();
//    searchCriteria.clearAnyValues();
//    searchCriteria.assetIdList = assetIds;
//    return this.getAssetManagerSet(searchCriteria).pipe(
//      flatMap((assetMgrSet) => {
//        return of(assetMgrSet.getAssetManagers());
//      }),
//      take(1)
//    );
//  }

}
