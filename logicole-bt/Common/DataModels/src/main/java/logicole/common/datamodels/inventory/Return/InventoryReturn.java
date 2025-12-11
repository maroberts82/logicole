package logicole.common.datamodels.inventory.Return;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.inventory.InventorySystemRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InventoryReturn extends PersistedEntity {
    public InventorySystemRef inventorySystemRef;
    public String inventoryRecordRefId;
    public String itemId;
    public String longItemDescription;
    public String itemManufacturer;
    public String enterpriseProductIdentifier;
    public String itemLocationId;
    public String itemLocationName;
    public String storageRecordId;
    public String lotNumber;
    public OrganizationRef returnCustomerNodeRef = new OrganizationRef();
    public Integer returnQuantity;
    public MonetaryValue unitOfInventoryPrice;
    public Integer unitOfInventoryQty;
    public String unitOfInventory;
    public ReturnTypeRef returnTypeRef = new ReturnTypeRef();
    public String returnReason;
    public ReturnStatusRef returnStatusRef = new ReturnStatusRef();
    public String callNumber;
    public ReturnPickup returnPickup = new ReturnPickup();
    public List<ReturnHistory> returnHistory = new ArrayList();
    public ReturnPrimeVendor returnPrimeVendor = new ReturnPrimeVendor();
    public ReturnVendor returnVendor = new ReturnVendor();
    public ReturnCheck returnCheck = new ReturnCheck();
    public ReturnDestruction returnDestruction = new ReturnDestruction();
    public String createdBy;
    @LcJsonFormatDate
    public Date createdDate;
    public Boolean isActive = true;
}
