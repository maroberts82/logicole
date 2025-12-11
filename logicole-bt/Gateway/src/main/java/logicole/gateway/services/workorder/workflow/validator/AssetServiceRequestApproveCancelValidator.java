package logicole.gateway.services.workorder.workflow.validator;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.EWorkflowActionName;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.gateway.common.workflow.IWorkflowValidator;
import logicole.gateway.common.workflow.WorkflowValidationException;
import org.apache.commons.lang3.StringUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetServiceRequestApproveCancelValidator")
public class AssetServiceRequestApproveCancelValidator implements IWorkflowValidator<WorkOrder> {

    @Override
    public void validate(WorkflowState workflowState, WorkOrder workOrder) {
        if (workOrder.newComment == null
                || StringUtils.isBlank(workOrder.newComment.text)) {
            throw new WorkflowValidationException("A reason is required to cancel a request.");
        }

        if (!hasWorkOrderCancellationBeenRequested(workOrder.workflowState)) {
            throw new WorkflowValidationException("The approved cancel action is only valid after a request cancel action.");
        }
    }

    private boolean hasWorkOrderCancellationBeenRequested(WorkflowState workflowState) {
        boolean hasWorkOrderCancellationBeenRequested = false;

        if (workflowState.workflowStepHistories != null && !workflowState.workflowStepHistories.isEmpty()) {
            hasWorkOrderCancellationBeenRequested = workflowState.workflowStepHistories
                    .stream().anyMatch(workflowStep ->
                            EWorkflowActionName.REQUEST_CANCEL.displayText.equals(workflowStep.workflowActionName));
        }
        return hasWorkOrderCancellationBeenRequested;
    }
}
