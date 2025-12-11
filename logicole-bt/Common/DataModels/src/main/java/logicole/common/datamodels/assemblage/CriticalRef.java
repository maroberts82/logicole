package logicole.common.datamodels.assemblage;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class CriticalRef extends ReferenceObject {
    public String criticalCode;

    public CriticalRef() {}

    public CriticalRef(String id, String criticalCode) {
        this.id = id;
        this.criticalCode = criticalCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        CriticalRef that = (CriticalRef) o;
        return Objects.equals(criticalCode, that.criticalCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), criticalCode);
    }
}
