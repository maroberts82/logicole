
package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.Audit.AuditType;
import logicole.common.datamodels.inventory.Audit.AuditTypeRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class AuditTypeDao extends BaseInventoryDao<AuditType> {

    private static final String COLLECTION_NAME = "AuditType";
    private static final boolean ALLOW_DELETE = false;


    public AuditTypeDao() { super(AuditType.class, COLLECTION_NAME, AuditTypeRef.class, ALLOW_DELETE);
    }

    public AuditType getTypeByName(String statusName) {
        Query<AuditType> query = getQuery();
        query.field("name").equal(statusName);
        return query.get();
    }

}