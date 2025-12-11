package logicole.common.datamodels.realproperty.lookupdata.facility;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class ConstructionTypeRef extends ReferenceObject {
    public String code;
    public String name;
    public String title;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ConstructionTypeRef that = (ConstructionTypeRef) o;
        return Objects.equals(code, that.code) && Objects.equals(name, that.name) && Objects.equals(title, that.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), code, name, title);
    }
}
