package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.management.Ownership;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class OwnershipDao extends BaseAssetDao<Ownership> {
    private static final String COLLECTION_NAME = "Ownership";
    private static final boolean ALLOW_DELETE = false;

    public OwnershipDao() {  super(Ownership.class, COLLECTION_NAME, ALLOW_DELETE); }
    
    public List<Ownership> getAllOwnershipRecords() {
        Query<Ownership> query = getQuery();
        return query.asList();
    }
}
