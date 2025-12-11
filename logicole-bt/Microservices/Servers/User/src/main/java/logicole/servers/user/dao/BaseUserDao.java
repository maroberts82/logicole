package logicole.servers.user.dao;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.servers.persistence.BaseMongoDao;

public abstract class BaseUserDao<T extends PersistedEntity> extends BaseMongoDao<T> {

    private static final String DBNAME = "dmlesUser";

    public BaseUserDao(Class<T> persistentClass, String collectionName) {
        super(persistentClass, DBNAME, collectionName);
    }


    public BaseUserDao(Class<T> persistentClass, String collectionName, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, allowDelete);
    }

    public <U extends ReferenceObject> BaseUserDao(Class<T> persistenceClass, String collectionName, Class<U> refClass) {
        super(persistenceClass, DBNAME, collectionName, refClass);
    }

    public <U extends ReferenceObject> BaseUserDao(Class<T> persistenceClass, String collectionName,
                                                   Class<U> refClass, boolean allowDelete) {
        super(persistenceClass, DBNAME, collectionName, refClass, allowDelete);
    }

}
