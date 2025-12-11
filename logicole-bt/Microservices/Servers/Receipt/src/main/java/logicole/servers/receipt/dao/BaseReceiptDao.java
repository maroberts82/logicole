package logicole.servers.receipt.dao;

import logicole.common.servers.persistence.BaseMongoDao;
import logicole.common.datamodels.PersistedEntity;


public abstract class BaseReceiptDao<T extends PersistedEntity> extends BaseMongoDao<T> {

    private static final String DBNAME = "receipt";

    public BaseReceiptDao(Class<T> persistentClass, String collectionName) {
        super(persistentClass, DBNAME, collectionName);
    }

    public BaseReceiptDao(Class<T> persistentClass, String collectionName, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, allowDelete);
    }


}
