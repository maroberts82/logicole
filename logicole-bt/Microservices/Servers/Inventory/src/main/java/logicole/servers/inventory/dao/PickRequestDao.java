package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.PickRequest;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class PickRequestDao extends BaseInventoryDao<PickRequest> {

    public static final boolean ALLOW_DELETE = false;
    private static final String COLLECTION_NAME = "PickRequest";

    public PickRequestDao() {
        super(PickRequest.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<PickRequest> getPickRequestsByInventorySystemId(String inventorySystemId){
        Query<PickRequest> query = getQuery();
        query.field("inventorySystemRef.id").equal(inventorySystemId);
        return query.asList();
    }

}
