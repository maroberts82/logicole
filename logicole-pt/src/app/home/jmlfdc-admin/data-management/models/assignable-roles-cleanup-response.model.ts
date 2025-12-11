import {PhoneNumber} from '@lc-app-models';

export class AssignableRolesCleanupResponse {
  public id: string;
  public profileName: string;
  public expirationDate: Date;
  public firstName: string;
  public lastName: string;
  public email: string;
  public phoneNumbers: PhoneNumber[] = [];
  public pkiDn: string;
  public removedAssignableRoles: string[] = [];
  public addedAssignableRoles: string[] = [];
  public reasonList: string[] = [];

  constructor(obj?: AssignableRolesCleanupResponse) {
    this.id = obj && obj.id || '';
    this.profileName = obj && obj.profileName || '';
    this.expirationDate = obj && obj.expirationDate || null;
    this.firstName = obj && obj.firstName || '';
    this.lastName = obj && obj.lastName || '';
    this.email = obj && obj.email || '';
    this.phoneNumbers = obj && obj.phoneNumbers || null;
    this.pkiDn = obj && obj.pkiDn || '';
    this.removedAssignableRoles = obj && obj.removedAssignableRoles || null;
    this.addedAssignableRoles = obj && obj.addedAssignableRoles || null;
    this.reasonList = obj && obj.reasonList || null;
  }
}
