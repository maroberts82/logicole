package logicole.servers.slep.dao;

import logicole.common.datamodels.slep.SlepLotStatus;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import org.bson.Document;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class LotStatusDao extends BaseSlepDao<SlepLotStatus, String> {
	
	private static final String COLLECTION_NAME = "SlepLotStatus";
	
	public LotStatusDao() {
		super(SlepLotStatus.class, COLLECTION_NAME);
	}
	
	public List<SlepLotStatus> getLotStatuses() {
		Query<SlepLotStatus> query = getQuery();
		addDefaultSort(query);
		
		return query.asList();
	}

	public SlepLotStatus getLotStatusById(String id) {
		return findById(id);
	}

	public SlepLotStatus getLotStatusByCode(String statusCode) {
		Query<SlepLotStatus> query = getQuery();
		query.field("statusCode").equal(statusCode);
		
		return query.get(new Document("statusCode", statusCode));
	}
	
	public List<SlepLotStatus> getLotStatusesByIsFdaStatus(boolean isFdaStatus) {
		Query<SlepLotStatus> query = getQuery();
		query.field("isFdaStatus").equal(isFdaStatus);
		addDefaultSort(query);
		
		return query.asList();
	}

	public List<SlepLotStatus> getStatusListByInventoryEligibility(boolean isInventoried) {
		Query<SlepLotStatus> query = getQuery();
		query.field("isInventoried").equal(isInventoried);
		addDefaultSort(query);
		
		return query.asList();
	}
	
	private void addDefaultSort(Query<SlepLotStatus> query) {
		query.order( Sort.ascending("statusDescription") );
	}
}
