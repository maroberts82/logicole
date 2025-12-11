import {FundingSourceRef} from './funding-source/funding-source-ref.model';
import {FundingCategory} from './funding-category.model';
import {FinancialSystemRef} from './financial-system-ref.model';
import {Balances} from './balances.model';
import {AuthorizedOrg} from './authorized-org.model';
import {FundingNodeChild} from './funding-node-child.model';

export class FundingNode {
  public id: string;
  public name: string;
  public description: string;
  public fundingNodeType: string;
  public fundingSourceRefs: FundingSourceRef[] = [];
  public children: FundingNodeChild[] = [];
  public authorizedOrgs: AuthorizedOrg[] = [];
  public categories: FundingCategory[] = [];
  public financialSystemRef: FinancialSystemRef = new FinancialSystemRef();
  public target: number = 0.0;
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


  constructor(obj?: FundingNodeChild) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
    this.description = obj && obj.description || null;
    this.fundingNodeType = obj && obj.fundingNodeType || null;
    if (obj && obj.fundingSourceRef) {
      this.fundingSourceRefs[0] = obj.fundingSourceRef;
    }
    this.children = obj && obj.children || null;
    this.authorizedOrgs = obj && obj.authorizedOrgs || null;
    this.categories = obj && obj.categories || null;
    this.financialSystemRef = obj && obj.financialSystemRef || null;
    this.target = obj && obj.target || 0.0;
    this.targetLevel = obj && obj.targetLevel || null;
    this.targetLevel = obj && obj.targetLevel || null;
    this.status = obj && obj.status || null;
    this.fiscalYear = obj && obj.fiscalYear || null;
    this.isEditable = obj && obj.isEditable || null;
    this.isDefault = obj && obj.isDefault || null;
    this.balances = obj && obj.balances || null;
    this.usage = obj && obj.usage || null;
    this.retiredDate = obj && obj.retiredDate || null;
    this.targetLevelText = obj && obj.targetLevelText || null;
    this.targetLevelWarning = obj && obj.targetLevelWarning || null;
  }
}
