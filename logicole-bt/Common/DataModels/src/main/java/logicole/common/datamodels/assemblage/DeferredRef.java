package logicole.common.datamodels.assemblage;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class DeferredRef extends ReferenceObject {
    public String deferredCode;

    public DeferredRef() {}

    public DeferredRef(String id, String deferredCode) {
        this.id = id;
        this.deferredCode = deferredCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        DeferredRef that = (DeferredRef) o;
        return Objects.equals(deferredCode, that.deferredCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), deferredCode);
    }
}
