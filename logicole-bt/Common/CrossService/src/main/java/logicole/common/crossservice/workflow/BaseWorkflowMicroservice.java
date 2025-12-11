package logicole.common.crossservice.workflow;

import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.workflow.WorkflowDefinition;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.servers.servers.Microservice;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public abstract class BaseWorkflowMicroservice<T extends PersistedEntity> extends Microservice implements IWorkFlowMicroserviceApi<T> {

    @Inject
    private BaseWorkflowManager<T> workflowManager;

    public BaseWorkflowMicroservice(String name) {
        super(name);
    }

    public void setDatabaseInfo(String databaseName, String workflowItemCollection, Class<T> clazz) {
        workflowManager.setDatabaseProperties(databaseName, workflowItemCollection, clazz);
    }

    @Override
    public WorkflowDefinition getWorkflowDefinitionById(String workflowDefinitionId){
        return workflowManager.getWorkflowDefinitionById(workflowDefinitionId);
    }

    @Override
    public WorkflowDefinition buildWorkflowDefinition(WorkflowDefinition workflowDefinition) {
        return workflowManager.buildWorkflowDefinition(workflowDefinition);
    }

    @Override
    public WorkflowDefinition findWorkflowById(String id) {
        return workflowManager.findWorkflowById(id);
    }

    @Override
    public WorkflowDefinition findCurrentWorkflowByName(String name) {
        return workflowManager.findCurrentWorkflowByName(name);
    }

    @Override
    public T updateWorkflowState(String id, Long modifiedDate, WorkflowState workflowState) {
        return workflowManager.updateWorkflowState(id, modifiedDate, workflowState);
    }
}
