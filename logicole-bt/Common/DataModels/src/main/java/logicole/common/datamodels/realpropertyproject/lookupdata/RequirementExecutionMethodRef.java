package logicole.common.datamodels.realpropertyproject.lookupdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RequirementExecutionMethodRef extends ReferenceObject {
    public String code;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        RequirementExecutionMethodRef that = (RequirementExecutionMethodRef) o;
        return Objects.equals(code, that.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), code);
    }
}
