import {OrganizationRef} from '@lc-app-models';
import {FinancialSystemRef} from './financial-system-ref.model';

export class BudgetLineItem{
  public id: any;
  public code: string;
  public description: string;
  public allotmentCode: string;
  public financialSystemRef: FinancialSystemRef;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.code = obj && obj.code;
    this.description = obj && obj.description;
    this.allotmentCode = obj && obj.allotmentCode;
    this.financialSystemRef = obj && obj.financialSystemRef;
    this.managedByNodeRef = (obj && obj.managedByNodeRef) ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef();
  }
}
