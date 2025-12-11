package logicole.apis.maintenance;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.maintenance.team.MaintenanceTeam;
import logicole.common.datamodels.maintenance.technician.TechnicianTeamAssignment;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/maintenanceTeam")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IMaintenanceTeamMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/findById")
    MaintenanceTeam findById(@NotNull @QueryParam("id") String id);

    @POST
    @Path("/createMaintenanceTeam")
    MaintenanceTeam createMaintenanceTeam(@NotNull MaintenanceTeam maintenanceTeam);

    @GET
    @Path("/getMaintenanceTeams")
    List<MaintenanceTeam> getMaintenanceTeams();

    @GET
    @Path("/deleteMaintenanceTeamById")
    MaintenanceTeam deleteMaintenanceTeamById(@NotNull @QueryParam("id") String id);

    @POST
    @Path("/updateMaintenanceTeam")
    MaintenanceTeam updateMaintenanceTeam(@NotNull MaintenanceTeam maintenanceTeam);

    @GET
    @Path("/getTechnicianTeamAssignments")
    List<TechnicianTeamAssignment> getTechnicianTeamAssignments(@NotNull @QueryParam("id") String id);
}
