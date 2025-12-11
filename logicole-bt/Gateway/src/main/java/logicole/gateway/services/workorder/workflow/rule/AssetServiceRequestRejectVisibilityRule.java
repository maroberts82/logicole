package logicole.gateway.services.workorder.workflow.rule;

import logicole.common.datamodels.workflow.WorkflowAction;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.EWorkflowActionName;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.gateway.common.workflow.IWorkflowVisibilityRule;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetServiceRequestRejectVisibilityRule")
public class AssetServiceRequestRejectVisibilityRule implements IWorkflowVisibilityRule<WorkOrder> {

    @Override
    public boolean isVisible(WorkflowAction workflowAction, WorkOrder workflowItem) {
        return !hasCancellationBeenApproved(workflowItem.workflowState);
    }

    private boolean hasCancellationBeenApproved(WorkflowState workflowState) {
        boolean hasCancellationBeenApproved = false;

        if (workflowState.workflowStepHistories != null && !workflowState.workflowStepHistories.isEmpty()) {
            hasCancellationBeenApproved = workflowState.workflowStepHistories
                    .stream().anyMatch(workflowStep ->
                            EWorkflowActionName.CANCEL_WORK.displayText.equals(workflowStep.workflowActionName)
                                    || EWorkflowActionName.CANCEL_SERVICE_REQUEST.displayText.equals(workflowStep.workflowActionName));
        }

        return hasCancellationBeenApproved;
    }

    @Override
    public boolean isActionAllowedConsecutively() {
        return false;
    }
}
