import {Constants} from './constants.model';
import {Metadata} from '../../../models/metadata.model';
import {HelpContentStatus} from './help-content-status.enum';
import {FileInfo} from './file-info.model';

export class HelpAssetFormat {
  public id: string;
  public assetId: string;
  public release: string;
  public formatType: string;
  public printHandling: string;
  public status: string;
  public show: boolean;
  public isOnOffMarker: boolean;
  public ticket: string;
  public lastModifiedBy: string;
  public fileManagers: FileInfo[] = [];
  public _metadata: Metadata;

  constructor(obj?: any) {
    this.id = obj && obj.id || null;
    this.assetId = obj && obj.assetId || null;
    this.release = obj && obj.release || null;
    this.formatType = obj && obj.formatType || null;
    this.printHandling = obj && obj.printHandling || Constants.PRINT_NONE;
    this.status = obj && obj.status || HelpContentStatus.DEVELOPMENT;
    this.show = (obj) ? !!obj.show : true;
    this.isOnOffMarker = (obj) ? !!obj.isOnOffMarker : false;
    this.ticket = obj && obj.ticket || null;
    this.lastModifiedBy = obj && obj.lastModifiedBy || null;
    this.fileManagers = (obj) ? obj.fileManagers : [];
    this._metadata = new Metadata((obj) ? obj._metadata : null);
  }

}
