package logicole.common.datamodels.communications.httpincomingwrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class HttpIncomingWrapper {
    public String siteId;
    public String trackingId;
    public EInterfaceType interfaceType;
    public EInterfaceSystemType interfaceSystem;
    public String interfaceTransaction;
    public String payload;
    public Boolean forSap;
    public String nodeId;
}
