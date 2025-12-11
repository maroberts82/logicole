import {SlepSite} from './slep-site';

export class SlepUserProfile {
  public appUserProfileRefId: string;
  public customer: string;
  public dodaacs: Array<SlepSite>;
  public isActive: boolean;
  public updatedBy: string;
  public updatedDate: number;
  public comment?: string;

  constructor(obj?: SlepUserProfile) {
    this.appUserProfileRefId = obj && obj.appUserProfileRefId || null;
    this.customer = obj && obj.customer || null;
    this.dodaacs = obj && obj.dodaacs || null;
    this.isActive = obj && obj.isActive || false;
    this.updatedBy = obj && obj.updatedBy || null;
    this.updatedDate = obj && obj.updatedDate || null;
    this.comment = obj && obj.comment || null;
  }
}
