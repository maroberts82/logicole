import {HelpSearchCriteria} from '../models/help-search-criteria.model';
import {Observable, of, Subject} from 'rxjs';
import {AssetManager} from '../models/asset-manager';
import {AssetFormatManager} from '../models/asset-format-manager';
import {HelpAsset} from '../models/help-asset.model';
import {HelpAssetFormat} from '../models/help-asset-format.model';
import {Release} from '../models/release.model';

export class AssetManagerCacheServiceMock {

  private recacheCompleteSource: Subject<any> = new Subject<any>();
  public recacheComplete$ = this.recacheCompleteSource.asObservable();

  constructor() {
  }

  public recacheAll() {
  }


  public getAssetMgrList(): Observable<AssetManager[]> {
    return of();
  }

  public getAssetMgrForId(assetId: string): Observable<AssetManager> {
    return of();
  }

  public getAssetMgrsForIds(assetIds: string[]): Observable<AssetManager[]> {
    return of();
  }

  public getTocAssetManager(): Observable<AssetManager> {
    return of();
  }


  public getAssetFormatManagerList(): Observable<AssetFormatManager[]> {
    return of();
  }


  public getHelpAssetList(helpSearchCriteria: HelpSearchCriteria): Observable<HelpAsset[]> {
    return of();
  }

  public getHelpAssetFormatList(helpSearchCriteria: HelpSearchCriteria): Observable<HelpAssetFormat[]> {
    return of();
  }


  public saveHelpAsset(helpAsset: HelpAsset): Observable<HelpAsset> {
    return of();
  }

  public saveHelpAssetFormat(helpAssetFormat: HelpAssetFormat): Observable<HelpAssetFormat> {
    return of();
  }

  public createNewHelpAssetVersion(assetMgr: AssetManager, release: Release): HelpAsset {
    return null;
  }

  public createNewHelpAssetFormatVersion(assetMgr: AssetManager, release: Release, formatType: string, template: HelpAssetFormat, onOffMarker?: boolean): HelpAssetFormat {
    return null;
  }


}
