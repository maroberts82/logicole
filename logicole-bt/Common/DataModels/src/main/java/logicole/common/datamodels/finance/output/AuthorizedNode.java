package logicole.common.datamodels.finance.output;

import logicole.common.datamodels.finance.*;
import logicole.common.datamodels.finance.referencedata.FundingCategory;

import java.util.List;

public class AuthorizedNode {
    public FundingNodeRef fundingNodeRef;
    public ProcessingBalance processingBalance;
    public List<FundingCategory> validFundingCategories;

}
