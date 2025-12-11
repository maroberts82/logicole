package logicole.gateway.services.workorder.workflow.processor;

import logicole.common.datamodels.realpropertyproject.Requirement;
import logicole.common.datamodels.realpropertyproject.workflow.ERequirementWorkflowActionName;
import logicole.common.datamodels.realpropertyproject.workflow.ERequirementWorkflowStepName;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.EWorkflowActionName;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.RequestWorkflowData;
import logicole.gateway.common.workflow.IWorkflowProcessor;
import logicole.gateway.services.realpropertyproject.RequirementService;
import logicole.gateway.services.workorder.WorkOrderService;
import org.apache.commons.lang3.StringUtils;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public abstract class AssetWorkOrderProcessor implements IWorkflowProcessor<WorkOrder> {
    @Inject
    protected WorkOrderService workOrderService;
    @Inject
    protected RequirementService requirementService;

    public void addComment(WorkflowState state, WorkOrder workOrder, String action) {
        if (workOrder.newComment != null
                && StringUtils.isNotBlank(workOrder.newComment.text)) {
            workOrder.newComment.action = action;
            workOrder.newComment.step = state.currentStep.name;
            workOrderService.addComment(workOrder.getId(), workOrder.newComment);
        }
    }

    public void addComment(WorkflowState state, WorkOrder workOrder, String action, RequestWorkflowData requestWorkflowData) {
        if (workOrder.newComment != null
                && StringUtils.isNotBlank(workOrder.newComment.text)) {
            workOrder.newComment.action = action;
            workOrder.newComment.step = state.currentStep.name;
            Date customCommentDate = (requestHasCustomDate(requestWorkflowData) ? requestWorkflowData.getCustomDate() : new Date());
            workOrderService.addComment(workOrder.getId(), workOrder.newComment, customCommentDate);
        }
    }

    @Override
    public void process(WorkflowState state,
                        WorkOrder workOrder,
                        UserProfile profile,
                        String action,
                        RequestWorkflowData requestWorkflowData) {
        addComment(state, workOrder, action, requestWorkflowData);
    }

    public void closeAnyAssociatedRequirements(WorkOrder workOrder) {
        boolean closeRequirement;
        List<Requirement> requirements = new ArrayList<>();
        if (workOrder.requirementRef != null && !StringUtil.isEmptyOrNull(workOrder.requirementRef.id)) {
            requirements.add(requirementService.getRequirementById(workOrder.requirementRef.getId()));

        } else {
            requirements = requirementService.getRequirementsByWorkOrderId(workOrder.getId());
        }
        if (!ListUtil.isEmpty(requirements)) {
            for (Requirement requirement : requirements) {
                if (ERequirementWorkflowStepName.ASSIGNED.displayText.equalsIgnoreCase(requirement.workflowState.currentStep.name)
                        && !EWorkflowActionName.CANCEL.displayText.equals(workOrder.closeOutReason)) {
                    closeRequirement = true;
                } else {
                    closeRequirement = false;
                }

                if (closeRequirement) {
                    requirementService.closeWorkflow(requirement.getId(), ERequirementWorkflowActionName.CLOSED_BY_WORKORDER);
                }
            }
        }
    }

    public boolean requestHasCustomDate(RequestWorkflowData requestWorkflowData) {
        return (requestWorkflowData != null && requestWorkflowData.getCustomDate() != null);
    }

}
