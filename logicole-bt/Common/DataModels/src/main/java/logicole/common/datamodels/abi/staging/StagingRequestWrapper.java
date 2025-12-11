package logicole.common.datamodels.abi.staging;

public class StagingRequestWrapper {
    public StagingRequestQueueRecord requestRecord;
    public ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder;


    public StagingRequestWrapper() {}
    public StagingRequestWrapper(StagingRequestQueueRecord requestRecord, ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder){
        this.requestRecord = requestRecord;
        this.aBiManagerUploadFileBuilder = aBiManagerUploadFileBuilder;
    }
}
