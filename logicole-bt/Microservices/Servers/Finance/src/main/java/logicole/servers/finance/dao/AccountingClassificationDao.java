package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.referencedata.AccountingClassification;
import logicole.common.datamodels.organization.OrganizationRef;

import javax.enterprise.context.Dependent;

@Dependent
public class AccountingClassificationDao extends BaseFinanceDao<AccountingClassification> {

    private static final String COLLECTION_NAME = "AccountingClassification";

    public AccountingClassificationDao() {
        super(AccountingClassification.class, COLLECTION_NAME);
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs("managedByNodeRef", organizationRef);
    }
}
