package logicole.servers.spacemanagement.dao.cobie;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.space.cobie.staging.COBieAttributeImport;
import logicole.common.datamodels.space.cobie.staging.COBieContactImportSummary;
import logicole.common.datamodels.space.cobie.staging.COBieErrorMessageIdList;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.spacemanagement.dao.BaseSpaceDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class COBieAttributeImportDao extends BaseSpaceDao<COBieAttributeImport> {

    private static final String COLLECTION_NAME = "COBieAttributeImport";

    public COBieAttributeImportDao() {
        super(COBieAttributeImport.class, COLLECTION_NAME, true);
    }

    public List<COBieAttributeImport> findAttributesByFileImportId(String fileImportId) {
        Query<COBieAttributeImport> query = getQuery();
        query.field("cobieFileImportId").equal(fileImportId);
        return query.asList();
    }

    public DeleteResult deleteAttributesByFileImportId(String fileImportId) {
        Query<COBieAttributeImport> query = getQuery();
        query.field("cobieFileImportId").equal(fileImportId);
        return forceDeleteMany(query.getFilter());
    }

	public List<COBieAttributeImport> findAttributesByIdList(List<String> idList) {
		Query<COBieAttributeImport> query = getQueryByIds(idList);
        return query.asList();
	}

	public void updateCOBieAttributeErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        Query<COBieAttributeImport> query = getQueryByIds(cobieErrorMessageIdList.idList);
        UpdateOperations<COBieAttributeImport> op = getDatabaseOperation();
        op.set("processErrorMessage", cobieErrorMessageIdList.processErrorMessage);

        this.update(query, op);
	}
}
