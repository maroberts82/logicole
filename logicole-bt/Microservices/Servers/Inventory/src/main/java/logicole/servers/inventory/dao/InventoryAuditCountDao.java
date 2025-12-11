package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.Audit.InventoryAuditCount;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class InventoryAuditCountDao extends BaseInventoryDao<InventoryAuditCount> {

    public static final boolean ALLOW_DELETE = false;
    private static final String COLLECTION_NAME = "InventoryAuditCount";

    public InventoryAuditCountDao() {
        super(InventoryAuditCount.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<InventoryAuditCount> getCountsByAudit(String auditId) {
        Query<InventoryAuditCount> query = getQuery();
        query.field("invAuditRef.id").equal(auditId);
        query.field("isActive").equal(true);
        return query.asList();
    }

    public List<InventoryAuditCount> getCountListByAudit(String auditId) {
        Query<InventoryAuditCount> query = getQuery();
        query.field("invAuditRef.id").equal(auditId);
        query.field("reasearchRequired").equal(false);
        query.field("countComplete").equal(false);
        query.field("isActive").equal(true);
        return query.asList();
    }

    public List<InventoryAuditCount> getCountListByStorageLocation(String auditId, String storageLocationRefId) {
        // TODO is this valid? If so change to storageLocationRef
        Query<InventoryAuditCount> query = getQuery();
        query.field("invAuditRef.id").equal(auditId);
        query.field("locationRef.id").equal(storageLocationRefId);
        query.field("researchRequired").equal(false);
        query.field("countComplete").equal(false);
        query.field("isActive").equal(true);
        return query.asList();
    }

    public List<InventoryAuditCount> getResearchListByAudit(String auditId) {
        Query<InventoryAuditCount> query = getQuery();
        query.field("invAuditRef.id").equal(auditId);
        query.field("researchRequired").equal(true);
        query.field("countComplete").equal(false);
        query.field("isActive").equal(true);
        return query.asList();
    }

    public List<InventoryAuditCount> getResearchListByStorageLocation(String auditId, String storageLocationRefId) {
        // TODO is this valid? If so change to storageLocationRef
        Query<InventoryAuditCount> query = getQuery();
        query.field("invAuditRef.id").equal(auditId);
        query.field("locationRef.id").equal(storageLocationRefId);
        query.field("researchRequired").equal(true);
        query.field("countComplete").equal(false);
        query.field("isActive").equal(true);
        return query.asList();
    }

    public List<InventoryAuditCount> getFinalizeListByAudit(String auditId) {
        Query<InventoryAuditCount> query = getQuery();
        query.field("invAuditRef.id").equal(auditId);
        query.field("isActive").equal(true);
        return query.asList();
    }

}
