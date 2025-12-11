package logicole.common.datamodels.communications.transmitproperty;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DmlssAuthToken {
    public String accessToken;
    public String tokenType;
    public Integer expiresIn;
}