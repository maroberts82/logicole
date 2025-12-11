package logicole.servers.filemanager.dao;


import logicole.common.datamodels.PersistedEntity;
import logicole.common.servers.persistence.BaseMongoDao;


public abstract class BaseFileManagerDao<T extends PersistedEntity>
        extends BaseMongoDao<T> {

    private static final String DBNAME = "dmlesFilemanager";

    BaseFileManagerDao(Class<T> persistentClass, String collectionName) {
        super(persistentClass, DBNAME, collectionName);
    }

    public BaseFileManagerDao(Class<T> persistentClass, String collectionName, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, allowDelete );
    }
}