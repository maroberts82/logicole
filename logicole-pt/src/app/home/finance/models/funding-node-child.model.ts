import {FundingSourceRef} from './funding-source/funding-source-ref.model';
import {FundingCategory} from './funding-category.model';
import {FinancialSystemRef} from './financial-system-ref.model';
import {Balances} from './balances.model';
import {AuthorizedOrg} from './authorized-org.model';

export class FundingNodeChild {
  public id: string;
  public name: string;
  public description: string;
  public fundingNodeType: string;
  public fundingSourceRef: FundingSourceRef;
  public children: FundingNodeChild[] = [];
  public authorizedOrgs: AuthorizedOrg[] = [];
  public categories: FundingCategory[] = [];
  public financialSystemRef: FinancialSystemRef = new FinancialSystemRef();
  public target: number;
  public targetLevel: string;
  public status: string;
  public fiscalYear: string;
  public isEditable: boolean;
  public isDefault: boolean = false;
  public balances: Balances = new Balances();
  public usage: string[] = [];
  public retiredDate: Date;
  // transient
  public targetLevelText: string;
  public targetLevelWarning: string;

}
