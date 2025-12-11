package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SpecificationUnit extends PersistedEntity {
    public String specificationUnitText;
    public OrganizationRef managedByNodeRef;
}
