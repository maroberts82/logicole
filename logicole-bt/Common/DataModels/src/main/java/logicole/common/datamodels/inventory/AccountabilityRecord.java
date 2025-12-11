package logicole.common.datamodels.inventory;

import logicole.common.datamodels.organization.OrganizationRef;

import java.util.Date;

public class AccountabilityRecord {
    public String inventoryRecordId;
    public String storageRecordId;
    public String fromItemLocationId;
    public StratificationRef fromStratificationRef;
    public String lotNumber;
    public Date expirationDate;
    public Date manufacturerDate;
    public String gainTypeId;
    public String lossTypeId;
    public Integer quantity;
    public String externalDocument;
    public String comments;
    public Boolean transportRequired = false;
    public OrganizationRef returnCustomerNodeRef;
    public String destructMethodId;
    public StratificationRef transferToStratificationRef;
    public String transferToStorageAreaId;
    public String transferToLocationId;
    public Boolean issueCustomerCredit;
    public Boolean reduceCustomerDemand;
    public Boolean updateCustomerLocationBalance;
    public String customerReturnReason;
    public Integer issueQuantity;
    public Boolean recordDemand;
    public Boolean freeIssue;
    public String  issuingCustomerDocNum;
    public String  receivingCustomerDocNum;
}
