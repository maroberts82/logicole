package logicole.common.datamodels.organization;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import logicole.common.datamodels.PersistedEntity;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrganizationTreeStructure extends PersistedEntity {
    @JsonProperty("organizationRef")
    public OrganizationRef nodeRef = new OrganizationRef();
    @JsonProperty("organizationTypeRef")
    public OrganizationTypeRef nodeTypeRef = new OrganizationTypeRef();
    public List<OrganizationTypeRef> allowChildOrgTypeRefs = new ArrayList<>();
}
