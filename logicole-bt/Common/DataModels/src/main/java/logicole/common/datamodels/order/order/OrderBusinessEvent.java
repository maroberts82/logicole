package logicole.common.datamodels.order.order;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.purchasecard.PurchaseCardRef;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.order.cart.DemandCodeRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class OrderBusinessEvent {
    @LcJsonFormatDate
    public Date createdDate;
    public String documentNumber;
    public String leadDocumentNumber;
    public String externalDocumentNumber;
    public String financeDocumentNumber;
    public String longItemDescription;
    public Integer quantity;
    public String packageUnit;
    public MonetaryValue price;
    public String sellerName;
    public String sellerType;
    public String callNumber;
    public String ecatCallNumber;
    public String contractNumber;
    public String fundCode;
    public String refundCode;
    public DemandCodeRef demandCodeRef;
    public String shipmentStatusCode;
    public FundingNodeRef fundingNodeRef;
    public PurchaseCardRef purchaseCardRef;
    public String customerIdentifier;
    public String stratificationType;
    public String stratificationState;
    public String legacyTransactionCode;
    public String mmacCode;
    public String businessEventDisplayText;
}


