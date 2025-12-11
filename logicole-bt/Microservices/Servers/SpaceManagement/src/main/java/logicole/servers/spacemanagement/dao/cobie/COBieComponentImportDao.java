package logicole.servers.spacemanagement.dao.cobie;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.space.cobie.staging.COBieComponentImport;
import logicole.common.datamodels.space.cobie.staging.COBieErrorMessageIdList;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.spacemanagement.dao.BaseSpaceDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class COBieComponentImportDao extends BaseSpaceDao<COBieComponentImport> {

    private static final String COLLECTION_NAME = "COBieComponentImport";

    public COBieComponentImportDao() {
        super(COBieComponentImport.class, COLLECTION_NAME, true);
    }

    public List<COBieComponentImport> findComponentsByFileImportId(String fileImportId) {
        Query<COBieComponentImport> query = getQuery();
        query.field("cobieFileImportId").equal(fileImportId);
        return query.asList();
    }

    public DeleteResult deleteComponentsByFileImportId(String fileImportId) {
        Query<COBieComponentImport> query = getQuery();
        query.field("cobieFileImportId").equal(fileImportId);
        return forceDeleteMany(query.getFilter());
    }

	public List<COBieComponentImport> findComponentsByIdList(List<String> componentIdList) {
		Query<COBieComponentImport> query = getQueryByIds(componentIdList);
        return query.asList();
	}

	public void updateCOBieComponentErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        Query<COBieComponentImport> query = getQueryByIds(cobieErrorMessageIdList.idList);
        UpdateOperations<COBieComponentImport> op = getDatabaseOperation();
        op.set("processErrorMessage", cobieErrorMessageIdList.processErrorMessage);

        this.update(query, op);
	}

    public List<COBieComponentImport> findByRpieIndexNumber(String cobieFileImportId, String rpieIndexNumber) {
        Query<COBieComponentImport> query = getQuery();
        query.field("cobieFileImportId").equal(cobieFileImportId);
        query.field("rpieIndexNumber").equal(rpieIndexNumber);
        return query.asList();
    }
}
