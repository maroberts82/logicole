package logicole.servers.communications.business.translation.datamodel.inbound;

import logicole.servers.communications.business.translation.datamodel.BaseInboundObject;

public class MaterialObligationValidationEDI517M extends BaseInboundObject {
    public String routingIdentifierCode;
    public String mediaStatusCode;
    public String itemIdVendorNumber;
    public String unitOfSale;
    public String quantity;
    public String documentNumber;
    public String suffixCode;
    public String supplementalAddress;
    public String signalCode;
    public String fundCode;
    public String distributionCode;
    public String projectCode;
    public String priorityCode;
    public String cutoffDate;               // in dmlss this is refered to as create date
    public String statusCode;
    public String estimatedDeliveryDate;    // in dmlss this is refered to as estimated ship date
    public String respondByDate;            // in dmlss this is refered to as estimated delivery date
}
