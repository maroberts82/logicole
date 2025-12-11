package logicole.common.servers.persistence;

import logicole.common.datamodels.workflow.WorkflowDefinition;
import logicole.common.datamodels.workflow.WorkflowDefinitionRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class WorkflowDefinitionDao extends BaseMongoDao<WorkflowDefinition> {

    private static final String COLLECTION_NAME = "WorkflowDefinition";
    private static final boolean ALLOW_DELETE = false;

    public WorkflowDefinitionDao() {}

    public void setDatabase(String databaseName) {
        this.databaseName = databaseName;
        this.setClassType(WorkflowDefinition.class);
        this.collectionName = COLLECTION_NAME;
        this.setAllowDelete(ALLOW_DELETE);
        this.setRefClassType(WorkflowDefinitionRef.class);
        this.initializeDatabase();
    }

    public WorkflowDefinition findCurrentByName(String name) {
        Query<WorkflowDefinition> query = getQuery();
        query.field("name").equal(name);
        query.field("isCurrent").equal(true);

        return query.get();
    }


}
