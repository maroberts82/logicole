
package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.referencedata.BudgetLineItem;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import javax.enterprise.context.Dependent;

@Dependent
public class BudgetLineItemDao extends BaseFinanceDao<BudgetLineItem> {

    private static final String COLLECTION_NAME = "BudgetLineItem";
    public BudgetLineItemDao() {
        super(BudgetLineItem.class, COLLECTION_NAME);
    }

    public BudgetLineItem findByCodeIgnoreCase(String code) {
        Query<BudgetLineItem> query = getQuery();
        query.field("code").equalIgnoreCase(code);
        return query.get();
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs("managedByNodeRef", organizationRef);
    }
}
