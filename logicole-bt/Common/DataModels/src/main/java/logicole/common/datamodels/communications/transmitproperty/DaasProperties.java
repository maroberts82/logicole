package logicole.common.datamodels.communications.transmitproperty;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DaasProperties {
    public Boolean interfaceEnabled;
    public String primaryIp;
    public String secondaryIp;
    public String urlPattern;
    public Boolean x12TestIndicator;
}
