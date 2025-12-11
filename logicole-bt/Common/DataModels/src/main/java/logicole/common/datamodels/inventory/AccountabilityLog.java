package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.general.annotations.LcJsonFormatDate;
import logicole.common.datamodels.PersistedEntity;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AccountabilityLog extends PersistedEntity {
    public String accountabilityType;
    public String accountabilityCode;
    public String description;
    public String reasonCode;
    public String inventoryRecordRefId;
    public String itemLocationId;
    public String storageRecordId;
    public Integer quantity;
    public String externalDocnum;
    public String comments;
    public StratificationRef stratificationRef;
    public String lotNumber;
    public Date expirationDate;
    public Date manufacturerDate;
    public String unitOfInventory;
    public MonetaryValue unitOfInventoryPrice;
    public Integer unitOfInventoryQty;
    public String commodityType;
    @LcJsonFormatDate
    public Date createdDate;
    public String createdBy;
    public String customerReturnReason;
}
