package logicole.common.datamodels.inventory;

import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.List;
import java.util.Objects;

public class StorageLocationRef extends ReferenceObject {
    public String parentId;
    public String name;
    public String hierarchy;
    public Boolean allowItemStorage;
    public LocationTypeRef locationTypeRef;
    public InventorySystemRef systemRef;
    public List<InventorySystemRef> managingInventorySystemRefs;
    @BsonIgnore // for PT;
    public boolean isPrimaryLocation = false;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        StorageLocationRef that = (StorageLocationRef) o;
        return isPrimaryLocation == that.isPrimaryLocation && Objects.equals(parentId, that.parentId) && Objects.equals(name, that.name) && Objects.equals(hierarchy, that.hierarchy) && Objects.equals(allowItemStorage, that.allowItemStorage) && Objects.equals(locationTypeRef, that.locationTypeRef) && Objects.equals(systemRef, that.systemRef) && Objects.equals(managingInventorySystemRefs, that.managingInventorySystemRefs);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), parentId, name, hierarchy, allowItemStorage, locationTypeRef, systemRef, managingInventorySystemRefs, isPrimaryLocation);
    }
}
