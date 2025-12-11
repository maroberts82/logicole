package logicole.common.datamodels.user;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class FunctionalAreaRef extends ReferenceObject {
    public String displayName;
    public FunctionalAreaRef parent;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        FunctionalAreaRef that = (FunctionalAreaRef) o;
        return Objects.equals(displayName, that.displayName) && Objects.equals(parent, that.parent);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), displayName, parent);
    }
}
