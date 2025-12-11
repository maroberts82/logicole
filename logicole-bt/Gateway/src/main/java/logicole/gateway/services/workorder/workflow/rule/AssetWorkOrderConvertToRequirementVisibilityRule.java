package logicole.gateway.services.workorder.workflow.rule;

import logicole.common.datamodels.workflow.WorkflowAction;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workflow.WorkflowStep;
import logicole.common.datamodels.workorder.EWorkflowActionName;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.gateway.common.workflow.IWorkflowVisibilityRule;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderConvertToRequirementVisibilityRule")
public class AssetWorkOrderConvertToRequirementVisibilityRule implements IWorkflowVisibilityRule<WorkOrder> {

    @Override
    public boolean isVisible(WorkflowAction workflowAction, WorkOrder workflowItem) {
        return hasWorkOrderBeenSentBackForRework(workflowItem.workflowState);
    }

    @Override
    public boolean isActionAllowedConsecutively() {
        return false;
    }

    public boolean hasWorkOrderBeenSentBackForRework(WorkflowState workflowState) {
        if (workflowState.workflowStepHistories != null && !workflowState.workflowStepHistories.isEmpty()) {
            for (WorkflowStep stepHistory : workflowState.workflowStepHistories) {
                if (isWorkflowStepSentForRework(stepHistory)) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isWorkflowStepSentForRework(WorkflowStep workflowStep) {
        return EWorkflowActionName.QUALITY_CONTROL_FAIL.displayText.equals(workflowStep.workflowActionName)
                || EWorkflowActionName.QUALITY_ASSURANCE_FAIL.displayText.equals(workflowStep.workflowActionName)
                || EWorkflowActionName.REJECT.displayText.equals(workflowStep.workflowActionName);
    }
}
