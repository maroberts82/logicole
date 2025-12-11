package logicole.gateway.services.maintenance;

import io.swagger.annotations.Api;
import logicole.common.datamodels.maintenance.activity.MaintenanceActivity;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.validation.constraints.NotNull;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import java.util.List;

@Api(tags = {"MaintenanceActivity"})
@ApplicationScoped
@Path("/maintenanceActivity")
public class MaintenanceActivityRestApi extends ExternalRestApi<MaintenanceActivityService> {

    @GET
    @Path("/findById")
    public MaintenanceActivity findById(@NotNull @QueryParam("id") String id) {
        return service.findById(id);
    }

    @POST
    @Path("/createMaintenanceActivity")
    public MaintenanceActivity createMaintenanceActivity(@NotNull MaintenanceActivity activity) {
        return service.createMaintenanceActivity(activity);
    }

    @GET
    @Path("/getMaintenanceActivities")
    public List<MaintenanceActivity> getMaintenanceActivities() {
        return service.getMaintenanceActivities();
    }

}
