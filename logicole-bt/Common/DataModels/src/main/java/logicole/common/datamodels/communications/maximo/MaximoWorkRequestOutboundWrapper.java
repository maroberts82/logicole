package logicole.common.datamodels.communications.maximo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.workorder.WorkOrder;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MaximoWorkRequestOutboundWrapper {
    public WorkOrder workOrder;
    public ImageData imageData;
    public MaximoWorkRequest maximoWorkRequest;
    public CommunicationsMaximoResponse maximoResponse;
}
