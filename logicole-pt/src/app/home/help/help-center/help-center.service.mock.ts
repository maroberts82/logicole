import {Observable, of, Subject} from 'rxjs';
import {HelpContextMap} from '../models/help-context-map.model';
import {HelpToc} from '../models/help-toc.model';
import {FileRef, LcNodeTree, Organization, Role} from '@lc-app-models';
import {PackageUploadHistory} from '../models/package-upload-history.model';
import {HelpAssetFormat} from '../models/help-asset-format.model';
import {AssetManager} from '../models/asset-manager';
import {Release} from '../models/release.model';
import {HelpLink} from '../models/help-link.model';

export class HelpCenterServiceMock {

  private openHelpSource: Subject<string> = new Subject<string>();
  private selectedContentSource: Subject<HelpLink> = new Subject<HelpLink>();
  private revisitContentSource: Subject<HelpLink> = new Subject<HelpLink>();
  private setHelpTocSource: Subject<HelpToc> = new Subject<HelpToc>();

  public openHelp$ = this.openHelpSource.asObservable();
  public selectedContent$ = this.selectedContentSource.asObservable();
  public revisitContent$ = this.revisitContentSource.asObservable();
  public setHelpToc$ = this.setHelpTocSource.asObservable();


  constructor() {
  }

  public checkCurrentUser() {
  }

  public makeStandAlone() {
  }

  public createProdHelpToc(): Observable<HelpToc> {
    return of(null);
  }

  public onTocEvent(eventType: number, helpToc: HelpToc, assetMgr?: AssetManager) {
  }

  public getCurrentRelease(): Observable<string> {
    return of();
  }

  public getCurrentUser(): Observable<any> {
    return of();
  }

  public getCacheSizeLimit(): Observable<number> {
    return of();
  }

  public getCullingAgeThresholdMin(): Observable<number> {
    return of();
  }

  public getAllHelpContextMaps(): Observable<Array<HelpContextMap>> {
    return of();
  }

  public getHelpContextMapList(state: string, exactState: boolean, status: number): Observable<Array<HelpContextMap>> {
    return of();
  }

  public updateReleaseList(releaseList: Release[]): Observable<Release[]> {
    return of();
  }

  public getFileInfo(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileType: string): Observable<FileRef> {
    return of();
  }

  public getPackageUploadHistory(): Observable<PackageUploadHistory> {
    return of();
  }

  public clearHelpCenterContent(): Observable<string> {
    return of();
  }

  public clearUploadHistory(key: string): Observable<string> {
    return of();
  }

  public downloadFile(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileType: string): Observable<BlobPart> {
    return of();
  }

  public downloadPrintablePDF(helpAssetFormat: HelpAssetFormat) {
  }

  public getHelpContentFiles(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat): Observable<FileRef[]> {
    return of();
  }

  public getImageFiles(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat): Observable<FileRef[]> {
    return of();
  }

  public getFileContents(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileType: string, fileName?: string): Observable<any> {
    return of();
  }

  public copyFileContents(srcPath: string, tgtPath: string, fileName: string): Observable<any> {
    return of();
  }

  public getFileContentsBase64(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileType: string, fileName?: string): Observable<any> {
    return of();
  }

  public updateFileContents(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileType: string, fileData: string): Observable<any> {
    return of();
  }

  public saveHelpContextMap(helpContextMap: HelpContextMap): Observable<HelpContextMap> {
    return of();
  }

  public deleteHelpContextMap(helpContextMap: HelpContextMap): Observable<HelpContextMap> {
    return of();
  }

  public openHelp(separateWindow: boolean) {
  }

  public createNewMap(forState: string): HelpContextMap {
    return new HelpContextMap();
  }

  public createNewMapFromExisting(oldMap: HelpContextMap): HelpContextMap {
    return new HelpContextMap(oldMap);
  }

}
