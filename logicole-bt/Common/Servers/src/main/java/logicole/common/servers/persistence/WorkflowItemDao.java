package logicole.common.servers.persistence;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;

@Dependent

public class WorkflowItemDao <T extends PersistedEntity> extends BaseMongoDao<T> {

    private static final boolean ALLOW_DELETE = false;

    public WorkflowItemDao() {}

    public void setDatabase(String databaseName, String collectionName, Class<T> clazz) {
        this.databaseName = databaseName;
        this.setClassType(clazz);
        this.collectionName = collectionName;
        this.setAllowDelete(ALLOW_DELETE);
        this.initializeDatabase();
    }

    public T updateWorkflowState(String id, Long modifiedMillis, WorkflowState workflowState) {
        Query<T> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        if (modifiedMillis != null) {
            query.or(
                    query.criteria("workflowState.modifiedMillis").doesNotExist(),
                    query.criteria("workflowState.modifiedMillis").equal(modifiedMillis)
            );
        }

        UpdateOperations op = getDatabaseOperation();
        op.set("workflowState", workflowState);

        return findOneAndUpdate(query, op);
    }

}
