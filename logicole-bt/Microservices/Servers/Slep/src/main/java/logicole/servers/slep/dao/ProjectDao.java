package logicole.servers.slep.dao;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import javax.enterprise.context.Dependent;

import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.Document;

import com.mongodb.client.MongoCursor;

import logicole.common.datamodels.slep.APIFetchListFilter;
import logicole.common.datamodels.slep.SlepProject;
import logicole.common.servers.persistence.query.Query;

@Dependent
public class ProjectDao extends BaseSlepDao<SlepProject, String> {

	public static final String PROJECT_COLLECTION_NAME = "SlepProject";
	
	private static final String PROJECT_ID_PATH = "projectId";
	private static final String LOT_PATH = "slepLotNumbers";
	private static final String NSN_PATH = LOT_PATH + ".nsn";
	private static final String LOT_NUM_PATH = LOT_PATH + ".lotNum";
	
	public ProjectDao() {
		super(SlepProject.class, PROJECT_COLLECTION_NAME);
	}

	public List<SlepProject> getProjects() {
        Query<SlepProject> query = getQuery();
        return query.asList();
	}

	public List<SlepProject> getProjectsWithFilter(APIFetchListFilter filter) {
		Query<SlepProject> query = getQuery();
		return DaoUtil.getEntityListWithFilter(filter, query);
	}

	public SlepProject getProjectByProjectId(String projectId) {
		Query<SlepProject> query = getQuery();
		query.field(PROJECT_ID_PATH).equalIgnoreCase(projectId);
		
		return query.get();
	}

	public SlepProject addProject(SlepProject project) {
		Date addedDate = new Date();
		
		project.updatedDate = addedDate;
		project.updatedBy = getCurrentUserFullName();
		
		return insert(project);
	}

	public SlepProject editProject(SlepProject project) {
		Date updatedDate = new Date();
		
		project.updatedDate = updatedDate;
		project.updatedBy = getCurrentUserFullName();
		
		return update(project);
	}

	public void deleteProjectByObjectId(String objectId) {
		deleteById(objectId);
	}
	
	public Date getMaxNewExpirationDate(String nsn, String lotNum, String excludeProjectId) {
		final String MAX_DATE_PATH = "maxNewExpirationDate";
		
		List<Document> pipeline = Arrays.asList(
			new Document("$unwind", "$" + LOT_PATH),
			getMatchDocument(nsn, lotNum, excludeProjectId),
			getGroupDocument(MAX_DATE_PATH)
		);

		MongoCursor<Document> elements = aggregate(pipeline).iterator();

		Date maxDate = null;
		if ( elements.hasNext() ) {
			Document doc = elements.next();
			maxDate = (Date) doc.get(MAX_DATE_PATH);
		}
		
		return maxDate;
	}
	
	private Document getMatchDocument(String nsn, String lotNum, String excludeProjectId) {
		String prefix = "         '";
		String matchFilterForm
			= "{\n"
		    + "   $match: \n"
		    + "      { \n"
		    + prefix +NSN_PATH+"': '%s',\n"
		    + prefix+LOT_NUM_PATH+"': '%s',\n"
		    + prefix+PROJECT_ID_PATH+"': {$ne: '%s'}\n"
		    + "       }\n"
		    + "}\n";
		
		String matchFilter = String.format(matchFilterForm, nsn, lotNum, excludeProjectId);
		
		return Document.parse(matchFilter);
	}
	
	private Document getGroupDocument(String maxPath) {
		String groupForm
			= "{\n"
	        + "   $group: \n"
	        + "      {\n"
	        + "         _id: \n"
	        + "            {\n"
	        + "               nsn: '$"+NSN_PATH+"',\n"
	        + "               lotNum: '$"+LOT_NUM_PATH+"'\n"
	        + "            },\n"
	        + "         "+maxPath+": \n"
	        + "            {\n"
	        + "               $max: '$"+LOT_PATH+".newExpirationDate'\n"
	        + "            }\n"
	        + "      }\n"
	        + "}";
		
		return Document.parse(groupForm);
	}

	public void saveAttachments(SlepProject slepProject) {
		Query<SlepProject> query = this.getQueryForId(slepProject.getId());

		UpdateOperations<SlepProject> op = getDatabaseOperation();
		op.set("attachments", slepProject.attachments);

		this.update(query, op);
	}
}

