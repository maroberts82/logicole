package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.referencedata.TreasuryDepartment;
import logicole.common.datamodels.organization.OrganizationRef;

import javax.enterprise.context.Dependent;

@Dependent
public class TreasuryDepartmentDao extends BaseFinanceDao<TreasuryDepartment> {

    private static final String COLLECTION_NAME = "TreasuryDepartment";

    public TreasuryDepartmentDao() {
        super(TreasuryDepartment.class, COLLECTION_NAME);
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs("managedByNodeRef", organizationRef);
    }
}
