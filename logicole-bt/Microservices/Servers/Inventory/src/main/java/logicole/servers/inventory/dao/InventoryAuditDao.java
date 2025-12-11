package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.Audit.InventoryAudit;
import logicole.common.datamodels.inventory.Audit.InventoryAuditRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class InventoryAuditDao extends BaseInventoryDao<InventoryAudit> {

    private static final String COLLECTION_NAME = "InventoryAudit";
    private static final boolean ALLOW_DELETE = false;

    public InventoryAuditDao() { super(InventoryAudit.class, COLLECTION_NAME, InventoryAuditRef.class, ALLOW_DELETE);
    }

    public List<InventoryAudit> getAuditsByInventorySystemId(String inventorySystemId) {
        Query<InventoryAudit> query = getQuery();
        // TODO rename db property, fix refs
        query.field("inventoryOwnerRef.id").equal(inventorySystemId);
        return query.asList();
    }

    public InventoryAudit getLatestAuditByControlNumber() {
        Query<InventoryAudit> query = getQuery();
        query.order(Sort.descending("controlNumber")); //.limit(1);
        return query.get();
    }
}
