import {OrganizationRef} from '@lc-app-models';

export class TreasuryDepartment {
  public id: any;
  public code: string;
  public description: string;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.code = obj && obj.code;
    this.description = obj && obj.description;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
  }


}
