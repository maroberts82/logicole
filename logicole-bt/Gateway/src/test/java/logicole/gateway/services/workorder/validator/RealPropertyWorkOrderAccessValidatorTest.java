package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workflow.WorkflowStep;
import logicole.common.datamodels.workflow.WorkflowStepDefinition;
import logicole.common.datamodels.workorder.EWorkflowStepName;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.exception.ApplicationException;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class RealPropertyWorkOrderAccessValidatorTest {

    private WorkflowState createWorkflowAtStep(EWorkflowStepName step) {
        WorkflowState workflowState = new WorkflowState();
        workflowState.currentStep = new WorkflowStep();
        workflowState.currentStep.workflowStepDefinition = new WorkflowStepDefinition();
        workflowState.currentStep.workflowStepDefinition.isEndOfWorkflow = false;
        workflowState.currentStep.workflowStepDefinition.name = step.displayText;
        return workflowState;
    }

    private CurrentUserBT createCurrentUserWithRole(String roleId) {
        CurrentUserBT currentUserBT = new CurrentUserBT();
        CurrentUser currentUser = new CurrentUser();
        currentUser.profile = new UserProfile();
        currentUser.profile.pkiDn = "defaultPkiDn";

        RoleRef roleRef = new RoleRef();
        roleRef.id = roleId;
        currentUser.profile.roleRefs.add(roleRef);
        currentUserBT.setCurrentUser(currentUser);
        return currentUserBT;
    }

    private CurrentUserBT createCurrentUserWithRoleAndNode(String roleId, String nodeId) {
        CurrentUserBT currentUserBT = createCurrentUserWithRole(roleId);
        currentUserBT.getCurrentUser().profile.currentNodeRef = new OrganizationRef();
        currentUserBT.getCurrentUser().profile.currentNodeRef.id = nodeId;
        return currentUserBT;
    }

    private OrganizationRef createMangedByAncestry(String ancestry) {
        OrganizationRef node = new OrganizationRef();
        node.ancestry = ancestry;
        return node;
    }

    @Test
    public void isAllowedToEdit_withWorkOrderInQualityAssuranceAndIsNotFinalAcceptanceManager_thenReturnFalse() {
        WorkOrder workOrder = new WorkOrder();
        workOrder.workflowState = createWorkflowAtStep(EWorkflowStepName.QUALITY_ASSURANCE);
        CurrentUserBT currentUserBT = createCurrentUserWithRole("5ffcb1a7b08c6a13da02d64f1");
        WorkOrderAccessValidator realPropertyWorkOrderAccessValidator = new RealPropertyWorkOrderAccessValidator(workOrder, currentUserBT);
        assertFalse(realPropertyWorkOrderAccessValidator.isAllowedToEditWorkOrder());
    }

    @Test
    public void isAllowedToEdit_withWorkOrderInQualityControlAndIsNotFinalAcceptanceManager_thenReturnFalse() {
        WorkOrder workOrder = new WorkOrder();
        workOrder.workflowState = createWorkflowAtStep(EWorkflowStepName.QUALITY_CONTROL);
        CurrentUserBT currentUserBT = createCurrentUserWithRole("5ffcb1a7b08c6a13da02d64f1");
        WorkOrderAccessValidator realPropertyWorkOrderAccessValidator = new RealPropertyWorkOrderAccessValidator(workOrder, currentUserBT);
        assertFalse(realPropertyWorkOrderAccessValidator.isAllowedToEditWorkOrder());
    }

    @Test
    public void isAllowedToEdit_withWorkOrderInFinalAcceptanceAndIsNotFinalAcceptanceManager_thenReturnFalse() {
        WorkOrder workOrder = new WorkOrder();
        workOrder.workflowState = createWorkflowAtStep(EWorkflowStepName.FINAL_ACCEPTANCE);
        CurrentUserBT currentUserBT = createCurrentUserWithRole("5ffcb1a7b08c6a13da02d64f1");
        WorkOrderAccessValidator realPropertyWorkOrderAccessValidator = new RealPropertyWorkOrderAccessValidator(workOrder, currentUserBT);
        assertFalse(realPropertyWorkOrderAccessValidator.isAllowedToEditWorkOrder());
    }

    @Test
    public void isAllowedToEdit_withWorkOrderAtEndOfWorkflowAndIsNotFinalAcceptanceManager_thenReturnFalse() {
        WorkOrder workOrder = new WorkOrder();
        workOrder.workflowState = new WorkflowState();
        workOrder.workflowState.currentStep = new WorkflowStep();
        workOrder.workflowState.currentStep.workflowStepDefinition = new WorkflowStepDefinition();
        workOrder.workflowState.currentStep.workflowStepDefinition.isEndOfWorkflow = true;
        CurrentUserBT currentUserBT = createCurrentUserWithRole("5ffcb1a7b08c6a13da02d64f1");
        WorkOrderAccessValidator realPropertyWorkOrderAccessValidator = new RealPropertyWorkOrderAccessValidator(workOrder, currentUserBT);
        assertFalse(realPropertyWorkOrderAccessValidator.isAllowedToEditWorkOrder());
    }

    @Test
    public void isAllowedToEdit_withWorkOrderInQualityAssuranceAndIsFinalAcceptanceManager_thenReturnTrue() {
        WorkOrder workOrder = new WorkOrder();
        workOrder.workflowState = createWorkflowAtStep(EWorkflowStepName.QUALITY_ASSURANCE);
        CurrentUserBT currentUserBT = createCurrentUserWithRole("5ffcb1a7b08c6a13da02d64f");
        WorkOrderAccessValidator realPropertyWorkOrderAccessValidator = new RealPropertyWorkOrderAccessValidator(workOrder, currentUserBT);
        assertTrue(realPropertyWorkOrderAccessValidator.isAllowedToEditWorkOrder());
    }

    @Test
    public void isAllowedToEdit_withWorkOrderInQualityControlAndIsFinalAcceptanceManager_thenReturnTrue() {
        WorkOrder workOrder = new WorkOrder();
        workOrder.workflowState = createWorkflowAtStep(EWorkflowStepName.QUALITY_ASSURANCE);
        CurrentUserBT currentUserBT = createCurrentUserWithRole("5ffcb1a7b08c6a13da02d64f");
        WorkOrderAccessValidator realPropertyWorkOrderAccessValidator = new RealPropertyWorkOrderAccessValidator(workOrder, currentUserBT);
        assertTrue(realPropertyWorkOrderAccessValidator.isAllowedToEditWorkOrder());
    }

    @Test
    public void isAllowedToEdit_withWorkOrderInFinalAcceptanceAndIsFinalAcceptanceManager_thenReturnTrue() {
        WorkOrder workOrder = new WorkOrder();
        workOrder.workflowState = createWorkflowAtStep(EWorkflowStepName.QUALITY_ASSURANCE);
        CurrentUserBT currentUserBT = createCurrentUserWithRole("5ffcb1a7b08c6a13da02d64f");
        WorkOrderAccessValidator realPropertyWorkOrderAccessValidator = new RealPropertyWorkOrderAccessValidator(workOrder, currentUserBT);
        assertTrue(realPropertyWorkOrderAccessValidator.isAllowedToEditWorkOrder());
    }

    @Test
    public void isAllowedToEdit_withWorkOrderAtEndOfWorkflowAndIsFinalAcceptanceManager_thenReturnTrue() {
        WorkOrder workOrder = new WorkOrder();
        workOrder.workflowState = new WorkflowState();
        workOrder.workflowState.currentStep = new WorkflowStep();
        workOrder.workflowState.currentStep.workflowStepDefinition = new WorkflowStepDefinition();
        workOrder.workflowState.currentStep.workflowStepDefinition.isEndOfWorkflow = true;
        CurrentUserBT currentUserBT = createCurrentUserWithRole("5ffcb1a7b08c6a13da02d64f");
        WorkOrderAccessValidator realPropertyWorkOrderAccessValidator = new RealPropertyWorkOrderAccessValidator(workOrder, currentUserBT);
        assertTrue(realPropertyWorkOrderAccessValidator.isAllowedToEditWorkOrder());
    }

    @Test
    public void isAllowedToEdit_withWorkOrderNotInReview_thenReturnTrue() {
        WorkOrder workOrder = new WorkOrder();
        workOrder.workflowState = createWorkflowAtStep(EWorkflowStepName.IN_PROGRESS);
        CurrentUserBT currentUserBT = createCurrentUserWithRole("5ffcb1a7b08c6a13da02d64f");
        WorkOrderAccessValidator realPropertyWorkOrderAccessValidator = new RealPropertyWorkOrderAccessValidator(workOrder, currentUserBT);
        assertTrue(realPropertyWorkOrderAccessValidator.isAllowedToEditWorkOrder());
    }

    @Test
    public void validateAllowedToEditWorkOrder_withWorkOrderThatCannotBeEdited_thenThrowApplicationException() {
        WorkOrder workOrder = new WorkOrder();
        workOrder.workflowState = createWorkflowAtStep(EWorkflowStepName.FINAL_ACCEPTANCE);
        workOrder.managedByOrganizationRef = createMangedByAncestry("nodeId");
        CurrentUserBT currentUserBT = createCurrentUserWithRoleAndNode("notFinalAcceptanceRole", "nodeId");
        WorkOrderAccessValidator workOrderAccessValidator = new RealPropertyWorkOrderAccessValidator(workOrder, currentUserBT);
        Exception exception = assertThrows(ApplicationException.class, workOrderAccessValidator::validateAllowedToEditWorkOrder);
        assertEquals("The work order cannot be updated.", exception.getMessage());
    }
}