package logicole.common.datamodels.finance.referencedata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BudgetLineItem extends PersistedEntity {
    public String code;
    public String description;
    public String allotmentCode;
    public FinancialSystemRef financialSystemRef;
    public OrganizationRef managedByNodeRef = new OrganizationRef();
}