package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.LossType;
import logicole.common.datamodels.inventory.LossTypeRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class LossTypeDao extends BaseInventoryDao<LossType> {

    private static final String COLLECTION_NAME = "LossType";
    private static final boolean ALLOW_DELETE = false;
    
    public LossTypeDao() {
        super(LossType.class, COLLECTION_NAME, LossTypeRef.class, ALLOW_DELETE);
    }

    public LossType findByName(String lossType) {
        Query<LossType> query = getQuery();
        query.field("description").equal(lossType);
        return query.get();
    }
}
