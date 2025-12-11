package logicole.common.datamodels.space;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class FloorRef extends ReferenceObject{
    public String identifier;
    public String name;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        FloorRef floorRef = (FloorRef) o;
        return Objects.equals(identifier, floorRef.identifier) && Objects.equals(name, floorRef.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), identifier, name);
    }
}