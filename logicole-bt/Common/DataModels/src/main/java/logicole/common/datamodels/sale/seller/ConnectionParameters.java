package logicole.common.datamodels.sale.seller;

import logicole.common.datamodels.general.Contact;

import java.util.ArrayList;
import java.util.List;

public class ConnectionParameters {
    public String partnerId;
    public String partnerTypeId;
    public String partnerDescription;
    public String partnerAppId;
    public String partnerCode;
    public String connectionProtocol;
    public String connectionLogin;
    public String connectionPassword;
    public String dataElementSeparator;
    public String componentElementSeparator;
    public String segmentTerminator;
    public List<ConnectionType> connectionTypes = new ArrayList<>();
    public List<ExternalConnection> externalConnections = new ArrayList<>();
}
