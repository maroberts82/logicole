package logicole.servers.spacemanagement.dao.cobie;

import com.mongodb.client.result.DeleteResult;

import logicole.common.datamodels.space.cobie.staging.COBieErrorMessageIdList;
import logicole.common.datamodels.space.cobie.staging.COBieTypeImport;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.spacemanagement.dao.BaseSpaceDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class COBieTypeImportDao extends BaseSpaceDao<COBieTypeImport> {

    private static final String COLLECTION_NAME = "COBieTypeImport";

    public COBieTypeImportDao() {
        super(COBieTypeImport.class, COLLECTION_NAME, true);
    }

    public List<COBieTypeImport> findTypesByFileImportId(String fileImportId) {
        Query<COBieTypeImport> query = getQuery();
        query.field("cobieFileImportId").equal(fileImportId);
        return query.asList();
    }

    public DeleteResult deleteTypesByFileImportId(String fileImportId) {
        Query<COBieTypeImport> query = getQuery();
        query.field("cobieFileImportId").equal(fileImportId);
        return forceDeleteMany(query.getFilter());
    }

	public List<COBieTypeImport> findTypesByIdList(List<String> typeIdList) {
		Query<COBieTypeImport> query = getQueryByIds(typeIdList);
        return query.asList();
	}

	public void updateCOBieTypeErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        Query<COBieTypeImport> query = getQueryByIds(cobieErrorMessageIdList.idList);
        UpdateOperations<COBieTypeImport> op = getDatabaseOperation();
        op.set("processErrorMessage", cobieErrorMessageIdList.processErrorMessage);

        this.update(query, op);
	}

    public List<COBieTypeImport> findByRpieIndexNumber(String cobieFileImportId, String rpieIndexNumber) {
        Query<COBieTypeImport> query = getQuery();
        query.field("cobieFileImportId").equal(cobieFileImportId);
        query.field("rpieIndexNumber").equal(rpieIndexNumber);
        return query.asList();
    }
}
