package logicole.common.datamodels.organization;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.List;
import java.util.Objects;

public class BusinessServiceDefinitionRef extends ReferenceObject {
    public String name;
    public List<EngagementModelDefinition> engagementModelDefinitions;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        BusinessServiceDefinitionRef that = (BusinessServiceDefinitionRef) o;
        return Objects.equals(name, that.name) && Objects.equals(engagementModelDefinitions, that.engagementModelDefinitions);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, engagementModelDefinitions);
    }
}
