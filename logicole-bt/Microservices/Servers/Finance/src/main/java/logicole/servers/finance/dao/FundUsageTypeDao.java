package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.FundUsageType;
import logicole.common.datamodels.organization.OrganizationRef;

import javax.enterprise.context.Dependent;

@Dependent
public class FundUsageTypeDao extends BaseFinanceDao<FundUsageType> {

    private static final String COLLECTION_NAME = "FundUsageType";
    public FundUsageTypeDao() {
        super(FundUsageType.class, COLLECTION_NAME);
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs("managedByNodeRef", organizationRef);
    }
}
