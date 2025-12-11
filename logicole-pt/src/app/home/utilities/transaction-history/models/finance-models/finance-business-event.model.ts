import {FundingNodeRef} from '../../../../finance/models/funding-node-ref.model';
import {Balances} from '../../../../finance/models/balances.model';
import {FinanceDecision} from './finance-decision.model';
import {FinanceItem} from './finance-item.model';

export class FinanceBusinessEvent {
  public financeItem: FinanceItem;
  public projectCenterRef: FundingNodeRef;
  public expenseCenterRef: FundingNodeRef;
  public balanceUpdates: Balances;
  public decision: FinanceDecision;

  public workRequirementNumber: string;
  public projectNumber: string;
  public contractNumber: string;
  public projectContractType: string;
  public description: string;
  public fmOrgCode: string;
  public fmOrgName: string;
  public fundCode: string;

  public amount: number;
  public quantity: number;
  public total: number;
  public beforeTarget: number;
  public afterTarget: number;

  constructor(obj?: FinanceBusinessEvent) {
    this.financeItem = obj && obj.financeItem || new FinanceItem();
    this.projectCenterRef = obj && obj.projectCenterRef || new FundingNodeRef();
    this.expenseCenterRef = obj && obj.expenseCenterRef || new FundingNodeRef();
    this.decision = obj && obj.decision || new FinanceDecision();
    this.balanceUpdates = obj && obj.balanceUpdates || new Balances();

    this.description =  obj && obj.description || '';
    this.workRequirementNumber =  obj && obj.workRequirementNumber || '';
    this.projectNumber =  obj && obj.projectNumber || '';
    this.contractNumber =  obj && obj.contractNumber || '';
    this.projectContractType =  obj && obj.projectContractType || '';
    this.fmOrgCode =  obj && obj.fmOrgCode || '';
    this.fmOrgName =  obj && obj.fmOrgName || '';
    this.fundCode =  obj && obj.fundCode || '';

    this.amount =  obj && obj.amount;
    this.quantity =  obj && obj.quantity;
    this.total =  obj && obj.total;
    this.beforeTarget =  obj && obj.beforeTarget;
    this.afterTarget =  obj && obj.afterTarget;
  }
}
