package logicole.servers.dmlss.dao;

import logicole.common.datamodels.dmlss.transactionhistory.LegacyTransactionCode;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class LegacyTransactionCodeDao extends BaseDmlssDao<LegacyTransactionCode> {
    public LegacyTransactionCodeDao() {
        super(LegacyTransactionCode.class, "LegacyTransactionCode");
    }

    public LegacyTransactionCode findByCode(String transactionCode) {
        Query<LegacyTransactionCode> query = getQuery();
        query.field("transactionCode").equalIgnoreCase(transactionCode);
        return query.get();
    }

    public List<LegacyTransactionCode> getTransactionCodes() {
        Query<LegacyTransactionCode> query = getQuery();
        return query.asList();
    }
}
