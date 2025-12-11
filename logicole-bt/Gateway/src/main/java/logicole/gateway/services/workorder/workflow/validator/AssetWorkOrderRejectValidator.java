package logicole.gateway.services.workorder.workflow.validator;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workflow.WorkflowStep;
import logicole.common.datamodels.workorder.EWorkflowActionName;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.gateway.common.workflow.IWorkflowValidator;
import logicole.gateway.common.workflow.WorkflowValidationException;
import org.apache.commons.lang3.StringUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderRejectValidator")
public class AssetWorkOrderRejectValidator implements IWorkflowValidator<WorkOrder> {

    @Override
    public void validate(WorkflowState workflowState, WorkOrder workOrder) {
        if (workOrder.projectRef != null && hasWorkOrderBeenAssignToProject(workflowState)) {
            throw new WorkflowValidationException("A work order that has been assigned to a project cannot be rejected.");
        }

        if (workOrder.newComment == null
                || StringUtils.isBlank(workOrder.newComment.text)) {
            throw new WorkflowValidationException("A reason is required to reject a work order.");
        }
    }

    private boolean hasWorkOrderBeenAssignToProject(WorkflowState workflowState) {
        if (workflowState.workflowStepHistories != null && !workflowState.workflowStepHistories.isEmpty()) {
            for (WorkflowStep stepHistory : workflowState.workflowStepHistories) {
                if (EWorkflowActionName.ASSIGN_TO_PROJECT.displayText.equals(stepHistory.workflowActionName)) {
                    return true;
                }
            }
        }

        return false;
    }
}
