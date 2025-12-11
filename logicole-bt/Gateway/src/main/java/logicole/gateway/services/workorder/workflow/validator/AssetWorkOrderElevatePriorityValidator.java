package logicole.gateway.services.workorder.workflow.validator;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.gateway.common.workflow.IWorkflowValidator;
import logicole.gateway.common.workflow.WorkflowValidationException;
import org.apache.commons.lang3.StringUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderElevatePriorityValidator")
public class AssetWorkOrderElevatePriorityValidator implements IWorkflowValidator<WorkOrder> {

    @Override
    public void validate(WorkflowState workflowState, WorkOrder workOrder) {
        if (workOrder.newPriorityGroupRef == null) {
            throw new WorkflowValidationException("A priority group is required to elevate the priority for a work order.");
        }

        if (workOrder.newPriorityGroupRef.priority >= workOrder.priorityGroupRef.priority) {
            throw new WorkflowValidationException("The new priority group must be higher than the current priority group.");
        }

        if (workOrder.newComment == null
                || StringUtils.isBlank(workOrder.newComment.text)) {
            throw new WorkflowValidationException("A reason is required to elevate the priority for a work order.");
        }
    }
}
