package logicole.common.datamodels.realpropertysection.lookupdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.space.lookupdata.EMeasurementUnit;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ComponentSubtypeRef extends ReferenceObject {
    public String description;
    public EMeasurementUnit measurementUnit;

    public ComponentSubtypeRef() {}

    public ComponentSubtypeRef(String id, String description, EMeasurementUnit measurementUnit) {
        this.id = id;
        this.description = description;
        this.measurementUnit = measurementUnit;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ComponentSubtypeRef that = (ComponentSubtypeRef) o;
        return Objects.equals(description, that.description) && measurementUnit == that.measurementUnit;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), description, measurementUnit);
    }
}

