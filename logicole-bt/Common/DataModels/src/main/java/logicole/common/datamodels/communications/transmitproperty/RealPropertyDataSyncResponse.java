package logicole.common.datamodels.communications.transmitproperty;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyAction;
import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyType;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RealPropertyDataSyncResponse extends BaseDmlssRestResponse {
    public String requestId;
    public ERealPropertyType type;
    public ERealPropertyAction action;
    public String realPropertyObjectId;
}