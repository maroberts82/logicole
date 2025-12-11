package logicole.common.datamodels.space;

import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.space.lookupdata.ZoneTypeRef;

import java.util.Objects;

public class ZoneRef extends ReferenceObject{
    public String name;
    public String description;
    public ZoneTypeRef zoneTypeRef;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ZoneRef zoneRef = (ZoneRef) o;
        return Objects.equals(name, zoneRef.name) && Objects.equals(description, zoneRef.description) && Objects.equals(zoneTypeRef, zoneRef.zoneTypeRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, description, zoneTypeRef);
    }
}