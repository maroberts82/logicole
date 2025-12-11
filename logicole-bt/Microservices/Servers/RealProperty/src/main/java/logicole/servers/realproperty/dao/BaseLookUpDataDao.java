package logicole.servers.realproperty.dao;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.servers.persistence.BaseMongoDao;
import logicole.common.servers.persistence.query.Query;

public class BaseLookUpDataDao<T extends PersistedEntity> extends BaseMongoDao<T> {

    private static final String DBNAME = "dmlesRealProperty";

    public BaseLookUpDataDao(Class<T> persistentClass, String collectionName) {
        super(persistentClass, DBNAME, collectionName);
    }

    public BaseLookUpDataDao(Class<T> persistentClass, String collectionName, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, allowDelete);
    }

    public <U extends ReferenceObject> BaseLookUpDataDao(Class<T> persistentClass, String collectionName, Class<U> refClass) {
        super(persistentClass, DBNAME, collectionName, refClass);
    }

    public <U extends ReferenceObject> BaseLookUpDataDao(Class<T> persistentClass, String collectionName, Class<U> refClass, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, refClass, allowDelete);
    }


    public T findByUniqueField(String field, String value) {
        Query<T> query = this.getQuery();
        query.field(field).equalIgnoreCase(value);
        return query.get();
    }
}
