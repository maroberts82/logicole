package logicole.common.datamodels.realproperty.lookupdata.facility;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class OrganizationCodeRef extends ReferenceObject {
    public String name;
    public String code;
    public String description;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        OrganizationCodeRef that = (OrganizationCodeRef) o;
        return Objects.equals(name, that.name) && Objects.equals(code, that.code) && Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, code, description);
    }
}