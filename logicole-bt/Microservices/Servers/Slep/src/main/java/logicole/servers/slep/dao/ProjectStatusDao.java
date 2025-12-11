package logicole.servers.slep.dao;

import java.util.List;

import javax.enterprise.context.Dependent;

import org.bson.Document;

import logicole.common.datamodels.slep.SlepProjectStatus;
import logicole.common.servers.persistence.query.Query;

@Dependent
public class ProjectStatusDao extends BaseSlepDao<SlepProjectStatus, String>  {

	private static final String COLLECTION_NAME = "SlepProjectStatus";
	
	public ProjectStatusDao() {
		super(SlepProjectStatus.class, COLLECTION_NAME);
	}

	// This method is not needed.
	public List<SlepProjectStatus> getProjectStatuses() {
		return findAll();
	}


	public SlepProjectStatus getProjectStatusByCode(int statusCode) {
		Query<SlepProjectStatus> query = getQuery();
		return query.get(new Document("statusCode", statusCode));
	}

	public SlepProjectStatus getProjectStatusById(String id) {
		return findById(id);
	}
}
