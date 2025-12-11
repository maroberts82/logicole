package logicole.common.datamodels.asset.classification;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class FacilitySubsystemRef extends ReferenceObject {
    public String code;
    public String description;

    public FacilitySubsystemRef() {}

    public FacilitySubsystemRef(String id, String name, String description) {
        this.id = id;
        this.code = name;
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        FacilitySubsystemRef that = (FacilitySubsystemRef) o;
        return Objects.equals(code, that.code) && Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), code, description);
    }
}
