package logicole.common.datamodels.abi.delta;

public class DeltaQueueBuilder {

    public DeltaRequest deltaRequest;
    public DeltaRequestQueueRecord requestRecord;
    public DeltaStagingRecord deltaStagingRecord;


    public DeltaQueueBuilder() {
    }

    public DeltaQueueBuilder(DeltaRequest deltaRequest, DeltaRequestQueueRecord requestRecord, DeltaStagingRecord deltaStagingRecord) {
        this.deltaRequest = deltaRequest;
        this.requestRecord = requestRecord;
        this.deltaStagingRecord = deltaStagingRecord;
    }
}
