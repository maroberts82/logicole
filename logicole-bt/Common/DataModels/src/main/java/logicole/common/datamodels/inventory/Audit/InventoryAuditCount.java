package logicole.common.datamodels.inventory.Audit;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.general.PackageUnit;
import logicole.common.datamodels.inventory.StorageLocationRef;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.inventory.StratificationRef;
import logicole.common.datamodels.product.Product;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InventoryAuditCount extends PersistedEntity {
    public InventoryAuditRef invAuditRef;
    public String inventoryRecordId;
    public String itemLocationId;
    public StorageLocationRef locationRef;
    public Product product;
    public String itemStorageId;
    public String itemId;
    public String itemDescription;
    public String controlledInventoryCode;
    public Boolean transferredDuringAudit;
    public Boolean createdDuringAudit;
    public String createdBy;
    @LcJsonFormatDate
    public Date createdDate;
    public StratificationRef stratificationRef;
    public String lotNumber;
    @LcJsonFormatDate
    public Date expirationDate;
    @LcJsonFormatDate
    public Date manufacturerDate;
    public Integer onHandQty;                       // on-hand-quantity
    public MonetaryValue unitOfInventoryPrice;		// U/S Price
    public Integer unitOfInventoryQty;		        // U/S Qty;
    public PackageUnit unitOfInventory;
    public Boolean countComplete;
    public Integer countQuantity;
    public String countEnteredBy;
    @LcJsonFormatDate
    public Date countEnteredDate;
    public Boolean reasearchRequired;
    public Integer researchQuantity;
    public String researchComments;
    public String researchEnteredBy;
    @LcJsonFormatDate
    public Date researchEnteredDate;
    public Integer adjustedQuantity;
    public MonetaryValue adjustedValue;
    public Boolean supervisorConcur;
    public Boolean isActive;
}
