import {PhoneNumber} from '@lc-app-models';

export class BusinessPersonnelSearch {
  public personnelId: string;
  public firstName: string;
  public lastName: string;
  public title: string;
  public dutyTitle: string;
  public rankGrade: string;
  public addressTitle: string;
  public address: string;
  public addressLine1: string;
  public addressLine2: string;
  public city: string;
  public state: string;
  public zip: string;
  public country: string;
  public laborRate: number;
  public phoneNumbers: Array<PhoneNumber>;
  public email: string;
  public skill: string;
  public defaultLaborRate: number;

  constructor(obj?: any) {
    this.personnelId = obj && obj.personnelId || '';
    this.firstName = obj && obj.firstName || '';
    this.lastName = obj && obj.lastName || '';
    this.title = obj && obj.title || '';
    this.dutyTitle = obj && obj.dutyTitle || '';
    this.rankGrade = obj && obj.rankGrade || '';
    this.addressTitle = obj && obj.addressTitle || '';
    this.address = obj && obj.address || '';
    this.addressLine1 = obj && obj.addressLine1 || '';
    this.addressLine2 = obj && obj.addressLine2 || '';
    this.city = obj && obj.city || '';
    this.state = obj && obj.state || '';
    this.zip = obj && obj.zip || '';
    this.country = obj && obj.country || '';
    this.laborRate = obj && obj.laborRate || null;
    this.email = obj && obj.email || '';
    this.phoneNumbers = (obj && obj.phoneNumbers) ? obj.phoneNumbers.map(phoneNumber => new PhoneNumber(phoneNumber)) : [];
    this.skill = obj && obj.skill || '';
    this.defaultLaborRate = obj && obj.defaultLaborRate || '';

  }
}
