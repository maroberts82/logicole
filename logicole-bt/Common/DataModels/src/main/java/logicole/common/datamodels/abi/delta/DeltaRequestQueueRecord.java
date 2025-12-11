package logicole.common.datamodels.abi.delta;

import com.fasterxml.jackson.annotation.JsonFormat;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.constants.DateAndTime;

import java.util.Date;

public class DeltaRequestQueueRecord extends PersistedEntity {
    public String id;
    public String requestId;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.DATE_TIME_PATTERN)
    public Date requestDate;
    public String requestType;
    public String deltaRecordId;
    public String status;
    public String notes;
}
