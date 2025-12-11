package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductAvailableQuantity {

    public String inventoryOwnerId;
    public String enterpriseProductIdentifier;
    public Boolean productExistsInInventory;
    public Integer availableQuantity;
    public Integer onHandQuantity;
    public boolean isItemLocked;
}
