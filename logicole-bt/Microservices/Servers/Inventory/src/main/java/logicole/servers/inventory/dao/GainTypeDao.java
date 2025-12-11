package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.GainType;
import logicole.common.datamodels.inventory.GainTypeRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class GainTypeDao extends BaseInventoryDao<GainType> {

    private static final String COLLECTION_NAME = "GainType";
    private static final boolean ALLOW_DELETE = false;
    
    public GainTypeDao() {
        super(GainType.class, COLLECTION_NAME, GainTypeRef.class, ALLOW_DELETE);
    }

    public GainType findByName(String gainType) {
        Query<GainType> query = getQuery();
        query.field("description").equal(gainType);
        return query.get();
    }

}
