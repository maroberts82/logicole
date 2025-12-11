package logicole.common.datamodels.organization;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrganizationTypeRef extends ReferenceObject {
    public String name;
    public Integer level;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        OrganizationTypeRef that = (OrganizationTypeRef) o;
        return Objects.equals(name, that.name) && Objects.equals(level, that.level);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, level);
    }
}
