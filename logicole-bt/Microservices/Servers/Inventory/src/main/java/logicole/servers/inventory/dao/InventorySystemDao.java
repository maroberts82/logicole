package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.InventorySystem;
import logicole.common.datamodels.inventory.InventorySystemRef;
import logicole.common.datamodels.inventory.StorageLocationRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.List;
import java.util.Locale;

@Dependent
public class InventorySystemDao extends BaseInventoryDao<InventorySystem> {

    private static final String COLLECTION_NAME = "InventorySystem";
    private static final String ANCESTRY = "nodeRef.ancestry";
    private static final String ORGANIZATION_ID = "nodeRef.id";
    private static final String NODE_REF = "nodeRef";

    private static final String DEFAULT_STORAGE_LOCATION_REF_ID = "defaultLocationRef.id";
    private static final String DEFAULT_STORAGE_LOCATION_REF = "defaultLocationRef";
    private static final String SYSTEM_TYPE = "systemType";
    private static final String STORAGE_TYPE = "STORAGE";

    public InventorySystemDao() {
        super(InventorySystem.class, COLLECTION_NAME, InventorySystemRef.class);
    }

    public InventorySystem getSystemByCurrentNodeId(String currentOrgId) {
        Query<InventorySystem> query = getQuery();
        query.field(ORGANIZATION_ID).equal(currentOrgId);
        return query.get();
    }


    public List<InventorySystem> getInventorySystemsByNodeAncestry(String parentNodeId) {
        Query<InventorySystem> query = getQuery();
        query.field(ANCESTRY).contains(parentNodeId);
        query.field(SYSTEM_TYPE).notEqual(STORAGE_TYPE);
        return query.asList();
    }

    public List<InventorySystem> getInventorySystemsByNodeAncestryAndStatus(String parentNodeId, String status) {
        Query<InventorySystem> query = getQuery();
        query.field(ANCESTRY).contains(parentNodeId);
        if (status.toLowerCase(Locale.ENGLISH).equals("active")) {
            query.field("isActive").equal(true);
        } else if (status.toLowerCase(Locale.ENGLISH).equals("inactive")) {
            query.field("isActive").equal(false);
        }
        query.field(SYSTEM_TYPE).notEqual(STORAGE_TYPE);
        return query.asList();
    }

    public List<InventorySystem> getInventorySystemsByNodeAncestryExcludeParent(String parentNodeId) {
        Query<InventorySystem> query = getQuery();
        query.field(ANCESTRY).contains(parentNodeId);
        query.field(ORGANIZATION_ID).notEqual(parentNodeId);
        return query.asList();
    }

    public boolean hasParentInventorySystem(List<String> ancestryList, String childOrganizationId) {
        Query<InventorySystem> query = getQuery();
        query.field(ORGANIZATION_ID).in(ancestryList);
        query.field(ORGANIZATION_ID).notEqual(childOrganizationId);
        return query.count() > 0;
    }

    public InventorySystem getParentInventorySystem(List<String> ancestryList, String childOrganizationId) {
        Query<InventorySystem> query = getQuery();
        query.field(ORGANIZATION_ID).in(ancestryList);
        query.field(ORGANIZATION_ID).notEqual(childOrganizationId);
        query.field(SYSTEM_TYPE).equal(STORAGE_TYPE);

        return query.get();
    }

    public boolean isRootInventorySystem(String nodeId) {
        Query<InventorySystem> query = getQuery();
        query.field(ORGANIZATION_ID).equal(nodeId);
        query.field(SYSTEM_TYPE).equal(STORAGE_TYPE);
        return query.count() > 0;
    }

    public InventorySystem getRootInventorySystem(List<String> ancestry) {
        Query<InventorySystem> query = getQuery();
        query.field(ORGANIZATION_ID).in(ancestry);
        query.field(SYSTEM_TYPE).equal(STORAGE_TYPE);
        return query.get();
    }

    public int updateSystemNodeRef(OrganizationRef organizationRef) {
        Query<InventorySystem> organizationRefQuery = getQuery();
        organizationRefQuery.criteria(ORGANIZATION_ID).equal(organizationRef.id);
        UpdateOperations<InventorySystem> organizationRefOps = getDatabaseOperation();
        organizationRefOps.set(NODE_REF, organizationRef);
        return update(organizationRefQuery, organizationRefOps);
    }

    public int updateDefaultStorageLocationRef(StorageLocationRef storageLocationRef) {
        Query<InventorySystem> query = getQuery();
        query.criteria(DEFAULT_STORAGE_LOCATION_REF_ID).equal(storageLocationRef.id);
        UpdateOperations<InventorySystem> udpateOperation = getDatabaseOperation();
        udpateOperation.set(DEFAULT_STORAGE_LOCATION_REF, storageLocationRef);
        return update(query, udpateOperation);
    }


}
