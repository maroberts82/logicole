package logicole.common.datamodels.inventory;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class StratificationRef extends ReferenceObject {
    public String name;

    public StratificationRef() {
    }

    public StratificationRef(String id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        StratificationRef that = (StratificationRef) o;
        return Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name);
    }
}
