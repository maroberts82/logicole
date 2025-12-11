package logicole.common.datamodels.abi.staging;

import logicole.common.datamodels.PersistedEntity;

public class AbiCatalogStatistics extends PersistedEntity {
    public Long incompleteCount;
    public Long mergingCount;
    public Long pendingApprovalCount;
    public Long approvedCount;
    public Long publishedCount;

    public Long stagingRecordCount;
    public Long inUseCount;
    public Long mergedRecordsCount;
}
