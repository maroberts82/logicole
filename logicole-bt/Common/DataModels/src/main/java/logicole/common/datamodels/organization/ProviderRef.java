package logicole.common.datamodels.organization;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProviderRef extends ReferenceObject {
    public String name;
    public String type;
    public List<String> referenceParameters = new ArrayList<>();
    public boolean addContainerIdAsParameter;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ProviderRef that = (ProviderRef) o;
        return addContainerIdAsParameter == that.addContainerIdAsParameter && Objects.equals(name, that.name) && Objects.equals(type, that.type) && Objects.equals(referenceParameters, that.referenceParameters);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, type, referenceParameters, addContainerIdAsParameter);
    }
}
