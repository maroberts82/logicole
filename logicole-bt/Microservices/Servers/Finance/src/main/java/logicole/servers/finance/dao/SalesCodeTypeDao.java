package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.referencedata.SalesCodeType;
import logicole.common.datamodels.organization.OrganizationRef;

import javax.enterprise.context.Dependent;

@Dependent
public class SalesCodeTypeDao extends BaseFinanceDao<SalesCodeType> {

    private static final String COLLECTION_NAME = "SalesCodeType";

    public SalesCodeTypeDao() {
        super(SalesCodeType.class, COLLECTION_NAME);
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs("managedByNodeRef", organizationRef);
    }
}
