package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.management.AccountingStatus;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class AccountingStatusDao extends BaseAssetDao<AccountingStatus> {
    private static final String COLLECTION_NAME = "AccountingStatus";
    private static final boolean ALLOW_DELETE = false;

    public AccountingStatusDao() {  super(AccountingStatus.class, COLLECTION_NAME, ALLOW_DELETE); }
    
    public List<AccountingStatus> getAllAccountingStatusRecords() {
        Query<AccountingStatus> query = getQuery();
        return query.asList();
    }
}
