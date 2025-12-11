package logicole.servers.maintenance.business;

import logicole.common.datamodels.maintenance.team.MaintenanceTeam;
import logicole.common.servers.business.BaseManager;
import logicole.servers.maintenance.business.validator.MaintenanceTeamValidator;
import logicole.servers.maintenance.business.validator.TechnicianTeamAssignmentValidator;
import logicole.servers.maintenance.dao.MaintenanceTeamDao;
import logicole.servers.maintenance.dao.TechnicianTeamAssignmentDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class MaintenanceTeamManager extends BaseManager {

    @Inject
    private MaintenanceTeamDao maintenanceTeamDao;
    @Inject
    private MaintenanceTeamValidator maintenanceTeamValidator;
    @Inject
    private TechnicianTeamAssignmentValidator technicianTeamAssignmentValidator;
    @Inject
    private TechnicianTeamAssignmentDao technicianTeamAssignmentDao;

    public MaintenanceTeam findById(String id) {
        return maintenanceTeamDao.findById(id);
    }

    public MaintenanceTeam createMaintenanceTeam(MaintenanceTeam maintenanceTeam) {
        maintenanceTeamValidator.validate(maintenanceTeam);
        maintenanceTeamValidator.validateMaintenanceTeamNotDuplicate(maintenanceTeam);
        return maintenanceTeamDao.insert(maintenanceTeam);
    }

    public MaintenanceTeam updateMaintenanceTeam(MaintenanceTeam maintenanceTeam) {
        maintenanceTeamValidator.validate(maintenanceTeam);
        maintenanceTeamValidator.validateMaintenanceTeamNotDuplicate(maintenanceTeam);
        MaintenanceTeam persistedMaintenanceTeam = findById(maintenanceTeam.getId());
        persistedMaintenanceTeam.name = maintenanceTeam.name;
        return maintenanceTeamDao.update(persistedMaintenanceTeam);
    }

    public List<MaintenanceTeam> getMaintenanceTeams() {
        String currentNodeId = getCurrentUser().currentOrgId;
        return maintenanceTeamDao.getMaintenanceTeams(currentNodeId);
    }

    public MaintenanceTeam deleteMaintenanceTeamById(String id) {
        technicianTeamAssignmentValidator.validateNoPrimaryAssignments(id);
        technicianTeamAssignmentDao.deleteTechnicianTeamAssignmentsForTeam(id);
        maintenanceTeamDao.deleteById(id);
        return findById(id);
    }
}
