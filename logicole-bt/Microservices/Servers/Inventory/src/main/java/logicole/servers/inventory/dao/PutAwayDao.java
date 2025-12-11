package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.PutAway;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;
@Dependent
public class PutAwayDao extends BaseInventoryDao<PutAway> {

    public static final boolean ALLOW_DELETE = false;
    private static final String COLLECTION_NAME = "PutAway";

    public PutAwayDao() {
        super(PutAway.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<PutAway> getPutAwayRequestbyInventoryOwner(String inventoryOwnerId){
        Query<PutAway> query = getQuery();
        // TODO rename and update class to inv system
        query.filter("inventoryOwnerId", inventoryOwnerId);
        return query.asList();


    }


}
