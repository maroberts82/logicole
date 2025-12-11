package logicole.servers.dmlss.dao;

import logicole.common.datamodels.dmlss.transactionhistory.EquipmentArchiveTransactions;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class EquipmentArchiveTransactionsDao extends BaseDmlssDao<EquipmentArchiveTransactions> {
    private static final String TRANSACTION_SERIAL = "transactionSerial";

    public EquipmentArchiveTransactionsDao() {
        super(EquipmentArchiveTransactions.class, "EquipmentArchiveTransactions");
    }

    public List<EquipmentArchiveTransactions> findArchiveECNsByTransactionSerial(String transactionSerial) {
        List<EquipmentArchiveTransactions> aaa;
        Query<EquipmentArchiveTransactions> query = getQuery();
        query.field(TRANSACTION_SERIAL).equalIgnoreCase(transactionSerial);
        return query.asList();
    }
}
