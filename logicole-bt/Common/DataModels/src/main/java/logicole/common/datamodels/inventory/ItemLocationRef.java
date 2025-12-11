package logicole.common.datamodels.inventory;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class ItemLocationRef extends ReferenceObject {
    public String itemLocationIdentifier;    //  Not an _id
    public StorageLocationRef locationRef;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ItemLocationRef that = (ItemLocationRef) o;
        return Objects.equals(itemLocationIdentifier, that.itemLocationIdentifier) && Objects.equals(locationRef, that.locationRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), itemLocationIdentifier, locationRef);
    }

    @Override
    public String getId() {
        return itemLocationIdentifier;
    }
}
