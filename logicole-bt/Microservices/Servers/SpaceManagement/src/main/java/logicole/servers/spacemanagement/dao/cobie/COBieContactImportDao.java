package logicole.servers.spacemanagement.dao.cobie;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.space.cobie.staging.COBieContactImport;
import logicole.common.datamodels.space.cobie.staging.COBieErrorMessageIdList;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.spacemanagement.dao.BaseSpaceDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class COBieContactImportDao extends BaseSpaceDao<COBieContactImport> {

    private static final String COLLECTION_NAME = "COBieContactImport";

    public COBieContactImportDao() {
        super(COBieContactImport.class, COLLECTION_NAME, true);
    }

    public List<COBieContactImport> findContactsByFileImportId(String fileImportId) {
        Query<COBieContactImport> query = getQuery();
        query.field("cobieFileImportId").equal(fileImportId);
        return query.asList();
    }

    public DeleteResult deleteContactsByFileImportId(String fileImportId) {
        Query<COBieContactImport> query = getQuery();
        query.field("cobieFileImportId").equal(fileImportId);
        return forceDeleteMany(query.getFilter());
    }

	public List<COBieContactImport> findContactsByIdList(List<String> idList) {
		Query<COBieContactImport> query = getQueryByIds(idList);
        return query.asList();
	}

	public void updateCOBieContactErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        Query<COBieContactImport> query = getQueryByIds(cobieErrorMessageIdList.idList);
        UpdateOperations<COBieContactImport> op = getDatabaseOperation();
        op.set("processErrorMessage", cobieErrorMessageIdList.processErrorMessage);

        this.update(query, op);
	}
}
