package logicole.common.datamodels.finance.fundingsource;

import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.organization.OrganizationRef;

import java.util.List;

public class FundingSourceWrapper {
    public FundingSource fundingSource;
    public List<FundingNodeRef> relatedExpenseCenters;
    public OrganizationRef buyer;
}
