package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.AccountabilityLog;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class AccountabilityLogDao extends BaseInventoryDao<AccountabilityLog> {

    public static final boolean ALLOW_DELETE = false;
    private static final String COLLECTION_NAME = "AccountabilityLog";
    
    public AccountabilityLogDao() {
        super(AccountabilityLog.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<AccountabilityLog> getAccountabilityLogsByItemLocationId(String itemLocationId){
        Query<AccountabilityLog> query = getQuery();
        query.field("itemLocationIdentifier").equal(itemLocationId);
        return query.asList();
    }
}
