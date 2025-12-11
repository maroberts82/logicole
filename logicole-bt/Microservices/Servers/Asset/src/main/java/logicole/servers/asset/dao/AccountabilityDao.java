package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.classification.Accountability;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class AccountabilityDao extends BaseAssetDao<Accountability> {
    
    private static final String COLLECTION_NAME = "Accountability";
    private static final boolean ALLOW_DELETE = false;
    
    public AccountabilityDao() {  super(Accountability.class, COLLECTION_NAME, ALLOW_DELETE); }
    
    public List<Accountability> getAllAccountabilityRecords() {
        Query<Accountability> query = getQuery();
        return query.asList();
    }

}
