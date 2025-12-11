package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.InventoryPlanning;
import logicole.common.servers.persistence.query.Query;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class InventoryPlanningDao extends BaseInventoryDao<InventoryPlanning> {
    public static final boolean ALLOW_DELETE = true;
    private static final String COLLECTION_NAME = "InventoryPlanning";

    public InventoryPlanningDao() {
        super(InventoryPlanning.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<InventoryPlanning> getInventoryPlanningByRecordId(String inventoryRecordId) {
        Query<InventoryPlanning> query = getQuery();
        query.field("inventoryRecordRef.id").equal(inventoryRecordId);
        return query.asList();
    }

    public InventoryPlanning getInventoryPlanningByRecordIdAndItemLocId(String inventoryRecordId,
                                                                        String itemLocationIdentifier) {
        Query<InventoryPlanning> query = getQuery();
        query.field("inventoryRecordRef.id").equal(inventoryRecordId);
        query.field("itemLocationIdentifiersList").contains(itemLocationIdentifier);
        return query.get();
    }

    public List<InventoryPlanning> getInventoryPlanningByInventorySystemRefId(String inventorySystemId) {
        Query<InventoryPlanning> query = getQuery();
        query.field("inventoryRecordRef.inventorySystemRef.id").equal(inventorySystemId);
        return query.asList();
    }

    public List<InventoryPlanning> getRecommendedLevelChanges(String inventorySystemRefId) {
        Query<InventoryPlanning> query = getQuery();
        query.field("inventoryRecordRef.inventorySystemRef.id").equal(inventorySystemRefId);
        query.field("recommendedLevel").greaterThan(0);
        return query.asList();
    }
}
