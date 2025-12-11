package logicole.common.datamodels.finance.referencedata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MainAccountTemplate extends PersistedEntity {
    public MainAccountRef mainAccountRef;
    public FinancialSystemRef financialSystemRef;
    public MainAccountTypeRef mainAccountTypeRef;
    public FundCodeRef fundCodeRef;
    public List<BilledServiceCodeRef> billedServiceCodeRef;
    public Integer duration;
    public String  fiscalYear;
    public SubAllocationHolderRef subAllocationHolderRef;
    public OrganizationRef managedByNodeRef;
}
