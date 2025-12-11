package logicole.servers.maintenance;

import logicole.apis.maintenance.IMaintenanceTeamMicroserviceApi;
import logicole.common.datamodels.maintenance.team.MaintenanceTeam;
import logicole.common.datamodels.maintenance.technician.TechnicianTeamAssignment;
import logicole.common.servers.servers.Microservice;
import logicole.servers.maintenance.business.MaintenanceTeamManager;
import logicole.servers.maintenance.business.TechnicianTeamAssignmentManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class MaintenanceTeamMicroservice extends Microservice implements IMaintenanceTeamMicroserviceApi {

    @Inject
    private MaintenanceTeamManager maintenanceTeamManager;
    @Inject
    private TechnicianTeamAssignmentManager technicianTeamAssignmentManager;

    public MaintenanceTeamMicroservice() {
        super("MaintenanceTeam");
    }

    @Override
    @PostConstruct
    protected void postConstruct() {
        manager = maintenanceTeamManager;
    }

    @Override
    public MaintenanceTeam findById(String id) {
        return maintenanceTeamManager.findById(id);
    }

    @Override
    public MaintenanceTeam createMaintenanceTeam(MaintenanceTeam maintenanceTeam) {
        return maintenanceTeamManager.createMaintenanceTeam(maintenanceTeam);
    }

    @Override
    public MaintenanceTeam updateMaintenanceTeam(MaintenanceTeam maintenanceTeam) {
        return maintenanceTeamManager.updateMaintenanceTeam(maintenanceTeam);
    }

    @Override
    public List<MaintenanceTeam> getMaintenanceTeams() {
        return maintenanceTeamManager.getMaintenanceTeams();
    }

    @Override
    public MaintenanceTeam deleteMaintenanceTeamById(String id) {
        return maintenanceTeamManager.deleteMaintenanceTeamById(id);
    }

    @Override
    public List<TechnicianTeamAssignment> getTechnicianTeamAssignments(String id) {
        return technicianTeamAssignmentManager.getTechnicianTeamAssignmentsByTeamId(id);
    }
}
