package logicole.common.datamodels.asset.classification;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class FacilitySystemRef extends ReferenceObject {
    public String code;
    public String description;

    public FacilitySystemRef() {}

    public FacilitySystemRef(String id, String code, String description) {
        this.id = id;
        this.code = code;
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        FacilitySystemRef that = (FacilitySystemRef) o;
        return Objects.equals(code, that.code) && Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), code, description);
    }
}
