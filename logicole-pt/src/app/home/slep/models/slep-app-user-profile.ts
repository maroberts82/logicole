import {Metadata} from '../../../models/metadata.model';

export class SlepAppUserProfile {
  public createdBy: string;
  public createdByID: string;
  public _metadata: Metadata;
  public email: string;
  public firstName: string;
  public id: string;
  public lastLoginDate: number;
  public lastName: string;
  public phoneNumber: string;
  public reasonForAccess: string;
  public slepRoleId: string;
  public slepRoleName: string;

  constructor(obj?: SlepAppUserProfile) {
    this.createdBy = obj && obj.createdBy || null;
    this.createdByID = obj && obj.createdByID || null;
    this._metadata = obj && obj._metadata || new Metadata();
    this.email = obj && obj.email || null;
    this.firstName = obj && obj.firstName || null;
    this.id = obj && obj.id || null;
    this.lastLoginDate = obj && obj.lastLoginDate || null;
    this.lastName = obj && obj.lastName || null;
    this.phoneNumber = obj && obj.phoneNumber || null;
    this.reasonForAccess = obj && obj.reasonForAccess || null;
    this.slepRoleId = obj && obj.slepRoleId || null;
    this.slepRoleName = obj && obj.slepRoleName || null;
  }
}
