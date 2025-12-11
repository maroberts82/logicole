package logicole.common.datamodels.inventory.Audit;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class InventoryAuditRef extends ReferenceObject {
    public String name;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        InventoryAuditRef that = (InventoryAuditRef) o;
        return Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name);
    }
}
