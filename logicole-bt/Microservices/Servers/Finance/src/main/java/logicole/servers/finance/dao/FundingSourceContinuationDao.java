package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.FundingSourceContinuation;
import logicole.common.servers.persistence.query.Query;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class FundingSourceContinuationDao extends BaseFinanceDao<FundingSourceContinuation> {
    private static final String COLLECTION_NAME = "FundingSourceContinuation";

    public FundingSourceContinuationDao() {
        super(FundingSourceContinuation.class, COLLECTION_NAME);
    }

    public FundingSourceContinuation getActiveFundingSourceContinuation() {
        Query<FundingSourceContinuation> query = getQuery();
        query.field("status").equal("ACTIVE");

        List<FundingSourceContinuation> fundingSourceContinuationList = query.asList();

        FundingSourceContinuation retVal = null;

        if (!fundingSourceContinuationList.isEmpty()) {
            retVal = fundingSourceContinuationList.get(0);
        }

        return retVal;
    }

}
