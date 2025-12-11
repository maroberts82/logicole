package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.referencedata.CostCenter;
import logicole.common.datamodels.organization.OrganizationRef;

import javax.enterprise.context.Dependent;

@Dependent
public class CostCenterDao extends BaseFinanceDao<CostCenter> {

    private static final String COLLECTION_NAME = "CostCenter";

    public CostCenterDao() {
        super(CostCenter.class, COLLECTION_NAME);
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs("managedByNodeRef", organizationRef);
    }
}
