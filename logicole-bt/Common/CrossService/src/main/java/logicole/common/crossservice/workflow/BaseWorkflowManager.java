package logicole.common.crossservice.workflow;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.workflow.WorkflowDefinition;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.WorkflowDefinitionDao;
import logicole.common.servers.persistence.WorkflowItemDao;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class BaseWorkflowManager<T extends PersistedEntity> {

    @Inject
    private WorkflowDefinitionDao workflowDefinitionDao;
    @Inject
    private WorkflowItemDao<T> workflowItemDao;

    public WorkflowDefinition getWorkflowDefinitionById(String workflowDefinitionId){
        return workflowDefinitionDao.findById(workflowDefinitionId);
    }

    public WorkflowDefinition buildWorkflowDefinition(WorkflowDefinition workflowDefinition) {
        WorkflowDefinition returnWorkflowDefinition;
        if (StringUtil.isEmptyOrNull(workflowDefinition.getId())){
            returnWorkflowDefinition = workflowDefinitionDao.insert(workflowDefinition);
        } else {
            returnWorkflowDefinition = workflowDefinitionDao.update(workflowDefinition);
        }
        return returnWorkflowDefinition;
    }

    public void setDatabaseProperties(String databaseName, String workflowItemCollection,  Class<T> clazz) {
        workflowDefinitionDao.setDatabase(databaseName);
        workflowItemDao.setDatabase(databaseName, workflowItemCollection, clazz);
    }

    public WorkflowDefinition findWorkflowById(String id) {
        return workflowDefinitionDao.findById(id);
    }

    public WorkflowDefinition findCurrentWorkflowByName(String name) {
        return workflowDefinitionDao.findCurrentByName(name);
    }

    public T updateWorkflowState(String id, Long modifiedDate, WorkflowState workflowState) {
    	T updatedItem = workflowItemDao.updateWorkflowState(id, modifiedDate, workflowState);
       if (updatedItem == null ) {
           throw new ApplicationException("Failed to update workflow item state");
       }

       return updatedItem;
    }

}
