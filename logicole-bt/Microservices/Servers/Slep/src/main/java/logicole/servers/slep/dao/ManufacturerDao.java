package logicole.servers.slep.dao;

import java.util.Date;
import java.util.List;

import javax.enterprise.context.Dependent;

import org.bson.Document;

import com.mongodb.BasicDBObject;

import logicole.common.datamodels.slep.SlepManufacturerName;
import logicole.common.servers.persistence.query.Query;

@Dependent
public class ManufacturerDao extends BaseSlepDao<SlepManufacturerName, String> {

	private static final String COLLECTION_NAME = "SlepManufacturerName";
	
	private static final String MANUFACTURER_NAME_PATH = "manufacturerName";
	
	public ManufacturerDao() {
		super(SlepManufacturerName.class, COLLECTION_NAME);
	}
	
	public List<String> getManufacturers() {
		Query<SlepManufacturerName> query = getQuery();
		BasicDBObject bdo = new BasicDBObject(MANUFACTURER_NAME_PATH, new BasicDBObject("$ne", null));
		return query.distinct(MANUFACTURER_NAME_PATH, bdo);
	}
	
	public void addManufacturer(SlepManufacturerName entity, String userFullName) {
		Date addedDate = new Date();
		
		
		entity.setUpdatedDate(addedDate);
		entity.setUpdatedBy(userFullName);
		
		insert(entity);
	}
	
	public SlepManufacturerName getManufacturerByName(String name) {
		Query<SlepManufacturerName> query = getQuery();
		query.field(MANUFACTURER_NAME_PATH).equalIgnoreCase(name);
		
		return query.get(new Document(MANUFACTURER_NAME_PATH, name));
	}
}
