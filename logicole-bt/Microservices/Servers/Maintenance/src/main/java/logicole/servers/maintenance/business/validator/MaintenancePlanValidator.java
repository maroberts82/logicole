package logicole.servers.maintenance.business.validator;

import logicole.common.datamodels.maintenance.plan.MaintenancePlan;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.security.SecurityConstants;
import logicole.servers.maintenance.dao.MaintenancePlanDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Objects;

@ApplicationScoped
public class MaintenancePlanValidator extends BaseMaintenanceValidator {

    @Inject
    private MaintenancePlanIntervalsValidator maintenancePlanIntervalsValidator;

    @Inject
    private MaintenancePlanDao maintenancePlanDao;

    private static final String CANNOT_EDIT_MAINTENANCE_PLAN = "Cannot edit Maintenance Plan";

    public void validate(MaintenancePlan maintenancePlan) {
        validateMaintenancePlanIsNotNull(maintenancePlan);
        validateManagedByNodeIsPopulated(maintenancePlan);
        validateNomenclature(maintenancePlan);
        validateMaintenanceResponsibility(maintenancePlan);
        maintenancePlanIntervalsValidator.validate(maintenancePlan);
    }

    private void validateMaintenancePlanIsNotNull(MaintenancePlan maintenancePlan) {
        throwExceptionIfNull(maintenancePlan, "Maintenance Plan cannot be null");
    }

    private void validateManagedByNodeIsPopulated(MaintenancePlan maintenancePlan) {
        throwExceptionIfNull(maintenancePlan.managedByNodeRef, "Managed By Node is required");
        throwExceptionIfBlankOrNull(maintenancePlan.managedByNodeRef.getId(), "Managed By Node is required");
    }

    private void validateNomenclature(MaintenancePlan maintenancePlan) {
        throwExceptionIfNull(maintenancePlan.nomenclatureRef, "Nomenclature is required");
        throwExceptionIfBlankOrNull(maintenancePlan.nomenclatureRef.getId(), "Nomenclature is required");
    }

    private void validateMaintenanceResponsibility(MaintenancePlan maintenancePlan) {
        throwExceptionIfNull(maintenancePlan.maintenanceResponsibility, "Maintenance Responsibility is required");
    }

    public void validateMaintenancePlanNotDuplicate(MaintenancePlan maintenancePlan) {
        throwExceptionIfTrue(maintenancePlanDao.isMaintenancePlanDefined(maintenancePlan), "Maintenance Plan already exists");
    }

    public void validateCanBeDeleted(MaintenancePlan maintenancePlan, CurrentUserBtRef currentUser) {
        validateMaintenancePlanIsNotNull(maintenancePlan);
        validateManagedByNodeIsPopulated(maintenancePlan);
        validateCurrentUser(currentUser);
        validateAllowedToEditMaintenancePlan(maintenancePlan, currentUser);
    }

    public void validateCanBeEdited(MaintenancePlan maintenancePlan, CurrentUserBtRef currentUser) {
        validateCurrentUser(currentUser);
        validateThatUserCanModify(maintenancePlan, currentUser);
        validateAllowedToEditMaintenancePlan(maintenancePlan, currentUser);
    }

    private void validateCurrentUser(CurrentUserBtRef currentUser) {
        boolean isInvalidUser = currentUser == null || currentUser.currentOrgId == null;
        throwExceptionIfTrue(isInvalidUser, "A valid user is required.");
    }

    private void validateThatUserCanModify(MaintenancePlan maintenancePlan, CurrentUserBtRef currentUser) {
        boolean isUserAtSite = currentUser.currentOrgId.equals(maintenancePlan.managedByNodeRef.getId());
        throwExceptionIfTrue(!isUserAtSite, "A user can only modify a maintenance plan at their level and/or site.");
    }

    private void validateAllowedToEditMaintenancePlan(MaintenancePlan maintenancePlan, CurrentUserBtRef currentUser) {
        throwExceptionIfTrue(!isAllowedToEditMaintenancePlan(maintenancePlan, currentUser), CANNOT_EDIT_MAINTENANCE_PLAN);
    }

    private boolean isAllowedToEditMaintenancePlan(MaintenancePlan maintenancePlan, CurrentUserBtRef currentUser) {
        return isMDBUser(currentUser) || currentUser.currentOrgId.equals(maintenancePlan.managedByNodeRef.id);
    }

    private boolean isMDBUser(CurrentUserBtRef currentUser) {
        return Objects.equals(currentUser.pkiDn, SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY);
    }

    public void validateProcedures(MaintenancePlan maintenancePlan, CurrentUserBtRef currentUser, String ancestry) {
        validateMaintenancePlanIsNotNull(maintenancePlan);

        if (maintenancePlan.localProcedureSummary != null) {
            String userNodeId = currentUser.currentOrgId;
            String recordNodeId = maintenancePlan.localProcedureSummary.managedByNodeId;
            throwExceptionIfNotAtSite(userNodeId, recordNodeId);
            validateThatUserCanModifyLocalProcedureForAgencyPlan(maintenancePlan, currentUser, ancestry);
        }
    }

    public void validateThatUserCanModifyLocalProcedureForAgencyPlan(MaintenancePlan maintenancePlan, CurrentUserBtRef currentUser, String ancestry) {
        boolean isUserAtSite = currentUser.currentOrgId.equals(maintenancePlan.managedByNodeRef.getId());
        boolean isUserWithinAgencyOfPlan = ancestry.contains(maintenancePlan.managedByNodeRef.getId());
        boolean isAllowedToModify = isUserAtSite || isUserWithinAgencyOfPlan;
        throwExceptionIfTrue(!isAllowedToModify, "The local procedure must exist within the agency of the maintenance plan");
    }
}
