package logicole.servers.maintenance.business.validator;

import logicole.common.datamodels.maintenance.team.MaintenanceTeam;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.maintenance.dao.MaintenanceTeamDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class MaintenanceTeamValidator extends BaseMaintenanceValidator {

    protected static final String TEAM_ALREADY_EXISTS = "Maintenance Team already exists";

    @Inject
    private MaintenanceTeamDao maintenanceTeamDao;

    public void validate(MaintenanceTeam maintenanceTeam) {
        throwExceptionIfNull(maintenanceTeam, "Maintenance Team cannot be null");
        throwExceptionIfBlankOrNull(maintenanceTeam.name, "Maintenance Team name cannot be blank or null");
        validateManagedByNodeIsPopulated(maintenanceTeam);
    }

    private void validateManagedByNodeIsPopulated(MaintenanceTeam maintenanceTeam) {
        boolean isManagedByMissing = null == maintenanceTeam.managedByNodeRef || StringUtil.isBlankOrNull(maintenanceTeam.managedByNodeRef.getId());
        throwExceptionIfTrue(isManagedByMissing, "Managed By Node is required");
    }

    public void validateMaintenanceTeamNotDuplicate(MaintenanceTeam maintenanceTeam) {
        throwExceptionIfTrue(maintenanceTeamDao.isMaintenanceTeamDefined(maintenanceTeam), TEAM_ALREADY_EXISTS);
    }
}
