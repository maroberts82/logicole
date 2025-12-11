package logicole.common.datamodels.communications.ehr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EhrTaskHistoryRecord extends PersistedEntity {
    public String category;
    public String requestId;
    public String logLevel;
    @LcJsonFormatDate
    public Date entryDate;
    public String message;
    public String userPkiDn;
    public String exceptionText;
}