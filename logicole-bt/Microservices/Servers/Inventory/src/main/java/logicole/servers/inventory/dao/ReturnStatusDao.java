package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.Return.ReturnStatus;
import logicole.common.datamodels.inventory.Return.ReturnStatusRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class ReturnStatusDao extends BaseInventoryDao<ReturnStatus> {

    private static final String COLLECTION_NAME = "ReturnStatus";
    private static final boolean ALLOW_DELETE = false;
    
    public ReturnStatusDao() {
        super(ReturnStatus.class, COLLECTION_NAME, ReturnStatusRef.class, ALLOW_DELETE);
    }

    public ReturnStatus getStatusByName(String statusName) {
        Query<ReturnStatus> query = getQuery();
        query.field("name").equal(statusName);
        return query.get();
    }

}
