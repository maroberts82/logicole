package logicole.servers.asset.dao;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.servers.persistence.BaseMongoDao;
import logicole.common.servers.persistence.query.Query;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.stream.Collectors;

public abstract class BaseAssetDao<T extends PersistedEntity> extends BaseMongoDao<T> {
    
    private static final String DBNAME = "asset";
    
    public BaseAssetDao(Class<T> persistentClass, String collectionName, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, allowDelete);
    }
    
    public <U extends ReferenceObject> BaseAssetDao(Class<T> persistentClass, String collectionName, Class<U> refClass, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, refClass, allowDelete);
    }

    Query<T> getQueryByIds(List<String> ids) {
        List<ObjectId> objIds = ids.stream().map(ObjectId::new).collect(Collectors.toList());

        Query<T> query = getQuery();
        query.field("_id").in(objIds);

        return query;
    }
    
}
