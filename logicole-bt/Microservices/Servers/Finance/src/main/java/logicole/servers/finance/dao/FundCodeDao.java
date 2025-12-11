package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.referencedata.FundCode;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class FundCodeDao extends BaseFinanceDao<FundCode> {
    private static final String COLLECTION_NAME = "FundCode";

    public FundCodeDao() {
        super(FundCode.class, COLLECTION_NAME);
    }

    public List<FundCode> findByFinancialSystem(String financialSystemId) {
        Query<FundCode> query = getQuery();
        query.field("financialSystemRef.id").equal(financialSystemId);

        return query.asList();
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs("managedByNodeRef", organizationRef);

    }
}
