import {PhoneNumber} from '@lc-app-models';

export class BusinessContactSearch {
  public id: string;
  public name: string;
  public division: string;
  public types: Array<string>;
  public contactName: string;
  public address: string;
  public phoneNumber: PhoneNumber;
  public managedBy: string;
  public skill: string;
  public defaultLaborRate: number;
  public isActive: boolean;
  public status: string;
  public numberOfPersonnel: number;
  public allTypes: string;
  public allContactNames: Array<string>;
  public allContactPhoneNumbers: Array<string>;
  public allContactDivisions: Array<string>;

// PT only
  public isRecordActiveFormatted: string = '';
  public allContactDivisionsUpperCase: Array<string>;

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.name = obj && obj.name || '';
    this.division = obj && obj.division || '';
    this.types = obj && obj.types || [];
    this.contactName = obj && obj.contactName || '';
    this.address = obj && obj.address || '';
    this.phoneNumber = (obj && obj.phoneNumber) ? new PhoneNumber(obj.phoneNumber) : new PhoneNumber();
    this.managedBy = obj && obj.managedBy || '';
    this.skill = obj && obj.skill || '';
    this.defaultLaborRate = obj && obj.defaultLaborRate || null;
    this.isActive = obj && obj.isActive || false;
    this.status = obj && obj.status || '';
    this.numberOfPersonnel = obj && obj.numberOfPersonnel || 0;
    this.allContactNames = obj && obj.allContactNames || [];
    this.allContactPhoneNumbers = obj && obj.allContactPhoneNumbers || [];
    this.allContactDivisions = obj && obj.allContactDivisions || [];
    this.allContactDivisionsUpperCase = obj && obj.allContactDivisions.map(division => division && division.toUpperCase()) || [];
  }
}
