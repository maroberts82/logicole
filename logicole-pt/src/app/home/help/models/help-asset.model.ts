import {Metadata} from '../../../models/metadata.model';
import {HelpContentStatus} from './help-content-status.enum';

export class HelpAsset {
  public id: string;
  public assetId: string;
  public release: string;
  public name: string;
  public description: string;
  public primaryType: string;
  public appArea: string;
  public status: string;
  public ticket: string;
  public lastModifiedBy: string;
  public appliesToOrgIds: string[];
  public appliesToRoleIds: string[];
  public _metadata: Metadata;

  constructor(obj?: any) {
    this.id = obj && obj.id || null;
    this.assetId = obj && obj.assetId || null;
    this.release = obj && obj.release || null;
    this.name = obj && obj.name || null;
    this.description = obj && obj.description || null;
    this.primaryType = obj && obj.primaryType || null;
    this.appArea = obj && obj.appArea || null;
    this.status = obj && obj.status || HelpContentStatus.DEVELOPMENT;
    this.ticket = obj && obj.ticket || null;
    this.lastModifiedBy = obj && obj.lastModifiedBy || null;
    this.appliesToOrgIds = obj && obj.appliesToOrgIds || [];
    this.appliesToRoleIds = obj && obj.appliesToRoleIds || [];
    this._metadata = new Metadata((obj) ? obj._metadata : null);
  }

}
