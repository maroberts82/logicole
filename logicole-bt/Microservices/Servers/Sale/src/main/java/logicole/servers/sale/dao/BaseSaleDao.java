package logicole.servers.sale.dao;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.servers.persistence.BaseMongoDao;


public abstract class BaseSaleDao<T extends PersistedEntity> extends BaseMongoDao<T>
       {

    private static final String DBNAME = "sale";

    public BaseSaleDao(Class<T> persistentClass, String collectionName) {
        super(persistentClass, DBNAME, collectionName );
    }

    public <U extends ReferenceObject>  BaseSaleDao(Class<T> persistentClass, String collectionName, Class<U> refClass) {
        super(persistentClass, DBNAME, collectionName, refClass);
    }

    public BaseSaleDao(Class<T> persistentClass, String collectionName, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, allowDelete);
    }
}
