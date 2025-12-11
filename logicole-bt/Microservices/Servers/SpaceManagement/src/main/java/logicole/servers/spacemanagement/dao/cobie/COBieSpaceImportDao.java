package logicole.servers.spacemanagement.dao.cobie;

import com.mongodb.client.result.DeleteResult;

import logicole.common.datamodels.space.cobie.staging.COBieErrorMessageIdList;
import logicole.common.datamodels.space.cobie.staging.COBieSpaceImport;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.spacemanagement.dao.BaseSpaceDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class COBieSpaceImportDao extends BaseSpaceDao<COBieSpaceImport> {

    private static final String COLLECTION_NAME = "COBieSpaceImport";

    public COBieSpaceImportDao() {
        super(COBieSpaceImport.class, COLLECTION_NAME, true);
    }

    public List<COBieSpaceImport> findSpacesByFileImportId(String fileImportId) {
        Query<COBieSpaceImport> query = getQuery();
        query.field("cobieFileImportId").equal(fileImportId);
        return query.asList();
    }

    public DeleteResult deleteSpacesByFileImportId(String fileImportId) {
        Query<COBieSpaceImport> query = getQuery();
        query.field("cobieFileImportId").equal(fileImportId);
        return forceDeleteMany(query.getFilter());
    }

	public List<COBieSpaceImport> findSpacesByIdList(List<String> idList) {
		Query<COBieSpaceImport> query = getQueryByIds(idList);
        return query.asList();
	}

	public void updateCOBieSpaceErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        Query<COBieSpaceImport> query = getQueryByIds(cobieErrorMessageIdList.idList);
        UpdateOperations<COBieSpaceImport> op = getDatabaseOperation();
        op.set("processErrorMessage", cobieErrorMessageIdList.processErrorMessage);

        this.update(query, op);
	}
}
