package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.UnauthorizedException;
import logicole.common.general.security.SecurityConstants;

import java.util.Objects;

public abstract class WorkOrderAccessValidator {
    protected CurrentUserBT currentUserBT;
    protected WorkOrder workOrder;

    public void validate() {
        validateAllowedToEditWorkOrder();
    }

    public void validateUserAccess() {
        if (!isMDBUser(getCurrentUser())
                && !workOrder.managedByOrganizationRef.ancestry.contains(currentUserBT.getCurrentNodeId())) {
            throw new UnauthorizedException("Unauthorized access");
        }
    }

    public boolean isMDBUser(CurrentUser currentUser) {
        return Objects.equals(currentUser.profile.pkiDn, SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY);
    }

    public void validateAllowedToEditWorkOrder() {
        if (workOrder == null) {
            throw new ApplicationException("Work Order does not exist");
        }

        validateUserAccess();

        if (!isAllowedToEditWorkOrder()) {
            throw new ApplicationException("The work order cannot be updated.");
        }
    }

    public boolean isAllowedToEditWorkOrder() {
        return true;
    }

    public CurrentUser getCurrentUser() {
        return currentUserBT.getCurrentUser();
    }
}
