package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.referencedata.SubClass;
import logicole.common.datamodels.organization.OrganizationRef;

import javax.enterprise.context.Dependent;

@Dependent
public class SubClassDao extends BaseFinanceDao<SubClass> {

    private static final String COLLECTION_NAME = "SubClass";

    public SubClassDao() {
        super(SubClass.class, COLLECTION_NAME);
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs("managedByNodeRef", organizationRef);
    }
}
