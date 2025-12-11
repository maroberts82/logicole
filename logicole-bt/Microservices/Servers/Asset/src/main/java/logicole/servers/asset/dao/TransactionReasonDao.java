package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.management.TransactionReason;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class TransactionReasonDao extends BaseAssetDao<TransactionReason> {

    private static final String COLLECTION_NAME = "TransactionReason";
    private static final boolean ALLOW_DELETE = false;
    private static final String REASON_CODE = "reasonCode";
    private static final String TRANSACTION_CODE = "transactionCode";
    private static final String IS_ACTIVE = "isActive";

    public TransactionReasonDao() {
        super(TransactionReason.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<TransactionReason> getTransactionReasonsByCode(String code) {
        Query<TransactionReason> query = getQuery();
        query.field(TRANSACTION_CODE).equal(code);
        query.field(IS_ACTIVE).equal(true);
        return query.asList();
    }

    public TransactionReason getTransactionReasonByReasonCode(String reasonCode) {
        Query<TransactionReason> query = getQuery();
        query.field(REASON_CODE).equal(reasonCode);

        return query.get();
    }
}
