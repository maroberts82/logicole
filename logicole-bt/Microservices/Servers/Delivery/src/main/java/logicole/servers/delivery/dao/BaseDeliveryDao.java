package  logicole.servers.delivery.dao;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.servers.persistence.BaseMongoDao;


public abstract class BaseDeliveryDao<T extends PersistedEntity> extends BaseMongoDao<T>
{

    public static final String DBNAME = "delivery";

    public BaseDeliveryDao(Class<T> persistentClass, String collectionName) {
        super(persistentClass, DBNAME, collectionName );
    }

    /*public BaseDeliveryDao(Class<T> persistentClass, References ref) {
        super(persistentClass, DBNAME, ref);
    }*/

    public BaseDeliveryDao(Class<T> persistentClass, String collectionName, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, allowDelete);
    }
}
