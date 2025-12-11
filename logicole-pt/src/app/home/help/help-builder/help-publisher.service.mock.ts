import {HelpAssetFormat} from '../models/help-asset-format.model';
import {HelpFileRefData} from '../models/help-file-ref-data.model';
import {Observable, of} from 'rxjs';
import {AssetManager} from '../models/asset-manager';

export class HelpPublisherServiceMock {

  constructor() { }


  public publishIfAllFilesPresent(assetMgr: AssetManager, helpAssetFormat: HelpAssetFormat, fileRefData: HelpFileRefData[]): Observable<HelpAssetFormat> {
    return of(null);
  }
}
