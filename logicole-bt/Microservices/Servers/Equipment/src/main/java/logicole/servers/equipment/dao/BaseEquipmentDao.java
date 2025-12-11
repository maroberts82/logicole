package logicole.servers.equipment.dao;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.servers.persistence.BaseMongoDao;

public abstract class BaseEquipmentDao<T extends PersistedEntity>
        extends BaseMongoDao<T> {

    private static final String DBNAME = "dmlesEquipment";

    public BaseEquipmentDao(Class<T> persistentClass, String collectionName) {
        super(persistentClass, DBNAME, collectionName);
    }

    public BaseEquipmentDao(Class<T> persistentClass, String collectionName, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, allowDelete);
    }

    public <U extends ReferenceObject> BaseEquipmentDao(Class<T> persistentClass, String collectionName, boolean allowDelete, Class<U> refClassType) {
        super(persistentClass, DBNAME, collectionName, refClassType, allowDelete);
    }
}
