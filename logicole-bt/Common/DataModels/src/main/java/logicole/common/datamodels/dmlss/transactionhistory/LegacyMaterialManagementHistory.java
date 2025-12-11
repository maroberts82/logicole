package logicole.common.datamodels.dmlss.transactionhistory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LegacyMaterialManagementHistory {
    public String callNumber;
    public String contractLineItemNumber;
    public String contractNumber;
    public String localContractNum;
    public String dfasBlockNumber;
    public String dfasDocumentNumber;
    public String documentNumber;
    public String dodaac;
    public String ecatCallNumber;
    public String fiscalYear;
    public String fundCenter;
    public String fundCode;
    public String itemDescription;
    public String itemId;
    public String linkedDuein;
    public Integer quantity;
    public String refundCode;
    public String reverseTransaction;
    public Integer reversedQuantity;
    public String sloa;
    public String sourceOfSupplyCode;
    public String sourceOfSupplyTypeCode;
    public String stratStateCode;
    public String stratTypeCode;
    public String supplierName;
    public MonetaryValue total;
    public String transactionCode;
    public String transactionCodeDescription;
    public String unitOfPurchaseCode;
    public MonetaryValue unitOfPurchasePrice;
    public String userId;

    @LcJsonFormatDate
    public Date bsmTransDate;

    @LcJsonFormatDate
    public Date occurredDate;
}
