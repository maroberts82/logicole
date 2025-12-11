package logicole.servers.abi.dao;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.servers.persistence.BaseMongoDao;

public abstract class BaseAbiDao<T extends PersistedEntity> extends BaseMongoDao<T> {

    private static final String DBNAME = "enterpriseCatalog";


    public BaseAbiDao(Class<T> classType, String collectionName) {
        super(classType, DBNAME, collectionName, true);
    }

    public <U extends ReferenceObject> BaseAbiDao(Class<T> classType, String collectionName, Class<U> refClass, boolean allowDelete) {
        super(classType, DBNAME, collectionName, refClass,allowDelete);
    }

    public BaseAbiDao(Class<T> classType, String DBName, String collectionName) {
        super(classType, DBName, collectionName, true);
    }

    public BaseAbiDao(Class<T> classType, String collectionName, boolean allowDelete) {
        super(classType, DBNAME, collectionName, allowDelete);
    }

    public T insertNewRecord(T t) {

        insert(t);

        t.get_isDeleted(); // If _isDeleted was set to null prior to insert, set it back to default

        return t;
    }

    public T insertNewRecord(T t, boolean generateId) {

        insert(t, generateId);

        t.get_isDeleted(); // If _isDeleted was set to null prior to insert, set it back to default

        return t;
    }
}

