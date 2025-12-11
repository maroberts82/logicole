package logicole.common.datamodels.communications.ordering;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.EntityGlobalLocationNumber;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderObject {
    public String dataElementSeparator;
    public String componentElementSeparator;
    public String segmentTerminator;
    public String docType;
    public String systemId;
    public Boolean isBsm;
    public Boolean isNora;
    public Boolean isSap;
    public String milSvcId;
    public String senderTypeId;
    public String senderId;
    public String partnerTypeId;
    public String partnerId;
    public Integer controlNumber;
    public String testIndicator;
    public String senderAppId;
    public String partnerAppId;
    public String transactionPurposeCode;
    public String documentIdentifierCode;
    public String contractNumber;
    public String callNumber;
    public Date transactionDate;
    public String primeVendorCreditIndicator;
    public String holdingIndicator;
    public Date requiredDeliveryDate;
    public String customerOrgId;
    public String lcViewNodeId;
    public String deliveryMethodTypeCode;
    public String projectCode;
    public String fundCode;
    public String purchaseCardNumber;
    public String signalCode;
    public String dfasDocumentNumber;
    public String supplementaryAddress;
    public String deaNumber;
    public String sourceOfSupplyCode;
    public String customerRoutingIdentifierCode;
    public EntityGlobalLocationNumber sellerEntity;
    public EntityGlobalLocationNumber buyerEntity;
    public String expenseCenter;

    public List<OrderLineItem> orderLineItems = new ArrayList<>();
}
