import {OrganizationRef} from '@lc-app-models';

export class ForeignCurrency {
  public id: string;
  public code: string;
  public name: string;
  public nmrcCode: string;
  public countryName: string;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.code = obj && obj.code;
    this.name = obj && obj.name;
    this.nmrcCode = obj && obj.nmrcCode;
    this.countryName = obj && obj.countryName;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
  }


}
