
package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.referencedata.BilledServiceCode;
import logicole.common.datamodels.organization.OrganizationRef;

import javax.enterprise.context.Dependent;

@Dependent
public class BilledServiceCodeDao extends BaseFinanceDao<BilledServiceCode> {

    private static final String COLLECTION_NAME = "BilledServiceCode";
    public BilledServiceCodeDao() {
        super(BilledServiceCode.class, COLLECTION_NAME);
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs("managedByNodeRef", organizationRef);
    }
}
