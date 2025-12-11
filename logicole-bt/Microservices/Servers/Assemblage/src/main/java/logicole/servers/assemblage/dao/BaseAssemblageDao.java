package logicole.servers.assemblage.dao;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.servers.persistence.BaseMongoDao;

public abstract class BaseAssemblageDao<T extends PersistedEntity> extends BaseMongoDao<T> {

    private static final String DBNAME = "assemblage";

    public BaseAssemblageDao(Class<T> persistentClass, String collectionName) {
        super(persistentClass, DBNAME, collectionName);
    }

    public BaseAssemblageDao(Class<T> persistentClass, String collectionName, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, allowDelete);
    }

    public <U extends ReferenceObject> BaseAssemblageDao(Class<T> persistentClass, String collectionName, Class<U> refClass) {
        super(persistentClass, DBNAME, collectionName, refClass);
    }

    public <U extends ReferenceObject> BaseAssemblageDao(Class<T> persistentClass, String collectionName, Class<U> refClass, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, refClass, allowDelete);
    }
}
