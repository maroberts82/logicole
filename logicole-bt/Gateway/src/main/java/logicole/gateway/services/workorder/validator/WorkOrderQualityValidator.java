package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workflow.WorkflowStep;
import logicole.common.datamodels.workorder.EQualitySelectionCriteria;
import logicole.common.datamodels.workorder.EWorkflowStepName;
import logicole.common.datamodels.workorder.QualitySelection;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.exception.ValidationException;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class WorkOrderQualityValidator {
    public void validate(WorkOrder workOrder, WorkOrder workOrderUpdates) {
        if (workOrder.isQualityControlRequired != workOrderUpdates.isQualityControlRequired) {
            validateQualityControl(workOrderUpdates.isQualityControlRequired, workOrder);
        }

        if (workOrder.isQualityAssuranceRequired != workOrderUpdates.isQualityAssuranceRequired) {
            validateQualityAssurance(workOrderUpdates.isQualityAssuranceRequired, workOrder);
        }
    }

    private void validateQualityControl(boolean isQualityControlRequired, WorkOrder workOrder) {
        if (hasWorkOrderBeenReviewed(workOrder.workflowState)) {
            throw new ValidationException("Quality Control cannot be modified after the work order has been reviewed.");
        }

        validateThatQualitySelectionCanBeModified("Quality Control", isQualityControlRequired, workOrder.qualityControlSelection);

        if (workOrder.qualityControlSelection != null) {
            if (EQualitySelectionCriteria.AUTOMATIC.equals(workOrder.qualityControlSelection.selectionCriteria)) {
                throw new ValidationException("Quality Control for a work order cannot be modified when automatically selected for Quality Control.");
            }

            if (EQualitySelectionCriteria.SAMPLED.equals(workOrder.qualityControlSelection.selectionCriteria)) {
                throw new ValidationException("Quality Control for a work order cannot be modified when sampled for Quality Control.");
            }
        }
    }

    private void validateQualityAssurance(boolean isQualityAssuranceRequired, WorkOrder workOrder) {
        if (hasWorkOrderBeenReviewed(workOrder.workflowState)) {
            throw new ValidationException("Quality Assurance cannot be modified after the work order has been reviewed.");
        }

        validateThatQualitySelectionCanBeModified("Quality Assurance", isQualityAssuranceRequired, workOrder.qualityAssuranceSelection);

        if (workOrder.qualityAssuranceSelection != null) {
            if (EQualitySelectionCriteria.AUTOMATIC.equals(workOrder.qualityAssuranceSelection.selectionCriteria)) {
                throw new ValidationException("Quality Assurance for a work order cannot be modified when automatically selected for Quality Assurance.");
            }

            if (EQualitySelectionCriteria.SAMPLED.equals(workOrder.qualityAssuranceSelection.selectionCriteria)) {
                throw new ValidationException("Quality Assurance for a work order cannot be modified when sampled for Quality Assurance.");
            }
        }
    }

    private void validateThatQualitySelectionCanBeModified(String qualityType, boolean isRequired, QualitySelection qualitySelection) {
        if (isRequired && qualitySelection != null
                && EQualitySelectionCriteria.AUTOMATIC.equals(qualitySelection.selectionCriteria)
                && EQualitySelectionCriteria.SAMPLED.equals(qualitySelection.selectionCriteria)) {
            throw new ValidationException(qualityType + " that has been Sampled or set automatically cannot be modified.");
        }
    }

    private boolean hasWorkOrderBeenReviewed(WorkflowState workflowState) {
        if (workflowState.workflowStepHistories != null && !workflowState.workflowStepHistories.isEmpty()) {
            for (WorkflowStep stepHistory : workflowState.workflowStepHistories) {
                if (EWorkflowStepName.REVIEW.displayText.equals(stepHistory.name)) {
                    return true;
                }
            }
        }

        return false;
    }
}
