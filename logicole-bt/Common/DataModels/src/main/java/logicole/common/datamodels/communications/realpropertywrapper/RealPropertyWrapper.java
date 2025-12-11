package logicole.common.datamodels.communications.realpropertywrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RealPropertyWrapper {
    public String dodaac;
    public String requestId;
    public ERealPropertyType type;
    public ERealPropertyAction action;
    public String payload;
    public String imageDataId;
    public String translationProcessCodeId;
    public String transmitProcessCodeId;
}