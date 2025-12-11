package logicole.gateway.services.workorder.workflow.rule;

import logicole.common.datamodels.workflow.WorkflowAction;
import logicole.common.datamodels.workorder.PriorityGroup;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.gateway.common.workflow.IWorkflowVisibilityRule;
import logicole.gateway.services.workorder.WorkOrderService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.List;

@ApplicationScoped
@Named("AssetWorkOrderDowngradePriorityVisibilityRule")
public class AssetWorkOrderDowngradePriorityVisibilityRule implements IWorkflowVisibilityRule<WorkOrder> {
    @Inject
    private WorkOrderService workOrderService;

    @Override
    public boolean isVisible(WorkflowAction workflowAction, WorkOrder workflowItem) {
        List<PriorityGroup> priorityGroups = workOrderService.getLowerPriorityGroups(workflowItem.priorityGroupRef.priority);
        return priorityGroups != null && !priorityGroups.isEmpty();
    }

    @Override
    public boolean isActionAllowedConsecutively() {
        return true;
    }
}
