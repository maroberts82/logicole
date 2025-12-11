package logicole.common.datamodels.communications.ehr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EhrRequestQueueRecord extends PersistedEntity {
    public String requestId;
    @LcJsonFormatDate
    public Date requestDate;
    public String requestType;
    public String status;
    public String notes;
    public List<String> argumentList;
}
