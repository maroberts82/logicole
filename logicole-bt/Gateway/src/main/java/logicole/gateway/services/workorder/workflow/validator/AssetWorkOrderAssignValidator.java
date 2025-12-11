package logicole.gateway.services.workorder.workflow.validator;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.gateway.common.workflow.IWorkflowValidator;
import logicole.gateway.common.workflow.WorkflowValidationException;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderAssignValidator")
public class AssetWorkOrderAssignValidator implements IWorkflowValidator<WorkOrder> {

    @Override
    public void validate(WorkflowState workflowState, WorkOrder workOrder) {
        if (workOrder.assignments == null || workOrder.assignments.size() == 0) {
            throw new WorkflowValidationException("An assignment is required to be able to assign a work order.");
        }

        // TODO additional validation will be needed once Assignments are flushed out
    }
}
