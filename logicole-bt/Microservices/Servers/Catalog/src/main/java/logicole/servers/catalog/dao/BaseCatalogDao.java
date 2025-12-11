package logicole.servers.catalog.dao;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.servers.persistence.BaseMongoDao;


public abstract class BaseCatalogDao<T extends PersistedEntity> extends BaseMongoDao<T>
{

    private static final String DBNAME = "catalog";

    public BaseCatalogDao(Class<T> persistentClass, String collectionName) {
        super(persistentClass, DBNAME, collectionName );
    }

    public BaseCatalogDao(Class<T> persistentClass, String collectionName, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, allowDelete);
    }

    public <U extends ReferenceObject> BaseCatalogDao(Class<T> persistentClass, String collectionName, Class<U> refClass) {
        super(persistentClass, DBNAME, collectionName, refClass);
    }

}
