package logicole.servers.communications.dao;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.servers.persistence.BaseMongoDao;

public abstract class BaseCommunicationsDao<T extends PersistedEntity> extends BaseMongoDao<T> {

    private static final String DBNAME = "dmlesCommunications";

    public BaseCommunicationsDao(Class<T> persistentClass, String collectionName) {
        super(persistentClass, DBNAME, collectionName);
    }

    public BaseCommunicationsDao(Class<T> persistentClass, String collectionName, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, allowDelete);
    }

    public <U extends ReferenceObject> BaseCommunicationsDao(Class<T> persistedClass,
                                                             String collectionName,
                                                             Class<U> refClass) {
        super(persistedClass, DBNAME, collectionName, refClass);
    }

    public <U extends ReferenceObject> BaseCommunicationsDao(Class<T> persistedClass,
                                                             String collectionName,
                                                             Class<U> refClass,
                                                             boolean allowDelete) {
        super(persistedClass, DBNAME, collectionName, refClass, allowDelete);
    }
}