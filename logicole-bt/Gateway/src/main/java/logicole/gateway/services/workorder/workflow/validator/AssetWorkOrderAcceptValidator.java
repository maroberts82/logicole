package logicole.gateway.services.workorder.workflow.validator;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.gateway.common.workflow.IWorkflowValidator;
import logicole.gateway.common.workflow.WorkflowValidationException;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderAcceptValidator")
public class AssetWorkOrderAcceptValidator implements IWorkflowValidator<WorkOrder> {

    @Override
    public void validate(WorkflowState workflowState, WorkOrder workOrder) {

        // TODO - additional validation might be required once assignments/actual costs are more defined
        /*if (workOrder.totalAssignmentsActualCosts == null
                || workOrder.totalAssignmentsActualCosts.getDoubleVal() == 0) {
            throw new WorkflowValidationException("Actual costs are required to be able accept the work order.");
        }*/
    }
}
