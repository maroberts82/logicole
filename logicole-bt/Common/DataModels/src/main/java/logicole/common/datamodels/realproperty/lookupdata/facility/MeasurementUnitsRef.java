package logicole.common.datamodels.realproperty.lookupdata.facility;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class MeasurementUnitsRef extends ReferenceObject {
    public String code;
    public String name;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        MeasurementUnitsRef that = (MeasurementUnitsRef) o;
        return Objects.equals(code, that.code) && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), code, name);
    }
}
