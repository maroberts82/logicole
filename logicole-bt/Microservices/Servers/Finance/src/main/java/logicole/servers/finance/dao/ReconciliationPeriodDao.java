package logicole.servers.finance.dao;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.purchasecard.ReconciliationPeriod;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.Date;
import java.util.List;

@Dependent
public class ReconciliationPeriodDao extends BaseFinanceDao<ReconciliationPeriod> {
    private static final String COLLECTION_NAME = "ReconciliationPeriod";

    public ReconciliationPeriodDao() {
        super(ReconciliationPeriod.class, COLLECTION_NAME);
    }

    public List<ReconciliationPeriod> getReconciliationPeriods(String purchaseCardId) {
        Query<ReconciliationPeriod> query = getQuery();
        query.field("purchaseCardRef.id").equal(purchaseCardId);
        query.order(Sort.descending("endDate"));
        return query.asList();
    }

    public ReconciliationPeriod getCurrentReconciliationPeriod(String purchaseCardId) {
        Date currentDate = new Date();
        Query<ReconciliationPeriod> query = getQuery();
        query.field("purchaseCardRef.id").equal(purchaseCardId);
        query.field("startDate").lessThanOrEqual(currentDate);
        query.field("endDate").greaterThan(currentDate);

        query.order(Sort.descending("_metadata.createdDate"));
        query.limit(1);
        return query.get();
    }

    public ReconciliationPeriod updateOutstandingTotal(String id, MonetaryValue amountValue, Date reconciledDate) {

        UpdateOperations<ReconciliationPeriod> ops = getDatabaseOperation();
        ops.set("paymentTotal", amountValue);
        ops.set("reconciledDate", reconciledDate);

        return findOneAndUpdate(id, ops);
    }

    public ReconciliationPeriod updateStatementTotal(String reconciliationPeriodId, String amount) {
        UpdateOperations<ReconciliationPeriod> ops = getDatabaseOperation();
        ops.set("reconciledTotal", amount);

        return findOneAndUpdate(reconciliationPeriodId, ops);
    }

}
