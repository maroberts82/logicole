package logicole.servers.inventory.dao;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.servers.persistence.BaseMongoDao;

public abstract class BaseInventoryDao<T extends PersistedEntity> extends BaseMongoDao<T> {

    private static final String DBNAME = "inventory";
    private static final boolean ALLOW_DELETE = false;
    

    public BaseInventoryDao(Class<T> persistentClass, String collectionName) {
        super(persistentClass, DBNAME, collectionName, ALLOW_DELETE);
    }
    
    public BaseInventoryDao(Class<T> persistentClass, String collectionName, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, allowDelete);
    }

    public <U extends ReferenceObject> BaseInventoryDao(Class<T> persistentClass, String collectionName, Class<U> refClass) {
        super(persistentClass, DBNAME, collectionName, refClass);
    }
    
    public <U extends ReferenceObject> BaseInventoryDao(Class<T> persistentClass, String collectionName, Class<U> refClass, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, refClass, ALLOW_DELETE);
    }
}
