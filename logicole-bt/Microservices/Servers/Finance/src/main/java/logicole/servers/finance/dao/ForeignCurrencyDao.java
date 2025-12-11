package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.referencedata.ForeignCurrency;
import logicole.common.datamodels.organization.OrganizationRef;

import javax.enterprise.context.Dependent;

@Dependent
public class ForeignCurrencyDao extends BaseFinanceDao<ForeignCurrency> {
    private static final String COLLECTION_NAME = "ForeignCurrency";

    public ForeignCurrencyDao() {
        super(ForeignCurrency.class, COLLECTION_NAME);
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs("managedByNodeRef", organizationRef);
    }
}
