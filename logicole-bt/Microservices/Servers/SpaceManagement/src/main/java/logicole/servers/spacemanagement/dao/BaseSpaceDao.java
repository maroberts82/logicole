package logicole.servers.spacemanagement.dao;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.space.ERoomDiscrepancyTypeData;
import logicole.common.servers.persistence.BaseMongoDao;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.stream.Collectors;

public abstract class BaseSpaceDao<T extends PersistedEntity> extends BaseMongoDao<T> {

    private static final String DBNAME = "spaceManagement";
    private static final String ID_FIELD = "_id";

    public BaseSpaceDao(Class<T> persistentClass, String collectionName) {
        super(persistentClass, DBNAME, collectionName);
    }


    public BaseSpaceDao(Class<T> persistentClass, String collectionName, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, allowDelete);
    }

    public <U extends ReferenceObject> BaseSpaceDao(Class<T> persistenceClass, String collectionName, Class<U> refClass) {
        super(persistenceClass, DBNAME, collectionName, refClass);
    }

    public <U extends ReferenceObject> BaseSpaceDao(Class<T> persistenceClass, String collectionName,
                                                    Class<U> refClass, boolean allowDelete) {
        super(persistenceClass, DBNAME, collectionName, refClass, allowDelete);
    }

    public T findByConstant(String constant) {
        Query<T> query = getQuery();
        query.field("constant").equal(constant);
        return query.get();
    }
    
    public T findByUniqueField(String field, String value) {
        Query<T> query = this.getQuery();
        query.field(field).equalIgnoreCase(value);
        return query.get();
    }
    
    public DeleteResult deleteAllRecords() {
    	return deleteMany(new Document());
	}
    
    public Query<T> getQueryByIds(List<String> ids) {
		List<ObjectId> objIds = ids.stream().map(ObjectId::new).collect(Collectors.toList());
		
		Query<T> query = getQuery();
		query.field("_id").in(objIds);
		
		return query;
	}

    public T findAndAppendToList(String id, String field, String message) {
        Query<T> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<T> op = getDatabaseOperation();
        op.push(field, message);

        return findOneAndUpdate(query, op);
    }

    public T findAndUpdateField(String id, String field, Object value) {
        Query<T> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));
        UpdateOperations<T> op = getDatabaseOperation();
        op.set(field, value);

        return findOneAndUpdate(query, op);
    }
}
