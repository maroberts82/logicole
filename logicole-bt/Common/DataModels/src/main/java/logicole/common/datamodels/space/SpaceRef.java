package logicole.common.datamodels.space;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class SpaceRef extends ReferenceObject{
    public String identifier;
    public String localName;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        SpaceRef spaceRef = (SpaceRef) o;
        return Objects.equals(identifier, spaceRef.identifier) && Objects.equals(localName, spaceRef.localName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), identifier, localName);
    }
}