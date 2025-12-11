package logicole.gateway.services.workorder.workflow.validator;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderQualityControlNotPerformedValidator")
public class AssetWorkOrderQualityControlNotPerformedValidator extends AssetWorkOrderQualityEventValidator {

    @Override
    public void validate(WorkflowState workflowState, WorkOrder workOrder) {
        if (workOrder.newQualityEvent != null) {
            validateEvaluationDate(workflowState, workOrder);
            validateEvaluationHours(workOrder);
            validateThatCommentIsRequired(workOrder);
        }
    }
}
