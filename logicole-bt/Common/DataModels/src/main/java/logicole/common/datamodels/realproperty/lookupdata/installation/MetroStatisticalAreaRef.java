package logicole.common.datamodels.realproperty.lookupdata.installation;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class MetroStatisticalAreaRef extends ReferenceObject {
    public String code;
    public String description;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        MetroStatisticalAreaRef that = (MetroStatisticalAreaRef) o;
        return Objects.equals(code, that.code) && Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), code, description);
    }
}