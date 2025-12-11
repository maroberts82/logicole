package logicole.servers.maintenance.business.validator;

import logicole.common.datamodels.maintenance.activity.MaintenanceActivity;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.maintenance.dao.MaintenanceActivityDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class MaintenanceActivityValidator extends BaseMaintenanceValidator {

    @Inject
    private MaintenanceActivityDao maintenanceActivityDao;

    private static final String DEFAULT_MAINTENANCE_ACTIVITY_EXIST = "A Maintenance Activity is already set to default for your site";
    protected static final String ACTIVITY_ALREADY_EXISTS = "Maintenance Activity with same service name already exists";

    public void validate(MaintenanceActivity maintenanceActivity) {
        validateMaintenanceActivityIsNotNull(maintenanceActivity);
        validateManagedByNodeIsPopulated(maintenanceActivity);
    }

    private void validateMaintenanceActivityIsNotNull(MaintenanceActivity maintenanceActivity) {
        throwExceptionIfNull(maintenanceActivity, "Maintenance Activity cannot be null");
    }

    private void validateManagedByNodeIsPopulated(MaintenanceActivity maintenanceActivity) {
        boolean isManagedByMissing = null == maintenanceActivity.managedByNodeRef || StringUtil.isBlankOrNull(maintenanceActivity.managedByNodeRef.getId());
        throwExceptionIfTrue(isManagedByMissing, "Managed By Node is required");
    }

    public void validateMaintenanceActivityNotDuplicate(MaintenanceActivity maintenanceActivity) {
        throwExceptionIfTrue(maintenanceActivityDao.isMaintenanceActivityDefined(maintenanceActivity), ACTIVITY_ALREADY_EXISTS);
    }

    public void validateOnlyOneMaintenanceActivityIsDefault(MaintenanceActivity maintenanceActivity) {
        throwExceptionIfTrue(maintenanceActivityDao.isOnlyOneDefaultMaintenanceActivityDefined(maintenanceActivity), DEFAULT_MAINTENANCE_ACTIVITY_EXIST);
    }
}
