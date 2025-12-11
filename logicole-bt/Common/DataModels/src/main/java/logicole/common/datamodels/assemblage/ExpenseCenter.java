package logicole.common.datamodels.assemblage;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ExpenseCenter extends PersistedEntity {
    public OrganizationRef managedByNodeRef;
    public String code;
    public String text;
}
