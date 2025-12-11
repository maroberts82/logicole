package logicole.gateway.services.maintenance;

import io.swagger.annotations.Api;
import logicole.common.datamodels.maintenance.team.MaintenanceTeam;
import logicole.common.datamodels.maintenance.technician.TechnicianRef;
import logicole.common.datamodels.maintenance.technician.TechnicianTeamAssignment;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.validation.constraints.NotNull;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import java.util.List;

@Api(tags = {"MaintenanceTeam"})
@ApplicationScoped
@Path("/maintenanceTeam")
public class MaintenanceTeamRestApi extends ExternalRestApi<MaintenanceTeamService> {

    @GET
    @Path("/findById")
    public MaintenanceTeam findById(@NotNull @QueryParam("id") String id) {
        return service.findById(id);
    }

    @POST
    @Path("/createMaintenanceTeam")
    public MaintenanceTeam createMaintenanceTeam(@NotNull MaintenanceTeam maintenanceTeam) {
        return service.createMaintenanceTeam(maintenanceTeam);
    }

    @POST
    @Path("/updateMaintenanceTeam")
    public MaintenanceTeam updateMaintenanceTeam(@NotNull MaintenanceTeam maintenanceTeam) {
        return service.updateMaintenanceTeam(maintenanceTeam);
    }

    @GET
    @Path("/getMaintenanceTeams")
    public List<MaintenanceTeam> getMaintenanceTeams() {
        return service.getMaintenanceTeams();
    }

    @GET
    @Path("/deleteMaintenanceTeamById")
    public MaintenanceTeam deleteMaintenanceTeamById(@NotNull @QueryParam("id") String id) {
        return service.deleteMaintenanceTeamById(id);
    }

    @GET
    @Path("/getTechnicianTeamAssignments")
    public List<TechnicianTeamAssignment> getTechnicianTeamAssignments(@NotNull @QueryParam("id") String id) {
        return service.getTechnicianTeamAssignments(id);
    }

    @GET
    @Path("/getAvailableTechniciansForAssignment")
    public List<TechnicianRef> getAvailableTechniciansForAssignment(@NotNull @QueryParam("id") String id) {
        return service.getAvailableTechniciansForAssignment(id);
    }

    @POST
    @Path("/addTechnicianTeamAssignment")
    public TechnicianTeamAssignment addTechnicianTeamAssignment(@NotNull @QueryParam("id") String id, @NotNull @QueryParam("isLead") Boolean isLead, @NotNull TechnicianRef technicianRef) {
        return service.addTechnicianTeamAssignment(id, isLead, technicianRef);
    }

    @POST
    @Path("/updateTechnicianTeamAssignment")
    public TechnicianTeamAssignment updateTechnicianTeamAssignment(@NotNull @QueryParam("id") String id, @NotNull TechnicianTeamAssignment technicianTeamAssignment) {
        return service.updateTechnicianTeamAssignment(id, technicianTeamAssignment);
    }

    @POST
    @Path("/removeTechnicianTeamAssignment")
    public void removeTechnicianTeamAssignment(@NotNull @QueryParam("id") String id, @NotNull TechnicianTeamAssignment technicianTeamAssignment) {
        service.removeTechnicianTeamAssignment(id, technicianTeamAssignment);
    }
}
