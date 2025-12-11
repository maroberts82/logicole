package logicole.common.datamodels.abi.item;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.constants.DateAndTime;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ItemTaskRequest extends PersistedEntity {
    @JsonIgnore
    public static final String STATUS_QUEUED = "Queued";
    @JsonIgnore
    public static final String STATUS_PROCESSING = "Processing";
    @JsonIgnore
    public static final String STATUS_COMPLETE = "Complete";
    @JsonIgnore
    public static final String STATUS_ERROR = "Error";

    public String requestName;
    public String pkiDn;
//    public String parentRequestId;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.DATE_TIME_PATTERN)
    public Date requestDate;
    public String requestType;
    public List<String> argumentList = new ArrayList<>();
    public String status;
    public List<ItemTaskRequestDetail> details = new ArrayList<>();

    public ItemTaskRequest() {
        this.requestDate = new Date();
        this.status = STATUS_QUEUED;
    }
}
