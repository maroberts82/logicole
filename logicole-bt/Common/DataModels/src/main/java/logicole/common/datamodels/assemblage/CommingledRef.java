package logicole.common.datamodels.assemblage;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class CommingledRef extends ReferenceObject {
    public String commingledCode;

    public CommingledRef() {}

    public CommingledRef(String id, String commingledCode) {
        this.id = id;
        this.commingledCode = commingledCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        CommingledRef that = (CommingledRef) o;
        return Objects.equals(commingledCode, that.commingledCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), commingledCode);
    }
}
