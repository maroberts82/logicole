package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.Return.ReturnType;
import logicole.common.datamodels.inventory.Return.ReturnTypeRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class ReturnTypeDao extends BaseInventoryDao<ReturnType> {
    
    private static final String COLLECTION_NAME = "ReturnType";
    private static final boolean ALLOW_DELETE = false;

    public ReturnTypeDao() {
        super(ReturnType.class, COLLECTION_NAME, ReturnTypeRef.class, false);
    }

    public ReturnType getReturnTypeByName(String typeName) {
        Query<ReturnType> query = getQuery();
        query.field("name").equal(typeName);
        return query.get();
    }
}
