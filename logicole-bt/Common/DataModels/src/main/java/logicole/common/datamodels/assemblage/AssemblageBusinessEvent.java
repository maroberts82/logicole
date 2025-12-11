package logicole.common.datamodels.assemblage;

import logicole.common.datamodels.MonetaryValue;

import java.util.Date;

public class AssemblageBusinessEvent {
    public String legacyTransactionCode;
    public String transactionDescription;
    public String assemblageIdentifier;
    public String owningOrganization;
    public String customerItemIdentifier;
    public String enterpriseProductIdentifier;
    public String shortDescription;
    public String documentNumber;
    public Integer quantity;
    public String unitOfPurchaseCode;
    public MonetaryValue unitOfPurchasePrice;
    public String stratificationName;
    public String fundCenter;
    public String sourceOfSupplyCode;
    public String sourceOfSupplyType;
    public String userName;
    public Date updateDate;
    public boolean transactionReversed;
    public String reasonCode;
    public String reasonText;
}
