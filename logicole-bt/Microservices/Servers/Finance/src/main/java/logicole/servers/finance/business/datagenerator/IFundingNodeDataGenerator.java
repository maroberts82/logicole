package logicole.servers.finance.business.datagenerator;

import logicole.common.datamodels.finance.FundingNodeChild;

public interface IFundingNodeDataGenerator {

    String generateChildName(FundingNodeChild child);
}
