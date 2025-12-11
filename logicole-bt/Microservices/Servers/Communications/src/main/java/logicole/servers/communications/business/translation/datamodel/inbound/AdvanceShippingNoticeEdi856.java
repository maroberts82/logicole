package logicole.servers.communications.business.translation.datamodel.inbound;

import logicole.servers.communications.business.translation.datamodel.BaseInboundObject;

public class AdvanceShippingNoticeEdi856 extends BaseInboundObject {
    public String routingIdentifierCode;
    public String mediaStatusCode;
    public String itemIdVendorNumber;
    public String unitOfIssue;
    public String quantity;
    public String documentNumber;
    public String suffixCode;
    public String supplementalAddress;
    public String fundCode;
    public String distributionCode;
    public String cognizanceCode;
    public String priorityCode;
    public String createdDate;
    public String statusCode;
    public String unitOfPurchasePrice;
    public String estimatedReleaseDate;
    public String tcnGbl;
    public String shipmentMode;
    public String contractNumber;
    public String callNumber;
    public String controlLineItemNumber;
    public String estimatedDeliveryDate;
    public String typeItemId;
    public String shipmentId;
    public String hlSequence;       // HL01
    public String hlParent;         // HL02  type=HL03
    public String shipToDodaac;
    // UID elements (WAWF 856)
    public String unitOfMeasure;
    public String unitPrice;
    public String uidType;
    public String enterpriseIdentifier;
    public String originalPartNumber;
    public String issuingAgencyCode;
    public String lotOrBatchNumber;
    public String originalManufacturerId;
    public String originalManufacturerCode;
    public String warrentyIndicator;
    public String uidSerialNumber;          //REF02
    public String uidNumber;                //REF03
    public String embeddedUii;              //REF04
    public String embeddedItemDescription;  //PID05
    public String recordTypeCode;           //HL03
    //RFID elements (WAWF 856)
    public String rfidNumber;
    public String rfidClin;
    public String rfidQuantity;
    //CTRL elements (WAWF 856)
    public String interchangeControlNumber;     // ISA13
    public String transactionSetControlNumber;  // ST02
}
