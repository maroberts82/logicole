import {HelpContextMap} from '../models/help-context-map.model';
import {Observable, of, Subject} from 'rxjs';
import {HelpContextMapEvent} from '../models/help-context-map-event.model';
import {AssetManager} from '../models/asset-manager';
import {HelpAssetFormat} from '../models/help-asset-format.model';
import {AssetChangeEvent} from '../models/asset-change-event.model';
import {PackageUploadSummary} from '../models/package-upload-summary.model';
import {PackageUploadHistory} from '../models/package-upload-history.model';

export class HelpBuilderServiceMock {

  public allStateKeys: string[] = [];
  public retireButtonText: string = 'Retire';
  public editMetaDataBtnMapped: string = 'Edit Asset';
  public editMetaDataBtnAvail: string = 'Edit Asset';
  public editAssetBtnAvail: string = 'Edit Asset';
  public editAssetBtnMapped: string = 'Edit Asset';

  public selectedAvailableAsset: AssetManager;

  private assetChangeSource: Subject<AssetChangeEvent> = new Subject<AssetChangeEvent>();
  private mapChangedSource: Subject<HelpContextMapEvent> = new Subject<HelpContextMapEvent>();
  public assetChange$ = this.assetChangeSource.asObservable();
  public mapChanged$ = this.mapChangedSource.asObservable();

  constructor() {
    this.selectedAvailableAsset = new AssetManager('0000', null);
  }

  public goToAssetEditor(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat) {
  }

  public returnAssetEditor() {
  }

  public getReturnAssetEditorText(): string {
    return '';
  }

  public uploadFile(helpAssetFormat: HelpAssetFormat, fileType: string) {
  }

  public goToContentUpload() {
  }

  public getReturnFromUploadText(): string {
    return '';
  }

  public returnFromUpload() {
  }

  public onContextMapVersionChanged(map: HelpContextMap) {
  }

  public onSelectedStateChanged(state: string) {
  }

  public onAvailableSelectionChanged(assetMgr: AssetManager) {
  }

  public onMappedSelectionChanged(assetFormat: HelpAssetFormat) {
  }

  public setMapOptionParameters(devVerExists: boolean, pubVer: HelpContextMap) {
  }

  public setMapVer(map: HelpContextMap) {
  }


  //
  // Button actions
  //

  public canAddNewContent(): boolean {
    return true;
  }

  public canCreateNewMapVersion(): boolean {
    return true;
  }

  public onNewMapCreated(helpContextMap: HelpContextMap) {
  }

  public viewEditContentMetaData(mappedItem: boolean) {
  }


  public viewContent(mappedItem: boolean) {
  }

  public getAppAreas(): string[] {
    return [];
  }

  public onContextMapEvent(eventType: number, conextMap: HelpContextMap, assetMgr?: AssetManager) {
  }

  public updateMapStatus(map: HelpContextMap, newStatus: string): Observable<HelpContextMap> {
    return of();
  }

}
