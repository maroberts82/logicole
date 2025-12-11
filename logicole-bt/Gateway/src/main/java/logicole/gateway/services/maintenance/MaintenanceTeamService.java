package logicole.gateway.services.maintenance;

import logicole.apis.maintenance.IMaintenanceTeamMicroserviceApi;
import logicole.common.datamodels.maintenance.team.MaintenanceTeam;
import logicole.common.datamodels.maintenance.technician.TechnicianRef;
import logicole.common.datamodels.maintenance.technician.TechnicianTeamAssignment;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.UnauthorizedException;
import logicole.common.general.security.SecurityConstants;
import logicole.gateway.common.BaseGatewayService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@ApplicationScoped
public class MaintenanceTeamService extends BaseGatewayService<IMaintenanceTeamMicroserviceApi> {

    public static final String NO_MAINTENANCE_TEAM_FOUND = "No Maintenance Team found with id of %s";
    private static final String CANNOT_EDIT_MAINTENANCE_TEAM = "Cannot edit Maintenance Procedure";

    @Inject
    private TechnicianService technicianService;

    public MaintenanceTeamService() {
        super("MaintenanceTeam");
    }

    public MaintenanceTeam findById(String id) {
        MaintenanceTeam maintenanceTeam = microservice.findById(id);
        if (null == maintenanceTeam) {
            throw new ApplicationException(String.format(NO_MAINTENANCE_TEAM_FOUND, id));
        }
        validateMaintenanceTeamUserAccess(maintenanceTeam);
        return maintenanceTeam;
    }

    private void validateMaintenanceTeamUserAccess(@NotNull MaintenanceTeam maintenanceTeam) {
        String ancestry = currentUserBT.getCurrentUser().profile.currentNodeRef.ancestry;
        boolean isNotAllowedAccess;

        isNotAllowedAccess = !isMDBUser() && !ancestry.contains(maintenanceTeam.managedByNodeRef.id);

        if (isNotAllowedAccess) {
            throw new UnauthorizedException("Unauthorized access");
        }
    }

    private void validateAllowedToEditMaintenanceTeam(String id) {
        MaintenanceTeam maintenanceTeam = findById(id);
        if (!isAllowedToEditMaintenanceTeam(maintenanceTeam)) {
            throw new ApplicationException(CANNOT_EDIT_MAINTENANCE_TEAM);
        }
    }

    private void validateAllowedToEditMaintenanceTeam(MaintenanceTeam maintenanceTeam) {
        if (!isAllowedToEditMaintenanceTeam(maintenanceTeam)) {
            throw new ApplicationException(CANNOT_EDIT_MAINTENANCE_TEAM);
        }
    }

    private boolean isAllowedToEditMaintenanceTeam(MaintenanceTeam maintenanceTeam) {
        return isMDBUser() || currentUserBT.getCurrentNodeId().equals(maintenanceTeam.managedByNodeRef.id);
    }

    private boolean isMDBUser() {
        return Objects.equals(currentUserBT.getCurrentUser().profile.pkiDn, SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY);
    }

    public MaintenanceTeam createMaintenanceTeam(MaintenanceTeam maintenanceTeam) {
        maintenanceTeam.managedByNodeRef = currentUserBT.getCurrentUser().profile.currentNodeRef;
        return microservice.createMaintenanceTeam(maintenanceTeam);
    }

    public MaintenanceTeam updateMaintenanceTeam(MaintenanceTeam maintenanceTeam) {
        validateAllowedToEditMaintenanceTeam(maintenanceTeam.getId());
        return microservice.updateMaintenanceTeam(maintenanceTeam);
    }

    public List<MaintenanceTeam> getMaintenanceTeams() {
        return microservice.getMaintenanceTeams();
    }

    public MaintenanceTeam deleteMaintenanceTeamById(@NotNull String id) {
        validateAllowedToEditMaintenanceTeam(id);
        return microservice.deleteMaintenanceTeamById(id);
    }

    public List<TechnicianTeamAssignment> getTechnicianTeamAssignments(String id) {
        return microservice.getTechnicianTeamAssignments(id);
    }

    public List<TechnicianRef> getAvailableTechniciansForAssignment(String id) {
        List<TechnicianTeamAssignment> technicianTeamAssignments = getTechnicianTeamAssignments(id);
        List<TechnicianRef> availableTechniciansByOrganizationId = technicianService.getAvailableTechniciansByOrganizationId(currentUserBT.getCurrentNodeId());
        return availableTechniciansByOrganizationId.stream()
                .filter(technicianRef -> technicianTeamAssignments.stream().noneMatch(technicianAssignment -> technicianRef.id.equals(technicianAssignment.technicianRef.id)))
                .collect(Collectors.toUnmodifiableList());
    }

    public TechnicianTeamAssignment addTechnicianTeamAssignment(String id, Boolean isLead, TechnicianRef technicianRef) {
        MaintenanceTeam maintenanceTeam = findById(id);
        validateAllowedToEditMaintenanceTeam(maintenanceTeam);
        TechnicianTeamAssignment technicianTeamAssignment = new TechnicianTeamAssignment();
        technicianTeamAssignment.technicianRef = technicianRef;
        technicianTeamAssignment.maintenanceTeamRef = maintenanceTeam.getRef();
        technicianTeamAssignment.dateAssigned = new Date();
        technicianTeamAssignment.isTeamLead = isLead;
        technicianTeamAssignment.isPrimaryAssignment = false;
        return technicianService.addTechnicianTeamAssignment(technicianTeamAssignment);
    }

    public TechnicianTeamAssignment updateTechnicianTeamAssignment(String id, TechnicianTeamAssignment technicianTeamAssignment) {
        validateAllowedToEditMaintenanceTeam(id);
        return technicianService.updateTechnicianTeamAssignment(technicianTeamAssignment.technicianRef.id, technicianTeamAssignment);
    }

    public void removeTechnicianTeamAssignment(String id, TechnicianTeamAssignment technicianTeamAssignment) {
        validateAllowedToEditMaintenanceTeam(id);
        technicianService.removeTechnicianTeamAssignment(technicianTeamAssignment.technicianRef.id, technicianTeamAssignment);
    }
}
