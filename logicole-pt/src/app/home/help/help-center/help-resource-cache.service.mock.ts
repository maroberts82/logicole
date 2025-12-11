import { Injectable } from '@angular/core';
import {Observable, of} from 'rxjs';
import {HelpAssetFormat} from '../models/help-asset-format.model';
import {AssetManager} from '../models/asset-manager';

@Injectable({
  providedIn: 'root'
})
export class HelpResourceCacheServiceMock {

  constructor() { }

  public getFileContentsBase64(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileType: string, fileName?: string): Observable<any> {
    return of();
  }

  public getFileContents(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileType: string, fileName?: string): Observable<any> {
    return of();
  }
}
