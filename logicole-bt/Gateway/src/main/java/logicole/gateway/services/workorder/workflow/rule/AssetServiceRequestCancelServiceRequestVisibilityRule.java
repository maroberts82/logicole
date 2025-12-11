package logicole.gateway.services.workorder.workflow.rule;

import logicole.common.datamodels.workflow.WorkflowAction;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.EWorkflowActionName;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.gateway.common.workflow.IWorkflowVisibilityRule;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetServiceRequestCancelServiceRequestVisibilityRule")
public class AssetServiceRequestCancelServiceRequestVisibilityRule implements IWorkflowVisibilityRule<WorkOrder> {

    @Override
    public boolean isVisible(WorkflowAction workflowAction, WorkOrder workflowItem) {
        return !hasWorkOrderCancellationBeenRequested(workflowItem.workflowState);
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

    @Override
    public boolean isActionAllowedConsecutively() {
        return false;
    }
}
