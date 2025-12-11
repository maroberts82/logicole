package logicole.servers.slep.dao;

import java.util.Collections;
import java.util.List;

import javax.enterprise.context.Dependent;

import org.bson.Document;

import com.mongodb.BasicDBObject;

import logicole.common.datamodels.slep.APIFetchListFilter;
import logicole.common.datamodels.slep.SlepDodaac;
import logicole.common.servers.persistence.query.Query;

@Dependent
public class DodaacDao extends BaseSlepDao<SlepDodaac, String> {
	
	private static final String COLLECTION_NAME = "SlepDodaac";
	
	private static final String CUSTOMER_ID_PATH = "customerId";
	private static final String DODAAC_ID_PATH = "dodaacId";
    private static final String FIELD_ISLOGICOLEINVENTORY = "isLogicoleInventory";

	public DodaacDao() {
		super(SlepDodaac.class, COLLECTION_NAME);
	}

	public List<SlepDodaac> getDodaacs(APIFetchListFilter filter, List<String> dodaacIds) {
		Query<SlepDodaac> query =  getQuery(); 
		if (dodaacIds!=null) {
			query.field(DODAAC_ID_PATH).in(dodaacIds);
		}
		
		if (filter==null) {
			return query.asList();
		}
		
		return DaoUtil.getEntityListWithFilter(filter, query);
	}

	public SlepDodaac getDodaacById(String id) {
		return findById(id);
	}

	public SlepDodaac getDodaacByDodaacId(String dodaacId) {
		Query<SlepDodaac> query =  getQuery();
		return query.get(new Document(DODAAC_ID_PATH, dodaacId));
	}

	
	public List<SlepDodaac> getDodaacsByIds(List<String> ids) {
		return findByIds(ids);
	}

	public List<String> getServices(Boolean isLogicoleInventory) {
		Query<SlepDodaac> query =  getQuery(); 
		BasicDBObject bdo = new BasicDBObject(CUSTOMER_ID_PATH, new BasicDBObject("$ne", null));
		
		if (isLogicoleInventory != null) {
			bdo.append(FIELD_ISLOGICOLEINVENTORY, isLogicoleInventory);
		}
		
		List<String> serviceList = query.distinct(CUSTOMER_ID_PATH, bdo);
		Collections.sort(serviceList);
		return serviceList;
	}


	public List<SlepDodaac> getDodaacsByCustomerId(String customerId, APIFetchListFilter filter) {
		Query<SlepDodaac> query =   getQuery(); 
		query.field(CUSTOMER_ID_PATH).equal(customerId);
		
		if (filter==null) {
			return query.asList();
		}
		
		return DaoUtil.getEntityListWithFilter(filter, query);
	}
}
