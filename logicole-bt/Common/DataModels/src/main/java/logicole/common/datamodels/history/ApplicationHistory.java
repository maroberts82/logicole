package logicole.common.datamodels.history;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.general.EThreadType;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ApplicationHistory extends PersistedEntity {

    @LcJsonFormatDate
    public Date startDate;
    @LcJsonFormatDate
    public Date endDate;
    public Long duration;
    public Long threadId;
    public EThreadType threadType;
    public String application;
    public String actionName;
    public EActionType actionType;
    public List<String> inputParameters = new ArrayList<>();
    public String requestorId;
    public String requestorName;
    public String requestorPkiDn;
    public String correlationId;
    public EErrorType errorType;
    @LcJsonFormatDate
    public Date logTime;
    public String userMessage;

    public int level;
    public String exceptionText;
    public Object result;

    public enum EActionType {
        Start,
        Exception,
        Stop
    }
}