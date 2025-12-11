package logicole.common.datamodels.organization;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import logicole.common.datamodels.general.tree.TreeLocation;
import logicole.common.datamodels.general.tree.Version;
import logicole.common.datamodels.general.tree.VersionRef;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.List;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrganizationRef extends ReferenceObject {
    @JsonProperty("organizationIdentifier")
    public String nodeIdentifier;
    public String name;
    public String ancestry;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        OrganizationRef that = (OrganizationRef) o;
        return Objects.equals(nodeIdentifier, that.nodeIdentifier) && Objects.equals(name, that.name) && Objects.equals(ancestry, that.ancestry);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), nodeIdentifier, name, ancestry);
    }
}
