package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.Return.InventoryReturn;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class InventoryReturnDao extends BaseInventoryDao<InventoryReturn> {

    public static final boolean ALLOW_DELETE = false;
    private static final String COLLECTION_NAME = "InventoryReturn";

    public InventoryReturnDao() {
        super(InventoryReturn.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    // ids for org and inv owner are not the same
    public List<InventoryReturn> getReturnsByOrgId(String orgId) {
        Query<InventoryReturn> query = getQuery();
        query.field("inventorySystemRef.organizationId").equal(orgId);
        return query.asList();
    }

}
