package logicole.common.datamodels.finance.request;

import logicole.common.datamodels.finance.referencedata.FinancialSystem;
import logicole.common.datamodels.organization.OrganizationRef;

import java.util.List;

public class CommonFinanceRequest {

    public EBusinessEventType eventType; //required
    public String sourceType;  //required
    public List<RequestGroup> requestGroups;  //required
    public OrganizationRef requestingOrg; //required
    public FinancialSystem financialSystem; // finance use only

}
