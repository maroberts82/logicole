package logicole.common.datamodels.abi.delta;

public final class DeltaRequestStatusType {
    public static final String QUEUED = "QUEUED";
    public static final String PROCESSING = "PROCESSING";
    public static final String POST_PROCESSING_COMPLETE = "POST_PROCESSING_COMPLETE";
    public static final String POST_PROCESSING_ERROR = "POST_PROCESSING_ERROR";
    public static final String COMPLETE_MOVED = "COMPLETE_MOVED";
    public static final String COMPLETE_NOT_MOVED = "COMPLETE_NOT_MOVED";
    public static final String COMPLETE_ALREADY_EXISTS = "COMPLETE_ALREADY_EXISTS";
    public static final String PROCESSING_ERROR = "PROCESSING_ERROR";
}
