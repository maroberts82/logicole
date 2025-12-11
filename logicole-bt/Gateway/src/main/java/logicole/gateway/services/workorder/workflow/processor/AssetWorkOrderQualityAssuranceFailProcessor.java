package logicole.gateway.services.workorder.workflow.processor;

import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.EWorkflowActionName;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.servers.business.RequestWorkflowData;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderQualityAssuranceFailProcessor")
public class AssetWorkOrderQualityAssuranceFailProcessor extends AssetWorkOrderQualityEventProcessor {
    @Override
    public void process(WorkflowState state, WorkOrder workOrder, UserProfile profile, String action) {
        workOrderService.clearCloseOutReason(workOrder);
        createQualityEvent(state, workOrder, EWorkflowActionName.QUALITY_ASSURANCE_FAIL);
        addComment(state, workOrder, action);
    }

    @Override
    public void process(WorkflowState state,
                        WorkOrder workOrder,
                        UserProfile profile,
                        String action,
                        RequestWorkflowData requestWorkflowData) {
        workOrderService.clearCloseOutReason(workOrder);
        createQualityEvent(state, workOrder, EWorkflowActionName.QUALITY_ASSURANCE_FAIL);
        addComment(state, workOrder, action, requestWorkflowData);
    }

}
