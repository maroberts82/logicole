package logicole.common.datamodels.finance;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FundUsageType extends PersistedEntity {
    public String id;
    public String name;
    public boolean isSelectable;
    public OrganizationRef managedByNodeRef;
}
