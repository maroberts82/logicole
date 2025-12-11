package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.*;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class StorageLocationDao extends BaseInventoryDao<StorageLocation> {

    public static final boolean ALLOW_DELETE = false;
    private static final String COLLECTION_NAME = "StorageLocation";
    private static final String PARENT_ID = "parentId";
    private static final String ANCESTRY = "ancestry";
    private static final String NAME = "name";
    private static final String HIERARCHY = "hierarchy";
    private static final String INVENTORY_SYSTEM_REF_ID = "inventorySystemRef.id";
   // private static final String MANAGING_SYSTEM_REFS_ID = "managingInventorySystemRefs.id";
   // private static final String MANAGING_SYSTEM_REFS = "managingInventorySystemRefs";
    private static final String ALLOW_ITEM_STORAGE = "allowItemStorage";
    private static final String LOCATION_TYPE_REF = "locationTypeRef";
    private static final String LOCATION_TYPE_REF_ID = "locationTypeRef.id";
    private static final String ACTIVE = "isActive";
    private static final String SYSTEM_REF = "inventorySystemRef";
    private static final String SYSTEM_REF_ID = "inventorySystemRef.id";


    public StorageLocationDao() {
        super(StorageLocation.class, COLLECTION_NAME, StorageLocationRef.class, ALLOW_DELETE);
    }

    public StorageLocation getRootStorageLocation(String inventorySystemId){
        Query<StorageLocation> query = getQuery();
        // TODO update data elements refs
        query.field(INVENTORY_SYSTEM_REF_ID).equal(inventorySystemId);
        query.field(PARENT_ID).equal(null);
        return query.get();
    }

    public List<StorageLocation> getStorageLocationsByAncestry(String parentId) {
        Query<StorageLocation> query = getQuery();
        query.field(ANCESTRY).contains(parentId);
        query.field(ALLOW_ITEM_STORAGE).equal(true);
        query.order(NAME);
        return query.asList();
    }

    public List<StorageLocation> getStorageLocationsManagedBy(String orgId) {
        Query<StorageLocation> query = getQuery();
       // query.field(MANAGING_SYSTEM_REFS_ID).equal(orgId);
        query.field(SYSTEM_REF_ID).equal(orgId);
        query.order(HIERARCHY);
        return query.asList();
    }

    public List<StorageLocation> getStorageLocationsByInventorySystemId(String inventorySystemId) {
        Query<StorageLocation> query = getQuery();
        query.field(INVENTORY_SYSTEM_REF_ID).equal(inventorySystemId);
        query.order(NAME);
        return query.asList();
    }

    public List<StorageLocation> getStorageLocationsByParentId(String parentId) {
        Query<StorageLocation> query = getQuery();
        query.field(PARENT_ID).equal(parentId);
        query.order(NAME);
        return query.asList();
    }

    public List<StorageLocation> getAllowedStorageLocations(String inventorySystemId, String parentId) {
        Query<StorageLocation> query = getQuery();
        query.field(ANCESTRY).contains(parentId);
        /* query.and(query.or(
                query.field(MANAGING_SYSTEM_REFS_ID).equal(inventorySystemId),
                query.field(MANAGING_SYSTEM_REFS).doesNotExist(),
                query.field(MANAGING_SYSTEM_REFS).isEmpty()
                ),
                query.field(PARENT_ID).notEqual(null),
                query.field(ALLOW_ITEM_STORAGE).equal(true)); */
        query.and(query.field(INVENTORY_SYSTEM_REF_ID).equal(inventorySystemId),
                  query.field(PARENT_ID).notEqual(null),
                  query.field(ALLOW_ITEM_STORAGE).equal(true));
        return query.asList();
    }

    public List<StorageLocation> getOpenStorageLocationsByInventorySystemId(String inventorySystemId) {
        Query<StorageLocation> query = getQuery();
        query.field(INVENTORY_SYSTEM_REF_ID).equal(inventorySystemId);
        query.field(PARENT_ID).notEqual(null);
        /*query.and(query.or(
                query.field(MANAGING_SYSTEM_REFS).doesNotExist(),
                query.field(MANAGING_SYSTEM_REFS).isEmpty()
        ));*/
        query.field(ALLOW_ITEM_STORAGE).equal(true);
        query.field(ACTIVE).equal(true);
        query.order(NAME);
        return query.asList();
    }

    public int updateSystemRef(InventorySystemRef ref) {
        Query<StorageLocation> query = getQuery();
        query.criteria(SYSTEM_REF_ID).equal(ref.id);
        UpdateOperations<StorageLocation> updateOperations = getDatabaseOperation();
        updateOperations.set(SYSTEM_REF, ref);
        return update(query, updateOperations);
    }

    public int updateLocationTypeRef(LocationTypeRef ref) {
        Query<StorageLocation> query = getQuery();
        query.criteria(LOCATION_TYPE_REF_ID).equal(ref.id);
        UpdateOperations<StorageLocation> updateOperations = getDatabaseOperation();
        updateOperations.set(LOCATION_TYPE_REF, ref);
        return update(query, updateOperations);
    }

  /*  public void updateManagingSystemRefs(InventorySystemRef ref) {
        Query<StorageLocation> query = getQuery();
        query.criteria(MANAGING_SYSTEM_REFS_ID).equal(ref.id);
        updateArrayRefs(MANAGING_SYSTEM_REFS, ref);
    } */
}
