package logicole.servers.abi.business.staging.business;


import logicole.common.datamodels.abi.AbiTempData;

public class AbiStagingUpdateProductionChunk {
    public AbiTempData tempData;
    public String parentRequestId;
    public Integer startIndex;
    public Integer finalEndIndex;
    public Integer endIndex;
    public Integer chunkSize;
    public String inUseRecordListTempDataId;
    public Integer recordsUpdated;
    public Integer recordsSkipped;

    public AbiStagingUpdateProductionChunk() {
        parentRequestId = null;
        startIndex = 0;
        endIndex = 0;
        chunkSize = 3000;
        inUseRecordListTempDataId = null;
        recordsUpdated = 0;
        recordsSkipped = 0;
    }

    public AbiStagingUpdateProductionChunk(AbiTempData tempData, String parentRequestId,
                                           Integer startIndex,
                                           Integer finalEndIndex, Integer endIndex,
                                           Integer chunkSize, String inUseRecordListTempDataId) {
        this();
        this.tempData = new AbiTempData(tempData);
        this.parentRequestId = parentRequestId;
        this.startIndex = startIndex;
        this.finalEndIndex = finalEndIndex;
        this.endIndex = endIndex;
        this.chunkSize = chunkSize;
        this.inUseRecordListTempDataId = inUseRecordListTempDataId;
    }

    public AbiStagingUpdateProductionChunk(AbiStagingUpdateProductionChunk prevChunk, Integer startIndex, Integer endIndex) {
        this();
        this.tempData = new AbiTempData(prevChunk.tempData);
        this.parentRequestId = prevChunk.parentRequestId;
        this.startIndex = startIndex;
        this.finalEndIndex = prevChunk.finalEndIndex;
        this.endIndex = endIndex;
        this.chunkSize = prevChunk.chunkSize;
        this.inUseRecordListTempDataId = prevChunk.inUseRecordListTempDataId;
        this.recordsUpdated = prevChunk.recordsUpdated;
        this.recordsSkipped = prevChunk.recordsSkipped;
    }
}
