import {OrganizationRef} from '@lc-app-models';
import {FinancialSystemRef} from './financial-system-ref.model';
import {MainAccountTypeRef} from './main-account-type-ref.model';
import {FundCodeRef} from './fund-code-ref.model';
import {MainAccountRef} from './main-account-ref.model';
import {BillingServiceCodeRef} from './billing-service-code-ref.model';
import {SubAllocationHolderRef} from './sub-allocation-holder-ref.model';

export class MainAccountTemplate {
  public id: string;
  public mainAccountRef: MainAccountRef;
  public mainAccountTypeRef: MainAccountTypeRef;
  public financialSystemRef: FinancialSystemRef;
  public fundCodeRef: FundCodeRef;
  public billedServiceCodeRef: BillingServiceCodeRef[];
  public subAllocationHolderRef: SubAllocationHolderRef;
  public managedByNodeRef: OrganizationRef;
  public duration: number;
  public fiscalYear: string;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.mainAccountRef = obj && obj.mainAccountCodeRef;
    this.mainAccountTypeRef = obj && obj.mainAccountTypeRef;
    this.financialSystemRef = obj && obj.financialSystemRef;
    this.fundCodeRef = obj && obj.fundCodeRef;
    this.billedServiceCodeRef = obj && obj.billedServiceCodeRef;
    this.subAllocationHolderRef = obj && obj.subAllocationHolderRef;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
    this.duration = obj && obj.duration;
    this.fiscalYear = obj && obj.fiscalYear;
  }
}
