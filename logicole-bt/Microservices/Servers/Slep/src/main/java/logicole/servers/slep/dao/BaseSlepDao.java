package logicole.servers.slep.dao;

import static com.mongodb.client.model.Filters.eq;

import javax.inject.Inject;

import org.bson.types.ObjectId;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.persistence.BaseMongoDao;

public abstract class BaseSlepDao<T extends PersistedEntity, PK> extends BaseMongoDao<T> {
	
	private static final String DBNAME = "dmlesSlep";
	@Inject
	private RequestData requestData;
	
	
	public BaseSlepDao(Class<T> persistentClass, String collectionName) {
		super(persistentClass, DBNAME, collectionName, true);
	}
	
    public <U extends ReferenceObject> BaseSlepDao(Class<T> persistentClass, String collectionName, Class<U> refClassType, boolean allowDelete) {
		super(persistentClass, DBNAME, collectionName, refClassType, allowDelete);
    }

	String getCurrentUserFullName() {
		return requestData.getCurrentUserRef().fullName;
	}

}
