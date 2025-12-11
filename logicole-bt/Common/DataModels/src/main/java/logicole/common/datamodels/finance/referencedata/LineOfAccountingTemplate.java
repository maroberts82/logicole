package logicole.common.datamodels.finance.referencedata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LineOfAccountingTemplate extends PersistedEntity {
    public AccountingClassificationRef accountingClassificationRef;
    public CostCenterRef costCenterRef;
    public FundIdentificationRef fundIdentificationRef;
    @JsonIgnore
    public String  fiscalYear;
    public String duration;
    public String  description;
    public FinancialSystemRef financialSystemRef;
    public OrganizationRef managedByNodeRef;

    @JsonProperty()
    public String getFiscalYear() {
        String val = fiscalYear;
        if (fiscalYear != null && fiscalYear.length() == 4) {
            val = fiscalYear.substring(2);
        }
        return val;
    }
}
