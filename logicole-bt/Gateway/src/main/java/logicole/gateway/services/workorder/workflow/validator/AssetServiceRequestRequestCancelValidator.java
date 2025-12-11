package logicole.gateway.services.workorder.workflow.validator;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.gateway.common.workflow.IWorkflowValidator;
import logicole.gateway.common.workflow.WorkflowValidationException;
import org.apache.commons.lang3.StringUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetServiceRequestRequestCancelValidator")
public class AssetServiceRequestRequestCancelValidator implements IWorkflowValidator<WorkOrder> {

    @Override
    public void validate(WorkflowState workflowState, WorkOrder workOrder) {
        if (workOrder.newComment == null
                || StringUtils.isBlank(workOrder.newComment.text)) {
            throw new WorkflowValidationException("A reason is required to request a cancel.");
        }
    }
}
