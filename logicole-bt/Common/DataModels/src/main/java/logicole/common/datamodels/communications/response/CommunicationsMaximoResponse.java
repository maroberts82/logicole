package logicole.common.datamodels.communications.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.maximo.MaximoWorkRequest;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CommunicationsMaximoResponse extends BaseCommunicationsResponse {
    public String workOrderId;
    public MaximoWorkRequest maximoWorkRequest;
    public String payload;
}
