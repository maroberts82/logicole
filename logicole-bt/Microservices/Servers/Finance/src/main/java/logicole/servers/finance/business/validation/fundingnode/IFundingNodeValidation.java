package logicole.servers.finance.business.validation.fundingnode;

import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;

import java.util.List;

public interface IFundingNodeValidation {

    List<String> validate(FundingNode fundingNode, String parentId);

    List<String> validate(FundingNodeChild fundingNodeChild, String parentId);
}
