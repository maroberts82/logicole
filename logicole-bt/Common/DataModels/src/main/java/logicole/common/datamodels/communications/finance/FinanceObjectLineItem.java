package logicole.common.datamodels.communications.finance;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FinanceObjectLineItem {
    public BigDecimal totalPrice;
    public String customerReversalIndicator;
    public Date transactionDate;
    public String vendorItemNumber;
    public String longItemDescription;
    public String documentNumber;
    public String organizationId;
    public String contractNumber;
    public String longCallNumber;
    public String sourceOfSupplyTypeCode;
    public String transactionCode;
    public String elementOfResourceCode;
    public String expenseCenter;
    public String accountingRequirementsCode;
    public String financialCode;
    public String wrmCode;
    public String sourceOfSupplyCode;
    public String refundCode;
    public String suffixCode;
    public String stratTypeCode;
    public String projectCenter;
    public String adviceCode;
    public String commodityClassName;
    public String premiumTransportationCode;
    public String purchaseOrderNumber;
    public String amFundField;
    public BigDecimal oldUnitPrice;
    public Integer dueInQuantity;
    public String unitOfPurchaseCode;
}
