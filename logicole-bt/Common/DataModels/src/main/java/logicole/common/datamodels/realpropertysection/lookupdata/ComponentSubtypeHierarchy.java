package logicole.common.datamodels.realpropertysection.lookupdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ComponentSubtypeHierarchy extends PersistedEntity {

    public ComponentSubtypeRef componentSubtypeRef;
    public AssemblyCategoryRef assemblyCategoryRef;
    public FacilitySubsystemRef subsystemRef;
    public FacilitySystemRef systemRef;
    public OrganizationRef managedByNodeRef = new OrganizationRef();
}
