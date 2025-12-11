package logicole.gateway.services.workorder.workflow.validator;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.util.DateUtil;
import logicole.gateway.common.workflow.IWorkflowValidator;
import logicole.gateway.common.workflow.WorkflowValidationException;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;

public abstract class AssetWorkOrderQualityEventValidator implements IWorkflowValidator<WorkOrder> {

    @Override
    public void validate(WorkflowState workflowState, WorkOrder workOrder) {
        if (workOrder.newQualityEvent == null) {
            throw new WorkflowValidationException("A quality event is required.");
        }
    }

    public void validateThatBusinessContactIsRequired(WorkOrder workOrder) {
        if (workOrder.newQualityEvent.businessContactRef == null
                || workOrder.newQualityEvent.businessContactRef.id == null) {
            throw new WorkflowValidationException("A business contact is required.");
        }
    }

    public void validateThatPersonnelIsRequired(WorkOrder workOrder) {
        if (workOrder.newQualityEvent.personnel == null
                || workOrder.newQualityEvent.personnel.personnelId == null) {
            throw new WorkflowValidationException("A personnel is required.");
        }
    }

    public void validateThatEvaluationDateIsRequired(WorkOrder workOrder) {
        if (workOrder.newQualityEvent.evaluationDate == null) {
            throw new WorkflowValidationException("An evaluation date is required.");
        }
    }

    public void validateEvaluationDate(WorkflowState workflowState, WorkOrder workOrder) {
        if (workOrder.newQualityEvent != null && workOrder.newQualityEvent.evaluationDate != null) {
            LocalDate evaluationDate = DateUtil.localDateFromDate(workOrder.newQualityEvent.evaluationDate);
            LocalDate currentDate = LocalDate.now();
            LocalDate completionDate = DateUtil.localDateFromDate(workOrder.completionDate);

            if (evaluationDate.isAfter(currentDate)) {
                throw new WorkflowValidationException("An evaluation date cannot be in the future.");
            }

            if (evaluationDate.isBefore(completionDate)) {
                throw new WorkflowValidationException("An evaluation date cannot be before the date that the review was completed: " + completionDate.toString());
            }
        }
    }

    public void validateEvaluationHours(WorkOrder workOrder) {
        if (workOrder.newQualityEvent.evaluationHours != null
                && workOrder.newQualityEvent.evaluationHours > 99.99f) {
            throw new WorkflowValidationException("Evaluation hours must be less than or equal to 99.99");
        }
    }

    public void validateThatCommentIsRequired(WorkOrder workOrder) {
        if (workOrder.newComment == null || StringUtils.isBlank(workOrder.newComment.text)) {
            throw new WorkflowValidationException("A comment is required.");
        }
    }
}
