package logicole.common.datamodels.inventory;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class InventoryRecordRef extends ReferenceObject {
    public InventorySystemRef inventorySystemRef;
    public EInventoryRecordStatus recordStatus;

    public InventoryRecordRef() {}

    public InventoryRecordRef (String id, EInventoryRecordStatus recordStatus, InventorySystemRef inventorySystemRef) {
        this.id = id;
        this.recordStatus = recordStatus;
        this.inventorySystemRef = inventorySystemRef;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        InventoryRecordRef that = (InventoryRecordRef) o;
        return Objects.equals(inventorySystemRef, that.inventorySystemRef) && recordStatus == that.recordStatus;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), inventorySystemRef, recordStatus);
    }
}
