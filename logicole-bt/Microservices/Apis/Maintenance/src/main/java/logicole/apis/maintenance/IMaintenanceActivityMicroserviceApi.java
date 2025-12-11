package logicole.apis.maintenance;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.maintenance.activity.MaintenanceActivity;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/maintenanceActivity")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IMaintenanceActivityMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/findById")
    MaintenanceActivity findById(@NotNull @QueryParam("id") String id);

    @POST
    @Path("/createMaintenanceActivity")
    MaintenanceActivity createMaintenanceActivity(@NotNull MaintenanceActivity maintenanceActivity);

    @GET
    @Path("/getMaintenanceActivities")
    List<MaintenanceActivity> getMaintenanceActivities();


}
