package logicole.common.datamodels.abi.staging;

import com.fasterxml.jackson.annotation.JsonFormat;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.constants.DateAndTime;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class StagingRequestQueueRecord extends PersistedEntity {
    public String requestId;
    public String parentRequestId;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.DATE_TIME_PATTERN)
    public Date requestDate;
    public String requestType;
    public List<String> argumentList;
    public String status;
    public String notes;

    public StagingRequestQueueRecord() {

        this.argumentList = new ArrayList<>();
        this.parentRequestId = null;
    }

    public StagingRequestQueueRecord(String parentRequestId) {
        this();
        this.parentRequestId = parentRequestId;
    }
}
