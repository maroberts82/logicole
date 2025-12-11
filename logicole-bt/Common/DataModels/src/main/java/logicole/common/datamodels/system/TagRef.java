package logicole.common.datamodels.system;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class TagRef extends ReferenceObject {
    public String name;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        TagRef tagRef = (TagRef) o;
        return Objects.equals(name, tagRef.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name);
    }
}
