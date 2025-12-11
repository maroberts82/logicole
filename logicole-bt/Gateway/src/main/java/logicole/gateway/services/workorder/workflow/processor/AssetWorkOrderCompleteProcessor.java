package logicole.gateway.services.workorder.workflow.processor;

import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.servers.business.RequestWorkflowData;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderCompleteProcessor")
public class AssetWorkOrderCompleteProcessor extends AssetWorkOrderProcessor {
    @Override
    public void process(WorkflowState state, WorkOrder workOrder, UserProfile profile, String action) {
        workOrder.closeOutReason = action;
        workOrderService.saveLeavingReviewStepData(workOrder);
        workOrderService.submitForPossibleRandomQualitySampling(workOrder);
        addComment(state, workOrder, action);
    }

    @Override
    public void process(WorkflowState state,
                        WorkOrder workOrder,
                        UserProfile profile,
                        String action,
                        RequestWorkflowData requestWorkflowData) {
        workOrder.closeOutReason = action;
        workOrderService.saveLeavingReviewStepData(workOrder);
        workOrderService.submitForPossibleRandomQualitySampling(workOrder);

        addComment(state, workOrder, action, requestWorkflowData);
    }

}
