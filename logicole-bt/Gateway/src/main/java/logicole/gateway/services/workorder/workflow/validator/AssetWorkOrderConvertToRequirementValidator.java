package logicole.gateway.services.workorder.workflow.validator;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.gateway.common.workflow.IWorkflowValidator;
import logicole.gateway.common.workflow.WorkflowValidationException;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderConvertToRequirementValidator")
public class AssetWorkOrderConvertToRequirementValidator implements IWorkflowValidator<WorkOrder> {

    @Override
    public void validate(WorkflowState workflowState, WorkOrder workOrder) {
        if (workOrder.scheduleRef != null && workOrder.scheduleRef.id != null) {
            throw new WorkflowValidationException("A scheduled work order cannot be converted to a requirement.");
        }

        if (workOrder.classificationTypeRef != null && "Regulatory Compliance Management".equals(workOrder.classificationTypeRef.name)) {
            throw new WorkflowValidationException("A work order with a classification type of Regulatory Compliance cannot be converted to a requirement.");
        }

        if (workOrder.classificationTypeRef != null && "Recurring Work".equals(workOrder.classificationTypeRef.name)) {
            throw new WorkflowValidationException("A work order with a classification type of Recurring Work cannot be converted to a requirement.");
        }

        if (workflowState.currentStep != null && "Awaiting Parts".equals(workflowState.currentStep.name)) {
            throw new WorkflowValidationException("A work order that is Awaiting Parts cannot be converted to a requirement.");
        }

        if (workOrder.isSentToMaximo) {
            throw new WorkflowValidationException("A work order that has been sent to External CMMS cannot be converted to a requirement.");
        }

        if (workOrder.isMaximoWO) {
            throw new WorkflowValidationException("An External CMMS work order cannot be converted to a requirement.");
        }
    }
}
