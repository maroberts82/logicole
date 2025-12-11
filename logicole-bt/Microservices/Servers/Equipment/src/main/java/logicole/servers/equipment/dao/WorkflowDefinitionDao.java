package logicole.servers.equipment.dao;

import logicole.common.datamodels.equipment.workflow.definition.WorkflowDefinition;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class WorkflowDefinitionDao extends BaseEquipmentDao<WorkflowDefinition> {

    private static final String COLLECTION_NAME = "EquipmentRequestWorkflowDefinition";

    public WorkflowDefinitionDao() {
        super(WorkflowDefinition.class, COLLECTION_NAME);
    }

    public List<WorkflowDefinition> findByServiceName(String serviceName) {
        Query<WorkflowDefinition> query = getQuery();
        query.filter("service", serviceName);
        return query.asList();
    }
}
