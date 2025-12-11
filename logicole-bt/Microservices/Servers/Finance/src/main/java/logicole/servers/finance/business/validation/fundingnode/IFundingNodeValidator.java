package logicole.servers.finance.business.validation.fundingnode;

import logicole.common.datamodels.finance.FundingNode;

public interface IFundingNodeValidator {
    void validate(FundingNode fundingNode);
}
