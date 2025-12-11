package logicole.servers.order.dao;

import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.servers.persistence.BaseMongoDao;
import logicole.common.datamodels.PersistedEntity;


public abstract class BaseOrderDao<T extends PersistedEntity> extends BaseMongoDao<T> {

    private static final String DBNAME = "order";

    public BaseOrderDao(Class<T> persistentClass, String collectionName) {
        super(persistentClass, DBNAME, collectionName);
    }

    public <U extends ReferenceObject> BaseOrderDao(Class<T> persistentClass, String collectionName, Class<U> refClassType) {
        super(persistentClass, DBNAME, collectionName, refClassType);
    }

}
