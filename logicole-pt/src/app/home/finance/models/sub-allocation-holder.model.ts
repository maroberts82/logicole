import {FinancialSystemRef} from './financial-system-ref.model';
import {OrganizationRef} from '@lc-app-models';

export class SubAllocationHolder {

  public id: string;
  public code: string;
  public description: string;
  public limitCode: string;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.code = obj && obj.code;
    this.description = obj && obj.description;
    this.limitCode = obj && obj.limitCode;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
  }
}
