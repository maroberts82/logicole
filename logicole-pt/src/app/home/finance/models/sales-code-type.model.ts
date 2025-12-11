import {OrganizationRef} from '@lc-app-models';

export class SalesCodeType {
  public id: string;
  public code: string;
  public description: string;
  public treasuryDepartmentCode: string;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.code = obj && obj.code;
    this.description = obj && obj.description;
    this.treasuryDepartmentCode = obj && obj.treasuryDepartmentCode;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
  }

}
