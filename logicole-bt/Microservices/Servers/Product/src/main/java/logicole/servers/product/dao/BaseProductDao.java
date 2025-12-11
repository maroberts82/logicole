package logicole.servers.product.dao;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.servers.persistence.BaseMongoDao;

import java.util.List;

public abstract class BaseProductDao<T extends PersistedEntity> extends BaseMongoDao<T> {

    private static final String DBNAME = "dmlesCatalog";

    public BaseProductDao(Class<T> classType, String collectionName) {
        super(classType, DBNAME, collectionName, false);
    }

    public BaseProductDao(Class<T> classType, String collectionName, boolean allowDelete) {
        super(classType, DBNAME, collectionName, allowDelete);
    }

    public List<String> getDistinct(String fieldName) {
        return distinctWhereExists(String.class, fieldName);
    }
}