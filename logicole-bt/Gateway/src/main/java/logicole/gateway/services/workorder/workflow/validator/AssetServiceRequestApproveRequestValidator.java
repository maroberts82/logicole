package logicole.gateway.services.workorder.workflow.validator;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.gateway.common.workflow.IWorkflowValidator;
import logicole.gateway.common.workflow.WorkflowValidationException;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetServiceRequestApproveRequestValidator")
public class AssetServiceRequestApproveRequestValidator implements IWorkflowValidator<WorkOrder> {

    @Override
    public void validate(WorkflowState workflowState, WorkOrder workOrder) {
        if (!hasAssignmentBeenAddedToWorkOrder(workOrder)) {
            throw new WorkflowValidationException("The work order needs an assignment to be able to approve the request.");
        }
    }

    private boolean hasAssignmentBeenAddedToWorkOrder(WorkOrder workOrder) {
        return workOrder.assignments != null && !workOrder.assignments.isEmpty();
    }
}
