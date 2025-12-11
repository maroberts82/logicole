package logicole.common.datamodels.inventory;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class GainTypeRef extends ReferenceObject {
    public String name;

    public GainTypeRef() {
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        GainTypeRef that = (GainTypeRef) o;
        return Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name);
    }
}
