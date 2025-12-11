package logicole.common.datamodels.inventory;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class InventorySystemRef extends ReferenceObject {
    public String organizationId;
    public String nodeIdentifier;
    public String name;

    public InventorySystemRef() {
    }

    public InventorySystemRef(String id, String name, String organizationId, String nodeIdentifier) {
        this.id = id;
        this.name = name;
        this.organizationId = organizationId;
        this.nodeIdentifier = nodeIdentifier;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        InventorySystemRef that = (InventorySystemRef) o;
        return Objects.equals(organizationId, that.organizationId) && Objects.equals(nodeIdentifier, that.nodeIdentifier) && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), organizationId, nodeIdentifier, name);
    }
}
