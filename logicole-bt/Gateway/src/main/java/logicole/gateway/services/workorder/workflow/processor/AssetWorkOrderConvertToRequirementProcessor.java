package logicole.gateway.services.workorder.workflow.processor;

import logicole.common.datamodels.realpropertyproject.Requirement;
import logicole.common.datamodels.realpropertyproject.RequirementRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.servers.business.RequestWorkflowData;
import logicole.gateway.services.workorder.workflow.util.WorkOrderLegacyWorkflowUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderConvertToRequirementProcessor")
public class AssetWorkOrderConvertToRequirementProcessor extends AssetWorkOrderProcessor {

    @Override
    public void process(WorkflowState state, WorkOrder workOrder, UserProfile profile, String action) {
        workOrder.closeOutReason = action;
        Requirement requirement = requirementService.convertWorkOrderToRequirement(workOrder);
        workOrder.requirementRef = (RequirementRef) requirement.getRef();
        workOrderService.saveLeavingReviewStepData(workOrder);
        addComment(state, workOrder, action);
    }

    @Override
    public void process(WorkflowState state,
                        WorkOrder workOrder,
                        UserProfile profile,
                        String action,
                        RequestWorkflowData requestWorkflowData) {
        workOrder.closeOutReason = action;

        if (requestWorkflowData == null ||
                !requestWorkflowData.getCustomInstructions().contains(WorkOrderLegacyWorkflowUtil.DO_NOT_CREATE_REQUIREMENT_REF)) {
            Requirement requirement = requirementService.convertWorkOrderToRequirement(workOrder);
            workOrder.requirementRef = (RequirementRef) requirement.getRef();
        }

        workOrderService.saveLeavingReviewStepData(workOrder);
        addComment(state, workOrder, action, requestWorkflowData);
    }

}
