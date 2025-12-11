package logicole.gateway.services.workorder.workflow.processor;

import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderDeferProcessor")
public class AssetWorkOrderDeferProcessor extends AssetWorkOrderProcessor {
    @Override
    public void process(WorkflowState state, WorkOrder workOrder, UserProfile profile, String action) {
        workOrderService.updateWorkOrderIsDeferred(workOrder.getId(), true);
        addComment(state, workOrder, action);
    }
}
