package logicole.gateway.services.workorder.workflow.processor;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.EWorkflowActionName;
import logicole.common.datamodels.workorder.WorkOrder;

public abstract class AssetWorkOrderQualityEventProcessor extends AssetWorkOrderProcessor {
    public void createQualityEvent(WorkflowState state, WorkOrder workOrder, EWorkflowActionName action) {
        if (workOrder.newQualityEvent != null) {
            workOrder.newQualityEvent.stepAction = action.displayText;
            workOrder.newQualityEvent.stepName = state.currentStep.name;
            workOrder.newQualityEvent.stepIndex = state.workflowStepHistories.size();
            workOrderService.addQualityEvent(workOrder.getId(), workOrder.newQualityEvent);
        }
    }
}
