package logicole.common.datamodels.finance.datamigration;

import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;

public class FundingNodeChildMigrationWrapper {
    public FundingNodeChild child;
    public FundingNode parent; // microservice use only
    public String migrationKey;
}
