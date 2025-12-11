package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.referencedata.MainAccountCode;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class MainAccountCodeDao extends BaseFinanceDao<MainAccountCode> {

    private static final String COLLECTION_NAME = "MainAccountCode";

    public MainAccountCodeDao() {
        super(MainAccountCode.class, COLLECTION_NAME);
    }

    public List<MainAccountCode> findByCode(String code) {
        Query<MainAccountCode> query = getQuery();
        query.field("code").equal(code);

        return query.asList();
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs("managedByNodeRef", organizationRef);
    }
}
