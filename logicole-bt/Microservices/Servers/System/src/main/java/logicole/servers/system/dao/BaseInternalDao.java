package logicole.servers.system.dao;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.servers.persistence.BaseMongoDao;

public abstract class BaseInternalDao<T extends PersistedEntity> extends BaseMongoDao<T> {

    private static final String DBNAME = "dmlesInternal";

    public BaseInternalDao(Class<T> persistentClass, String collectionName) {
        super(persistentClass, DBNAME, collectionName);
    }

    public BaseInternalDao(Class<T> persistentClass, String collectionName, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, allowDelete );
    }

}
