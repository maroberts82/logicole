package logicole.apis.maintenance;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.maintenance.plan.MaintenanceInterval;
import logicole.common.datamodels.maintenance.plan.MaintenancePlan;
import logicole.common.datamodels.maintenance.plan.MaintenancePlanUpdateWrapper;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedure;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/maintenancePlan")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IMaintenancePlanMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/findById")
    MaintenancePlan findById(@NotNull @QueryParam("id") String id);

    @POST
    @Path("/createMaintenancePlan")
    MaintenancePlan createMaintenancePlan(MaintenancePlan maintenancePlan);

    @POST
    @Path("/updateMaintenancePlanDetail")
    MaintenancePlanUpdateWrapper updateMaintenancePlanDetail(MaintenancePlan maintenancePlan);

    @POST
    @Path("updateSiteProcedureForAgencyPlan")
    MaintenancePlanUpdateWrapper updateSiteProcedureForAgencyPlan(@NotNull MaintenancePlan maintenancePlan, @NotNull @QueryParam("ancestry") String ancestry);

    @POST
    @Path("/cloneMaintenancePlan")
    MaintenancePlan cloneMaintenancePlan(@NotNull @QueryParam("id") String id, @QueryParam("level") Integer level);

    @POST
    @Path("/getMaintenancePlanSearchResults")
    SearchResult<MaintenancePlan> getMaintenancePlanSearchResults(SearchInput searchInput, @QueryParam("ancestry") String ancestry, @QueryParam("level") Integer level);

    @GET
    @Path("/getMaintenanceIntervals")
    List<MaintenanceInterval> getMaintenanceIntervals();

    @GET
    @Path("/deleteById")
    MaintenancePlan deleteById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getMaintenancePlansForMaintenanceProcedure")
    List<MaintenancePlan> getMaintenancePlansForMaintenanceProcedure(@NotNull @QueryParam("id") String id);

    @POST
    @Path("/updateMaintenanceProcedureReferences")
    void updateMaintenanceProcedureReferences(MaintenanceProcedure maintenanceProcedure);
}
