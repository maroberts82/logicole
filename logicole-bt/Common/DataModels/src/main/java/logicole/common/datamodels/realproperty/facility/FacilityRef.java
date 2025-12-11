package logicole.common.datamodels.realproperty.facility;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class FacilityRef extends ReferenceObject {
    public String facilityNumber;
    public String name;
    public String siteDodaac;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        FacilityRef that = (FacilityRef) o;
        return Objects.equals(facilityNumber, that.facilityNumber) && Objects.equals(name, that.name) && Objects.equals(siteDodaac, that.siteDodaac);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), facilityNumber, name, siteDodaac);
    }
}
