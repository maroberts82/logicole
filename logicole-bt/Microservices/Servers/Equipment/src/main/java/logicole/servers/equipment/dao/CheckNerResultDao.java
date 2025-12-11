package logicole.servers.equipment.dao;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.equipment.request.CheckNerResult;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class CheckNerResultDao extends BaseEquipmentDao<CheckNerResult> {

    private static final String COLLECTION_NAME = "CheckNerResult";

    private static final String FIELD_RUN_NAME = "runName";

    public CheckNerResultDao() {
        super(CheckNerResult.class, COLLECTION_NAME, true);
    }

    public DeleteResult deleteNerResultsForRunName(String runName) {
        Query<CheckNerResult> query = getQuery();
        if (runName != null) {
            query.field(FIELD_RUN_NAME).contains(runName);
        }
        return deleteMany(query.getFilter());
    }
}