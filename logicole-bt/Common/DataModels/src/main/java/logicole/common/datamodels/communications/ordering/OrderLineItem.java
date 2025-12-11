package logicole.common.datamodels.communications.ordering;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderLineItem {
    public Integer controlLineItemNumber;
    public Integer dueInQuantity;
    public String unitOfPurchaseCode;
    public BigDecimal unitOfPurchasePrice;
    public String unitOfPurchaseText;
    public String typeItemId;
    public String vendorItemNumber;
    public String contractTypeCode;
    public String shortItemDescription;
    public Integer packQuantity;
    public Integer baseUnitOfMeasureQuantity;
    public String baseUnitOfMeasureCode;
    public String dapaNumber;
    public String documentNumber;
    public String itemId;
    public String adviceCode;
    public String signalCodeDetail;
    public String demandCode;
    public String documentIdentifierCodeDetail;
    public String projectCodeDetail;
    public String priorityCode;
    public String distributionCode;
    public String cognizanceCode;
    public String mediaStatusCode;
    public String supplementalAddress;
    public String routingIdentifierCode;
    public String fundCodeDetail;
    public String callNumberEcat;
    public String nsnEcat;
    public Date requiredDeliveryDate;
    public Date transactionDateEcat;
    public String ndcEcat;
    public String productItemNumEcat;
    public String manufacturerPartNumEcat;
    public String shortDescriptionEcat;
    public String requestorEcat;
    public String yrzExceptionData;

    // Specific to 869ACF transactions
    public String longItemDescription;
    public String vendorId;

    // A0A XML
    public String expenseCenter;
}
