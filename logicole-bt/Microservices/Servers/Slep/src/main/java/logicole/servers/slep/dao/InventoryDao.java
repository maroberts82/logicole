package logicole.servers.slep.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.enterprise.context.Dependent;

import org.bson.Document;

import logicole.common.datamodels.slep.APIFetchListFilter;
import logicole.common.datamodels.slep.SlepInventory;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

@Dependent
public class InventoryDao extends BaseSlepDao<SlepInventory, String> {

	private static final String COLLECTION_NAME = "SlepInventory";
	
	private static final String DODAAC_ID_PATH = "slepDodaacRef.dodaacId";
	private static final String UPDATED_BY_PATH = "updatedBy";
	private static final String UPDATED_DATE_PATH = "updatedDate";
	private static final String CERTIFIED_BY_PATH = "certifiedBy";
	private static final String CERTIFIED_DATE_PATH = "certifiedDate";
	private static final String LOT_NUMBERS_PATH = "slepLotNumbers";
	private static final String LOT_ID_PATH = LOT_NUMBERS_PATH + ".id";
	private static final String LOT_QTY_PATH = LOT_NUMBERS_PATH + ".ohQuantity";
	private static final String LOT_COMMENT_PATH = LOT_NUMBERS_PATH + ".comment";
	private static final String LOT_UPDATE_DATE_PATH = LOT_NUMBERS_PATH + ".updatedDate";
	

	public InventoryDao() {
		super(SlepInventory.class, COLLECTION_NAME);
	}

	public List<SlepInventory> getInventories(List<String> dodaacIds, boolean includeAllFields) {
		if (dodaacIds==null) {
			return findAll();
		}
		
		Query<SlepInventory> query = getQuery();
		query.field(DODAAC_ID_PATH).in(dodaacIds);
		
		if ( !includeAllFields ) {
			projectRequiredFields(query);
		}
		
		return query.asList();
	}

	public List<SlepInventory> getInventoriesWithFilter(
			APIFetchListFilter filter, List<String> dodaacIds, boolean includeAllFields) {
		
		Query<SlepInventory> query = getQuery();
		
		if (dodaacIds!=null) {
			query.field(DODAAC_ID_PATH).in(dodaacIds);
		}
		
		int count = DaoUtil.buildCriteriaWithFilter(filter, query);
		
		if ( count < 1 ) {
			return new ArrayList<>(0);
		}
		
		if ( !includeAllFields ) {
			projectRequiredFields(query);
		}
		
		return query.asList();
	}

	public SlepInventory getInventoryByDodaacId(String dodaacId) {
		Query<SlepInventory> query = getQuery();
		return query.get(new Document(DODAAC_ID_PATH, dodaacId));
	}
	
	public int certifyInventory(String dodaacId) {
		Query<SlepInventory> query = getQuery();
		query.field(DODAAC_ID_PATH).equal(dodaacId);
		
		UpdateOperations<SlepInventory> ops = getDatabaseOperation();
		ops.set( CERTIFIED_BY_PATH, getCurrentUserFullName() );
		ops.set( UPDATED_BY_PATH, getCurrentUserFullName() );
		
		Date now = new Date();
		ops.set(CERTIFIED_DATE_PATH, now);
		ops.set(UPDATED_DATE_PATH, now);
		
		return update(query, ops);
	}

	public int editInventory(SlepInventory inventory) {
		inventory.updatedDate = new Date();
		inventory.updatedBy = getCurrentUserFullName();
		
		String id = inventory.getId();
        if (id == null || id.isEmpty()) {
        	save(inventory);
        }
        else {
        	update(inventory);
        }
		return 1;
	}
	
	//improves query performance
	private void projectRequiredFields(Query<SlepInventory> query) {
		query.project("_id", false);
		
		query.project(DODAAC_ID_PATH, true);
		query.project(LOT_ID_PATH, true);
		query.project(LOT_QTY_PATH, true);
		query.project(LOT_COMMENT_PATH, true);
		query.project(LOT_UPDATE_DATE_PATH, true);
		query.project(UPDATED_DATE_PATH, true);
		query.project(CERTIFIED_DATE_PATH, true);
	}
	
}
