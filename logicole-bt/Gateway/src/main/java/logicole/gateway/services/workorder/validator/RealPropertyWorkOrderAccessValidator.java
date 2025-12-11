package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.workorder.EWorkflowStepName;
import logicole.common.datamodels.workorder.WorkOrder;

public class RealPropertyWorkOrderAccessValidator extends WorkOrderAccessValidator {
    private static final String ROLE_FINAL_ACCEPTANCE_MANAGER = "5ffcb1a7b08c6a13da02d64f";

    public RealPropertyWorkOrderAccessValidator(WorkOrder workOrder, CurrentUserBT currentUserBT) {
        this.workOrder = workOrder;
        this.currentUserBT = currentUserBT;
    }

    @Override
    public boolean isAllowedToEditWorkOrder() {
        return !isWorkOrderReviewed(workOrder) || hasRoleFinalAcceptanceManager(currentUserBT.getCurrentUser());
    }

    private boolean isWorkOrderReviewed(WorkOrder workOrder) {
        return workOrder.workflowState != null
                && workOrder.workflowState.currentStep != null
                && workOrder.workflowState.currentStep.workflowStepDefinition != null
                && (workOrder.workflowState.currentStep.workflowStepDefinition.isEndOfWorkflow
                || EWorkflowStepName.QUALITY_ASSURANCE.displayText.equals(workOrder.workflowState.currentStep.workflowStepDefinition.name)
                || EWorkflowStepName.QUALITY_CONTROL.displayText.equals(workOrder.workflowState.currentStep.workflowStepDefinition.name)
                || EWorkflowStepName.FINAL_ACCEPTANCE.displayText.equals(workOrder.workflowState.currentStep.workflowStepDefinition.name));
    }

    private boolean hasRoleFinalAcceptanceManager(CurrentUser currentUser) {
        boolean hasRoleFinalAcceptanceManager = false;

        for (RoleRef roleRef : currentUser.profile.roleRefs) {
            if (roleRef.getId().equals(ROLE_FINAL_ACCEPTANCE_MANAGER)) {
                hasRoleFinalAcceptanceManager = true;
                break;
            }
        }

        return hasRoleFinalAcceptanceManager;
    }
}
