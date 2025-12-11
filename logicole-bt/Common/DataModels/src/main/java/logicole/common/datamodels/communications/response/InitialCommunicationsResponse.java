package logicole.common.datamodels.communications.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InitialCommunicationsResponse {
    public String uniqueResponseId;
}
