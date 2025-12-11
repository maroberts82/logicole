package logicole.common.datamodels.finance;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FundingSequences extends PersistedEntity {
    public EFundingSequenceType type;
    public String fiscalYear;
    public OrganizationRef organizationRef;
    public int sequence;
}
