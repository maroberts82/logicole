package logicole.servers.finance.dao;


import logicole.common.datamodels.finance.FinanceDecision;
import logicole.common.servers.persistence.query.Query;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class FinanceDecisionDao extends BaseFinanceDao<FinanceDecision> {

    private static final String COLLECTION_NAME = "FinanceDecision";
    public FinanceDecisionDao() {
        super(FinanceDecision.class, COLLECTION_NAME);
    }

    public FinanceDecision findByHashValue(String hashValue) {
        Query<FinanceDecision> query = getQuery();
        query.field("decisionCriteriaHash").equal(hashValue);

        List<FinanceDecision> fddos = query.asList();

        FinanceDecision retVal = null;

        if (!fddos.isEmpty()) {
            retVal = fddos.get(0);
        }
        return retVal;
    }

    public FinanceDecision getFinanceDecision(String eventType, String sourceType, String accountingSystemName, boolean isReimbursable, boolean isReversal) {
        Query<FinanceDecision> query = getQuery();

        query.field("financeDecisionCriteria.accountingSystem").equal(accountingSystemName);
        query.field("financeDecisionCriteria.eventType").equal(eventType);
        query.field("financeDecisionCriteria.sourceType").equal(sourceType);
        query.field("financeDecisionCriteria.isReimbursable").equal(isReimbursable);
        query.field("financeDecisionCriteria.isReversal").equal(isReversal);

        return query.get();
    }
}
