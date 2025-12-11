package logicole.servers.spacemanagement.dao.cobie;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.space.cobie.staging.COBieAttributeImport;
import logicole.common.datamodels.space.cobie.staging.COBieErrorMessageIdList;
import logicole.common.datamodels.space.cobie.staging.COBieFloorImport;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.spacemanagement.dao.BaseSpaceDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class COBieFloorImportDao extends BaseSpaceDao<COBieFloorImport> {

    private static final String COLLECTION_NAME = "COBieFloorImport";

    public COBieFloorImportDao() {
        super(COBieFloorImport.class, COLLECTION_NAME, true);
    }

    public List<COBieFloorImport> findFloorsByFileImportId(String fileImportId) {
        Query<COBieFloorImport> query = getQuery();
        query.field("cobieFileImportId").equal(fileImportId);
        return query.asList();
    }

    public DeleteResult deleteFloorsByFileImportId(String fileImportId) {
        Query<COBieFloorImport> query = getQuery();
        query.field("cobieFileImportId").equal(fileImportId);
        return forceDeleteMany(query.getFilter());
    }

	public List<COBieFloorImport> findFloorsByIdList(List<String> idList) {
		Query<COBieFloorImport> query = getQueryByIds(idList);
        return query.asList();
	}

	public void updateCOBieFloorErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        Query<COBieFloorImport> query = getQueryByIds(cobieErrorMessageIdList.idList);
        UpdateOperations<COBieFloorImport> op = getDatabaseOperation();
        op.set("processErrorMessage", cobieErrorMessageIdList.processErrorMessage);

        this.update(query, op);
	}
}
