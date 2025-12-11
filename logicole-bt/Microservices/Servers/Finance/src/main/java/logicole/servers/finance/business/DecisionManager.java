package logicole.servers.finance.business;

import logicole.common.datamodels.finance.FinanceDecision;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.servers.business.BaseManager;
import logicole.servers.finance.dao.FinanceDecisionDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class DecisionManager extends BaseManager {

    @Inject
    private FinanceDecisionDao financeDecisionDao;

    public FinanceDecision getFinanceDecision(String eventType, String sourceType, String accountingSystemName,
                                            boolean isReimbursable, boolean isReversal) {
        return financeDecisionDao.getFinanceDecision(eventType, sourceType, accountingSystemName,
                isReimbursable, isReversal);
    }

    public FinanceDecision getFinanceDecisions(EBusinessEventType eventType, String sourceType, String accountingSystemName,
                                            boolean isReimbursable, boolean isReversal) {

        return getFinanceDecision(eventType.matchText, sourceType, accountingSystemName,
                isReimbursable, isReversal);


    }

    public List<FinanceDecision> getAllFinanceDecisions() {
        List<? extends FinanceDecision> financeDecisions =  financeDecisionDao.findAll();
        return (List<FinanceDecision>) financeDecisions;
    }

}
