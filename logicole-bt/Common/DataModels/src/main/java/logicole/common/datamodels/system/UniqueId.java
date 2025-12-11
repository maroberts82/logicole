package logicole.common.datamodels.system;

import logicole.common.datamodels.PersistedEntity;

public class UniqueId extends PersistedEntity {

    public Integer fundingNodeId = 0;
    public String name = "CommonUniqueId";
    public int refHash;

    public Integer getFundingNodeId() {
        return this.fundingNodeId;
    }

}
