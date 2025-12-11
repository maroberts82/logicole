import {CommodityCodeRef} from '../../catalog/models/commodity-code-ref.model';
import {FundingNodeRef} from '../../finance/models/funding-node-ref.model';

export class RealPropertyFunding {
  public projectFundingNodeRef: FundingNodeRef;
  public expenseFundingNodeRef: FundingNodeRef;
  public commodityCodeRef: CommodityCodeRef;

  constructor(obj?: any) {
    this.projectFundingNodeRef = obj && obj.projectFundingNodeRef ? new FundingNodeRef(obj.projectFundingNodeRef) : null;
    this.expenseFundingNodeRef = obj && obj.expenseFundingNodeRef ? new FundingNodeRef(obj.expenseFundingNodeRef) : null;
    this.commodityCodeRef = obj && obj.commodityCodeRef ? new CommodityCodeRef(obj.commodityCodeRef) : null;
  }
}
