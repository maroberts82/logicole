package logicole.gateway.services.workorder.workflow.validator;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.EWorkflowActionName;
import logicole.common.datamodels.workorder.WorkOrder;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderQualityAssuranceNotRequiredValidator")
public class AssetWorkOrderQualityAssuranceNotRequiredValidator extends AssetWorkOrderQualityEventValidator {

    @Override
    public void validate(WorkflowState workflowState, WorkOrder workOrder) {
        if (workOrder.newQualityEvent != null) {
            validateEvaluationDate(workflowState, workOrder);
            validateEvaluationHours(workOrder);
            if ( !EWorkflowActionName.QUALITY_CONTROL_PASS.displayText.equalsIgnoreCase(workOrder.workflowState.currentStep.previousActionName) ) {
            	validateThatCommentIsRequired(workOrder);
            }
        }
    }
}
