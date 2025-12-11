package logicole.gateway.services.workorder.workflow.processor;

import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.servers.business.RequestWorkflowData;
import logicole.gateway.services.workorder.workflow.util.WorkOrderLegacyWorkflowUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderAcceptProcessor")
public class AssetWorkOrderAcceptProcessor extends AssetWorkOrderProcessor {
    @Override
    public void process(WorkflowState state, WorkOrder workOrder, UserProfile profile, String action) {
        addComment(state, workOrder, action);
        closeAnyAssociatedRequirements(workOrder);
    }

    @Override
    public void process(WorkflowState state,
                        WorkOrder workOrder,
                        UserProfile profile,
                        String action,
                        RequestWorkflowData requestWorkflowData) {
        addComment(state, workOrder, action, requestWorkflowData);

        if (requestWorkflowData == null ||
                !requestWorkflowData.getCustomInstructions().contains(WorkOrderLegacyWorkflowUtil.DO_NOT_CLOSE_ASSOCIATED_REQUIREMENTS)) {
            closeAnyAssociatedRequirements(workOrder);
        }
    }

}
