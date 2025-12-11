package logicole.common.datamodels.realproperty.lookupdata.facility;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class RpaOperationalStatusRef extends ReferenceObject {
    public String code;
    public String title;
    public String definition;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        RpaOperationalStatusRef that = (RpaOperationalStatusRef) o;
        return Objects.equals(code, that.code) && Objects.equals(title, that.title) && Objects.equals(definition, that.definition);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), code, title, definition);
    }
}

