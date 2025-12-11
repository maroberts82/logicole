package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.purchasecard.ReconciliationHistory;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.common.datamodels.user.CurrentUserBtRef;

import javax.enterprise.context.Dependent;
import java.util.Date;
import java.util.List;

@Dependent
public class ReconciliationHistoryDao extends BaseFinanceDao<ReconciliationHistory> {
    private static final String COLLECTION_NAME = "ReconciliationHistory";

    public ReconciliationHistoryDao() {
        super(ReconciliationHistory.class, COLLECTION_NAME);
    }

    public List<ReconciliationHistory> getReconciliationHistories(String purchaseCardRegisterId) {
        Query<ReconciliationHistory> query = getQuery();
        query.field("purchaseCardRegisterRef.id").equal(purchaseCardRegisterId);
        return query.asList();
    }

    public ReconciliationHistory voidReconciliationHistory(String reconciliationHistoryId, CurrentUserBtRef currentUser) {
        UpdateOperations<ReconciliationHistory> ops = getDatabaseOperation();
        ops.set("voidedDate", new Date());
        ops.set("voidedByUser", currentUser);
        return findOneAndUpdate(reconciliationHistoryId, ops);
    }
}
