package logicole.servers.realpropertysection.dao;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.servers.persistence.BaseMongoDao;
import logicole.common.servers.persistence.query.Query;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.stream.Collectors;

public abstract class BaseSectionDao<T extends PersistedEntity> extends BaseMongoDao<T> {

    private static final String DBNAME = "realPropertySection";

    public BaseSectionDao(Class<T> persistentClass, String collectionName) {
        super(persistentClass, DBNAME, collectionName);
    }


    public BaseSectionDao(Class<T> persistentClass, String collectionName, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, allowDelete);
    }

    public <U extends ReferenceObject> BaseSectionDao(Class<T> persistenceClass, String collectionName, Class<U> refClass) {
        super(persistenceClass, DBNAME, collectionName, refClass);
    }

    public <U extends ReferenceObject> BaseSectionDao(Class<T> persistenceClass, String collectionName,
                                                      Class<U> refClass, boolean allowDelete) {
        super(persistenceClass, DBNAME, collectionName, refClass, allowDelete);
    }


    public T findByUniqueField(String field, String value) {
        Query<T> query = this.getQuery();
        query.field(field).equalIgnoreCase(value);
        return query.get();
    }

    Query<T> getQueryByIds(List<String> ids) {
        List<ObjectId> objIds = ids.stream().map(ObjectId::new).collect(Collectors.toList());

        Query<T> query = getQuery();
        query.field("_id").in(objIds);

        return query;
    }
}
