package logicole.gateway.services.workorder.workflow.validator;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.util.DateUtil;
import logicole.gateway.common.workflow.IWorkflowValidator;
import logicole.gateway.common.workflow.WorkflowValidationException;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;
import java.time.LocalDate;

@ApplicationScoped
@Named("AssetWorkOrderCompleteValidator")
public class AssetWorkOrderCompleteValidator implements IWorkflowValidator<WorkOrder> {

    @Override
    public void validate(WorkflowState workflowState, WorkOrder workOrder) {
        if (workOrder.completionDate == null) {
            throw new WorkflowValidationException("The actual completion date is required.");
        }

        if (workOrder.requestDate != null) {
            LocalDate requestedDate = DateUtil.localDateFromDate(workOrder.requestDate);
            LocalDate completionDate = DateUtil.localDateFromDate(workOrder.completionDate);
            LocalDate currentDate = LocalDate.now();

            if (completionDate.isAfter(currentDate) && workOrder.dmlssWorkRequestSerial == null) {
                throw new WorkflowValidationException("The actual completion date cannot be in the future.");
            }

            if (completionDate.isBefore(requestedDate) && workOrder.dmlssWorkRequestSerial == null) {
                throw new WorkflowValidationException(
                        String.format("An actual completion date cannot be before the requested date (actual %s, requested %s)",
                                completionDate.toString(), requestedDate.toString()));
            }
        }
    }
}
