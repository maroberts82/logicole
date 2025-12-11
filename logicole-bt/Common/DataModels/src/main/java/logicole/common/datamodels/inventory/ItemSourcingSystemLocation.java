package logicole.common.datamodels.inventory;

import logicole.common.datamodels.catalog.Catalog;

public class ItemSourcingSystemLocation {

    public Catalog catalog;
    public InventorySystemRef inventorySystemRef;
    public StorageLocationRef defaultLocationRef;

    public ItemSourcingSystemLocation() {}
}
