package logicole.servers.communications.business.translation.datamodel.inbound;

import logicole.servers.communications.business.translation.datamodel.BaseInboundObject;

import java.util.Date;

public class BasePurchaseOrderInformation extends BaseInboundObject {
    public String itemIdVendorNumber;
    public String unitOfIssue;
    public String contractNumber;
    public String callNumber;
    public String contractLineItemNumber;
    public String typeItemId;
    public String typeItemIdOriginalValue;
    public String poCreationDateString;
    public Date poCreationDate;
    public String callOrderDateString;
    public Date callOrderDate;
    public String transactionTypeCode;
    public String customerReferenceNumber;
    public String locationAssignmentControlNumber;
    public String projectCode;
    public String fundCode;
    public String transactionReferenceNumber;
    public String creditCard;
    public String billToDodaac;
    public String shipToDodaac;
}
