package logicole.common.datamodels.communications.ehr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WebServiceClientLogRecord extends PersistedEntity {
    @LcJsonFormatDate
    public Date actionDate;
    public String webServiceUrl;
    public String destinationSiteOrgId;
    public String requestHeaders;
    public String requestBody;
    public String responseHeaders;
    public String responseBody;
    public Integer responseCode;
    public String reasonPhrase;
    public String protocolVersion;
    public String errorMessage;
}
