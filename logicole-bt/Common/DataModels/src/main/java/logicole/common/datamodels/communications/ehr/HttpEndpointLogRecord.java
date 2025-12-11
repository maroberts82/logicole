package logicole.common.datamodels.communications.ehr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class HttpEndpointLogRecord extends PersistedEntity {

    @LcJsonFormatDate
    public Date actionDate;
    public String requestUrl;
    public String pkiDn;
    public Integer requestSize;
    public String request;
    public Integer responseSize;
    public String response;
    public Integer httpResponseCode;
    public String errorMessage;
}
