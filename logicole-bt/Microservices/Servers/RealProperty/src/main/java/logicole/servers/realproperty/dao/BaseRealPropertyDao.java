package logicole.servers.realproperty.dao;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.servers.persistence.BaseMongoDao;
import logicole.common.servers.persistence.query.Query;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.stream.Collectors;

public abstract class BaseRealPropertyDao<T extends PersistedEntity>
        extends BaseMongoDao<T> {

    private static final String DBNAME = "dmlesRealProperty";

    public BaseRealPropertyDao(Class<T> persistentClass, String collectionName) {
        super(persistentClass, DBNAME, collectionName);
    }

    public BaseRealPropertyDao(Class<T> persistentClass, String collectionName, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, allowDelete );
    }

    public <U extends ReferenceObject> BaseRealPropertyDao(Class<T> persistentClass, String collectionName, Class<U> refClass) {
        super(persistentClass, DBNAME, collectionName, refClass);
    }

    public <U extends ReferenceObject> BaseRealPropertyDao(Class<T> persistentClass, String databaseName, String collectionName, Class<U> refClass) {
        super(persistentClass, DBNAME, collectionName, refClass);
    }

    public <U extends ReferenceObject> BaseRealPropertyDao(Class<T> persistentClass, String databaseName, String collectionName, Class<U> refClass, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, refClass, allowDelete);
    }

    public Query<T> getQueryByIds(List<String> ids) {
        List<ObjectId> objIds = ids.stream().map(ObjectId::new).collect(Collectors.toList());

        Query<T> query = getQuery();
        query.field("_id").in(objIds);

        return query;
    }
}
