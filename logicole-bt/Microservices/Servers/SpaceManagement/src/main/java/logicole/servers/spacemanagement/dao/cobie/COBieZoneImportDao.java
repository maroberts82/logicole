package logicole.servers.spacemanagement.dao.cobie;

import com.mongodb.client.result.DeleteResult;

import logicole.common.datamodels.space.cobie.staging.COBieErrorMessageIdList;
import logicole.common.datamodels.space.cobie.staging.COBieZoneImport;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.spacemanagement.dao.BaseSpaceDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class COBieZoneImportDao extends BaseSpaceDao<COBieZoneImport> {

    private static final String COLLECTION_NAME = "COBieZoneImport";

    public COBieZoneImportDao() {
        super(COBieZoneImport.class, COLLECTION_NAME, true);
    }

    public List<COBieZoneImport> findZonesByFileImportId(String fileImportId) {
        Query<COBieZoneImport> query = getQuery();
        query.field("cobieFileImportId").equal(fileImportId);
        return query.asList();
    }

    public DeleteResult deleteZonesByFileImportId(String fileImportId) {
        Query<COBieZoneImport> query = getQuery();
        query.field("cobieFileImportId").equal(fileImportId);
        return forceDeleteMany(query.getFilter());
    }

	public List<COBieZoneImport> findZonesByIdList(List<String> idList) {
		Query<COBieZoneImport> query = getQueryByIds(idList);
        return query.asList();
	}

	public void updateCOBieZoneErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        Query<COBieZoneImport> query = getQueryByIds(cobieErrorMessageIdList.idList);
        UpdateOperations<COBieZoneImport> op = getDatabaseOperation();
        op.set("processErrorMessage", cobieErrorMessageIdList.processErrorMessage);

        this.update(query, op);
	}
}
