import {OrganizationRef} from '@lc-app-models';
import {MainAccountRef} from './main-account-ref.model';
import {FinancialSystemRef} from './financial-system-ref.model';

export class FundIdentification {
  public code: string;
  public description: string;
  public mainAccountRef: MainAccountRef;
  public financialSystemRef: FinancialSystemRef;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: any) {
    this.code = obj && obj.code;
    this.description = obj && obj.description;
    this.mainAccountRef = obj && obj.mainAccountRef;
    this.financialSystemRef = obj && obj.financialSystemRef;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
  }
}
