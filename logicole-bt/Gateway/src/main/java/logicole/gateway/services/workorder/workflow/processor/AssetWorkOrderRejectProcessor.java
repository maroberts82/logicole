package logicole.gateway.services.workorder.workflow.processor;

import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.servers.business.RequestWorkflowData;
import logicole.gateway.services.workorder.workflow.util.WorkOrderLegacyWorkflowUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderRejectProcessor")
public class AssetWorkOrderRejectProcessor extends AssetWorkOrderProcessor {
    @Override
    public void process(WorkflowState state, WorkOrder workOrder, UserProfile profile, String action) {
        workOrderService.clearCloseOutReason(workOrder);

        // unlink requirement 
  /*      if (workOrder.requirementRef != null && null != workOrder.requirementRef.id) {
            requirementService.unlinkWorkOrderToRequirement(workOrder.requirementRef.id, workOrder.getId());
            workOrder.requirementRef = null;
            workOrderService.updateWorkOrderRequirementRef(workOrder);
        }
*/
        addComment(state, workOrder, action);
    }

    @Override
    public void process(WorkflowState state,
                        WorkOrder workOrder,
                        UserProfile profile,
                        String action,
                        RequestWorkflowData requestWorkflowData) {
        workOrderService.clearCloseOutReason(workOrder);

/*        if (requestWorkflowData == null ||
                !requestWorkflowData.getCustomInstructions().contains(WorkOrderLegacyWorkflowUtil.DO_NOT_UNLINK_ASSOCIATED_REQUIREMENTS)) {
            requirementService.unlinkWorkOrderToRequirement(workOrder.requirementRef.id, workOrder.getId());
            workOrder.requirementRef = null;
            workOrderService.updateWorkOrderRequirementRef(workOrder);
        }
*/
        addComment(state, workOrder, action, requestWorkflowData);
    }

}
