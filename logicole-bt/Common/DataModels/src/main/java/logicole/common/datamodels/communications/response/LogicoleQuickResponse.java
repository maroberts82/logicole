package logicole.common.datamodels.communications.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LogicoleQuickResponse {
    public String controlNumber;
    public String translationResult;
    public String statusDetails;
    public String logicoleIdentifier;
}
