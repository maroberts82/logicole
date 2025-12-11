package logicole.common.datamodels.realpropertyproject.lookupdata.project;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProjectTypeRef extends ReferenceObject {
    public String type;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ProjectTypeRef that = (ProjectTypeRef) o;
        return Objects.equals(type, that.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), type);
    }
}