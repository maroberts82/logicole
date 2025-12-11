package logicole.common.datamodels.assemblage;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;

public class DeferredCode extends PersistedEntity {
    public String code;
    public String description;
    public OrganizationRef managedByNodeRef;
}
