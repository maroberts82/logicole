package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.catalog.CatalogRef;


@JsonIgnoreProperties(ignoreUnknown = true)
public class InventoryRecordDTO {
    public String id;
    public InventorySystemRef inventorySystemRef;
    public ItemRef itemRef;
    public CatalogRef catalogRef;
    public StorageLocationRef locationRef;
    public String itemLocationIdentifier;
    public Integer level;
    public String inventoryMethod;
    public Integer replenishmentQuantity;

    public InventoryRecordDTO() {}
    public InventoryRecordDTO(InventoryRecord inventoryRecord) {
        this.id = inventoryRecord.getId();
        this.inventorySystemRef = inventoryRecord.inventorySystemRef;
        this.itemRef = inventoryRecord.itemRef;
        this.catalogRef = inventoryRecord.catalogRef;
        this.itemLocationIdentifier = "";
        this.locationRef = new StorageLocationRef();
        this.level = 0;
        this.inventoryMethod = "";
        this.replenishmentQuantity = 0;
    }
}
