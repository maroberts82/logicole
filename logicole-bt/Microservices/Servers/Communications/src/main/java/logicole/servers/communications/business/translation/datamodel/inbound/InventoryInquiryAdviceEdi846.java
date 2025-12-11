package logicole.servers.communications.business.translation.datamodel.inbound;

import logicole.servers.communications.business.translation.datamodel.BaseInboundObject;

public class InventoryInquiryAdviceEdi846 extends BaseInboundObject {
    public String routingIdentifierCode;
    public String mediaStatusCode;
    public String itemIdVendorNumber;
    public String unitOfSale;
    public String quantity;
    public String controlNumber;
    public String startDate;
    public String endDate;
    public String conditionCode;
    public String typePhysicalInventoryCode;
}
