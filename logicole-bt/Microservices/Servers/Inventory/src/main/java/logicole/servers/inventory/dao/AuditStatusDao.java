package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.Audit.AuditStatus;
import logicole.common.datamodels.inventory.Audit.AuditStatusRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class AuditStatusDao extends BaseInventoryDao<AuditStatus> {

    private static final String COLLECTION_NAME = "AuditStatus";
    private static final boolean ALLOW_DELETE = false;

    public AuditStatusDao() { super(AuditStatus.class, COLLECTION_NAME, AuditStatusRef.class, ALLOW_DELETE);
    }

    public AuditStatus getStatusByName(String statusName) {
        Query<AuditStatus> query = getQuery();
        query.field("name").equal(statusName);
        return query.get();
    }
}
