package logicole.common.datamodels.finance.referencedata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ForeignCurrency extends PersistedEntity {
    public String code;
    public String name;
    public String nmrcCode;
    public String countryName;
    public OrganizationRef managedByNodeRef;
}