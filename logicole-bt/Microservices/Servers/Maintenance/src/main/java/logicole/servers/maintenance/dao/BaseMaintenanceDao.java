package logicole.servers.maintenance.dao;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.servers.persistence.BaseMongoDao;

public abstract class BaseMaintenanceDao<T extends PersistedEntity> extends BaseMongoDao<T> {

    private static final String DBNAME = "maintenance";

    protected BaseMaintenanceDao(Class<T> persistentClass, String collectionName, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, allowDelete);
    }

    protected <U extends ReferenceObject> BaseMaintenanceDao(Class<T> persistentClass, String collectionName, Class<U> refClass, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, refClass, allowDelete);
    }

}
