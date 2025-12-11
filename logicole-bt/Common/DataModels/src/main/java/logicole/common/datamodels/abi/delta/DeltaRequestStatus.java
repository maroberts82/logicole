package logicole.common.datamodels.abi.delta;

import com.fasterxml.jackson.annotation.JsonFormat;
import logicole.common.general.constants.DateAndTime;

import java.util.Date;

public class DeltaRequestStatus {
    public String deltaRequestId;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.DATE_TIME_PATTERN)
    public Date requestDate;
    public int recordCount;

    public int queuedCount;
    public int processingCount;
    public int postProcessingCompleteCount;
    public int postProcessingErrorCount;
    public int movedCount;
    public int notMovedCount;
    public int alreadyExistsCount;
    public int errorCount;
    public long logRecordCount;

    public DeltaRequestStatus() {
        deltaRequestId = null;
        requestDate = null;
        recordCount = 0;
        queuedCount = 0;
        processingCount = 0;
        movedCount = 0;
        notMovedCount = 0;
        alreadyExistsCount = 0;
        errorCount = 0;
        postProcessingCompleteCount = 0;
        postProcessingErrorCount = 0;
        logRecordCount = 0L;
    }
}
