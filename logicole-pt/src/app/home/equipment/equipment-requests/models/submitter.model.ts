import {OrganizationRef} from '../../../../models/organization-ref.model';

export class Submitter {
  public email: string;
  public userId: string;
  public firstName: string;
  public lastName: string;
  public phoneNumber: string;
  public dodaac: string;
  public serviceCode: string;
  public regionCode: string;
  public nodeRef: OrganizationRef;

  constructor(obj?: any) {
    this.email = obj && obj.email || '';
    this.nodeRef = obj && obj.nodeRef || null;
    this.userId = obj && obj.userId || '';
    this.firstName = obj && obj.firstName || '';
    this.lastName = obj && obj.lastName || '';
    this.phoneNumber = obj && obj.phoneNumber || '';
    this.dodaac = obj && obj.dodaac || '';
    this.serviceCode = obj && obj.serviceCode || '';
    this.regionCode = obj && obj.regionCode || '';
  }
}
