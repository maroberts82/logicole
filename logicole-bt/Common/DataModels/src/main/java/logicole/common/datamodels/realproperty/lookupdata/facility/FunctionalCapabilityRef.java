package logicole.common.datamodels.realproperty.lookupdata.facility;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class FunctionalCapabilityRef extends ReferenceObject {
    public String code;
    public String definition;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        FunctionalCapabilityRef that = (FunctionalCapabilityRef) o;
        return Objects.equals(code, that.code) && Objects.equals(definition, that.definition);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), code, definition);
    }
}
