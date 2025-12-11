package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.UnauthorizedException;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class CoreWorkOrderAccessValidatorTest {

    private OrganizationRef createMangedByAncestry(String ancestry) {
        OrganizationRef node = new OrganizationRef();
        node.ancestry = ancestry;
        return node;
    }

    private CurrentUserBT createCurrentUserWithNode(String nodeId) {
        CurrentUserBT currentUserBT = new CurrentUserBT();
        CurrentUser currentUser = new CurrentUser();
        currentUser.profile = new UserProfile();
        currentUser.profile.currentNodeRef = new OrganizationRef();
        currentUser.profile.currentNodeRef.id = nodeId;
        currentUserBT.setCurrentUser(currentUser);
        return currentUserBT;
    }

    private CurrentUserBT createCurrentUserWithPkiDn(String pkiDn) {
        CurrentUserBT currentUserBT = new CurrentUserBT();
        CurrentUser currentUser = new CurrentUser();
        currentUser.profile = new UserProfile();
        currentUser.profile.pkiDn = pkiDn;
        currentUserBT.setCurrentUser(currentUser);
        return currentUserBT;
    }

    @Test
    public void validate_whenWorkOrderNull_thenThrowApplicationException() {
        CurrentUserBT currentUserBT = createCurrentUserWithNode("nodeId");
        WorkOrderAccessValidator workOrderAccessValidator = new CoreWorkOrderAccessValidator(null, currentUserBT);
        Exception exception = assertThrows(ApplicationException.class, workOrderAccessValidator::validate);
        assertEquals("Work Order does not exist", exception.getMessage());
    }

    @Test
    public void validateUserAccess_withWorkOrderManagedByUsersAncestry_thenAccessIsAllowed() {
        WorkOrder workOrder = new WorkOrder();
        workOrder.managedByOrganizationRef = createMangedByAncestry("nodeId");
        CurrentUserBT currentUserBT = createCurrentUserWithNode("nodeId");
        WorkOrderAccessValidator workOrderAccessValidator = new CoreWorkOrderAccessValidator(workOrder, currentUserBT);
        workOrderAccessValidator.validateUserAccess();
    }

    @Test
    public void validateUserAccess_withWorkOrderThatIsNotManagedByUsersAncestry_thenThrowUnauthorizedException() {
        WorkOrder workOrder = new WorkOrder();
        workOrder.managedByOrganizationRef = createMangedByAncestry("nodeId");
        CurrentUserBT currentUserBT = createCurrentUserWithNode("otherNodeId");
        WorkOrderAccessValidator workOrderAccessValidator = new CoreWorkOrderAccessValidator(workOrder, currentUserBT);
        Exception exception = assertThrows(UnauthorizedException.class, workOrderAccessValidator::validateUserAccess);
        assertEquals("Unauthorized access", exception.getMessage());
    }

    @Test
    public void validateUserAccess_withMDBUser_thenAccessIsAllowed() {
        WorkOrder workOrder = new WorkOrder();
        CurrentUserBT currentUserBT = createCurrentUserWithPkiDn("MsgDrivenBeanUserProfileKey");
        WorkOrderAccessValidator workOrderAccessValidator = new CoreWorkOrderAccessValidator(workOrder, currentUserBT);
        workOrderAccessValidator.validateUserAccess();
    }

    @Test
    public void isMDBUser_withPkiDnThatIsMDB_thenReturnTrue() {
        CurrentUser currentUser = createCurrentUserWithPkiDn("MsgDrivenBeanUserProfileKey").getCurrentUser();
        WorkOrderAccessValidator workOrderAccessValidator = new CoreWorkOrderAccessValidator(null, null);
        assertTrue(workOrderAccessValidator.isMDBUser(currentUser));
    }

    @Test
    public void isMDBUser_withPkiDnThatIsNotMDB_thenReturnFalse() {
        CurrentUser currentUser = createCurrentUserWithPkiDn("NotMDB").getCurrentUser();
        WorkOrderAccessValidator workOrderAccessValidator = new CoreWorkOrderAccessValidator(null, null);
        assertFalse(workOrderAccessValidator.isMDBUser(currentUser));
    }

    @Test
    public void validateAllowedToEditWorkOrder_withWorkOrderNull_thenThrowApplicationException() {
        CurrentUserBT currentUserBT = createCurrentUserWithNode("nodeId");
        WorkOrderAccessValidator workOrderAccessValidator = new CoreWorkOrderAccessValidator(null, currentUserBT);
        Exception exception = assertThrows(ApplicationException.class, workOrderAccessValidator::validateAllowedToEditWorkOrder);
        assertEquals("Work Order does not exist", exception.getMessage());
    }

    @Test
    public void validateAllowedToEditWorkOrder_withUserThatIsAllowedToEdit_thenValidationIsSuccessful() {
        WorkOrder workOrder = new WorkOrder();
        workOrder.managedByOrganizationRef = createMangedByAncestry("nodeId");
        CurrentUserBT currentUserBT = createCurrentUserWithNode("nodeId");
        WorkOrderAccessValidator workOrderAccessValidator = new CoreWorkOrderAccessValidator(workOrder, currentUserBT);
        workOrderAccessValidator.validateAllowedToEditWorkOrder();
    }
}
