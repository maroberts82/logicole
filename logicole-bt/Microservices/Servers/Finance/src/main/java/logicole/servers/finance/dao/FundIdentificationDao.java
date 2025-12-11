package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.referencedata.FundIdentification;
import logicole.common.datamodels.organization.OrganizationRef;

import javax.enterprise.context.Dependent;

@Dependent
public class FundIdentificationDao extends BaseFinanceDao<FundIdentification> {

    private static final String COLLECTION_NAME = "FundIdentification";
    private static final String FINANCIAL_SYSTEM_ID = "financialSystemRef.id";

    public FundIdentificationDao() {
        super(FundIdentification.class, COLLECTION_NAME);
    }


    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs("managedByNodeRef", organizationRef);
    }
}
