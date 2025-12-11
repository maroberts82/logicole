package logicole.gateway.services.workorder.workflow.processor;

import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderDowngradePriorityProcessor")
public class AssetWorkOrderDowngradePriorityProcessor extends AssetWorkOrderProcessor {
    @Override
    public void process(WorkflowState state, WorkOrder workOrder, UserProfile profile, String action) {
        workOrder.priorityGroupRef = workOrder.newPriorityGroupRef;
        workOrderService.updateWorkOrderDetails(workOrder);
        addComment(state, workOrder, action);
    }
}
