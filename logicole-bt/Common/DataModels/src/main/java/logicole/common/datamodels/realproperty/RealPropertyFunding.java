package logicole.common.datamodels.realproperty;

import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.finance.FundingNodeRef;

public class RealPropertyFunding {
    public FundingNodeRef projectFundingNodeRef;
    public FundingNodeRef expenseFundingNodeRef;
    public CommodityCodeRef commodityCodeRef;
}
