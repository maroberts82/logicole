package logicole.gateway.services.workorder.workflow.validator;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.EWorkflowActionName;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.gateway.common.workflow.IWorkflowValidator;
import logicole.gateway.common.workflow.WorkflowValidationException;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetServiceRequestRejectValidator")
public class AssetServiceRequestRejectValidator extends AssetWorkOrderRejectValidator implements IWorkflowValidator<WorkOrder> {

    @Override
    public void validate(WorkflowState workflowState, WorkOrder workOrder) {
        if (hasCancellationBeenApproved(workOrder.workflowState)) {
            throw new WorkflowValidationException("A work request approved for cancellation cannot be rejected.");
        }

        super.validate(workflowState, workOrder);
    }

    private boolean hasCancellationBeenApproved(WorkflowState workflowState) {
        boolean hasCancellationBeenApproved = false;

        if (workflowState.workflowStepHistories != null && !workflowState.workflowStepHistories.isEmpty()) {
            hasCancellationBeenApproved = workflowState.workflowStepHistories
                    .stream().anyMatch(workflowStep ->
                            EWorkflowActionName.CANCEL_WORK.displayText.equals(workflowStep.workflowActionName));
        }

        return hasCancellationBeenApproved;
    }
}
