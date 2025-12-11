import {FundingNodeRef} from './funding-node-ref.model';
import {FundingNode} from './funding-node.model';
import {FundingNodeChild} from './funding-node-child.model';

export class ProcessingBalance {
  public fundingNodeRef: FundingNodeRef;
  public childTargets: number;
  public childTargetsExcessUsage: number;
  public childNoTargetUsage: number;
  public totalUsage: number;
  public usableAvailableBalance: number;
  public consumptionRate: number;
  public exhaustionDate: Date;
  public fundingNode: FundingNode = new FundingNode();
  public children: ProcessingBalance[];
  public fundingNodeChild: FundingNodeChild = new FundingNodeChild();
  public availableBalance: number;
  public isNearExhaustion: boolean;

  constructor(input?: ProcessingBalance) {
    if (input != null) {
      this.fundingNodeRef = input.fundingNodeRef;
      this.childTargets = input.childTargets;
      this.childTargetsExcessUsage = input.childTargetsExcessUsage;
      this.childNoTargetUsage = input.childNoTargetUsage;
      this.totalUsage = input.totalUsage;
      this.usableAvailableBalance = input.usableAvailableBalance;
      this.consumptionRate = input.consumptionRate;
      this.exhaustionDate = input.exhaustionDate;
      this.fundingNode = input.fundingNode;
      this.children = input.children;
      this.fundingNodeChild = input.fundingNodeChild;
      this.isNearExhaustion = input.isNearExhaustion;
    }
  }

  public getExpenseCenterTotalTargets(): number {
    return this.fundingNode.children
      .map(fundingNodeChild => fundingNodeChild.target)
      .reduce( (accumulator, currentValue) => {
        return accumulator + currentValue;
      }, 0);
  }
}
