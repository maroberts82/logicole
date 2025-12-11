package logicole.servers.equipment.business;

import logicole.common.datamodels.equipment.workflow.definition.WorkflowDefinition;
import logicole.common.general.util.ListUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.equipment.dao.WorkflowDefinitionDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;


@ApplicationScoped
public class WorkflowDefinitionManager extends BaseManager {

    @Inject
    private WorkflowDefinitionDao wfDefinitionDao;

    public WorkflowDefinition getWorkflowDefinitionByService(@NotNull String serviceName) {
        List<WorkflowDefinition> workflowDefinitionList = wfDefinitionDao.findByServiceName(serviceName);

        WorkflowDefinition workflowDefinition = new WorkflowDefinition();
        Date newDate = new Date();

        if (ListUtil.isEmpty(workflowDefinitionList)) {
            workflowDefinition = null;
        } else {
            for (WorkflowDefinition workflowDefinition1 : workflowDefinitionList) {
                if (workflowDefinition1.effectiveDate.before(newDate) || workflowDefinition1.effectiveDate.equals(newDate)) {
                    workflowDefinition = workflowDefinition1;
                    break;
                } else {
                    workflowDefinition = null;
                }
            }
        }
        return workflowDefinition;
    }

    public WorkflowDefinition getWorkflowDefinitionById(@NotNull String id) {
        return wfDefinitionDao.findById(id);
    }
}
