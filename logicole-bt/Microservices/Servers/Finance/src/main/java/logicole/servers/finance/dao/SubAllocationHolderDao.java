package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.referencedata.SubAllocationHolder;
import logicole.common.datamodels.organization.OrganizationRef;

import javax.enterprise.context.Dependent;

@Dependent
public class SubAllocationHolderDao extends BaseFinanceDao<SubAllocationHolder> {

    private static final String COLLECTION_NAME = "SubAllocationHolder";

    public SubAllocationHolderDao() {
        super(SubAllocationHolder.class, COLLECTION_NAME);
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs("managedByNodeRef", organizationRef);
    }
}
