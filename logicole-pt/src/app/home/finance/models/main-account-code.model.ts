import {OrganizationRef} from '@lc-app-models';
import {MainAccountTypeRef} from './main-account-type-ref.model';

export class MainAccountCode {
  public id: any;
  public code: string;
  public description: string;
  public departmentRegularCode: string;
  public isFederal: boolean;
  public managedByNodeRef: OrganizationRef;
  public mainAccountTypeRef: MainAccountTypeRef;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.code = obj && obj.code;
    this.description = obj && obj.description;
    this.departmentRegularCode = obj && obj.departmentRegularCode;
    this.isFederal = obj && obj.isFederal;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
    this.mainAccountTypeRef = obj && obj.mainAccountTypeRef;
  }
}
