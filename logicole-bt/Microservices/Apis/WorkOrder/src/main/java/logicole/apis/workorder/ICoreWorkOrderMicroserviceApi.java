package logicole.apis.workorder;

import logicole.common.api.IConfigurationMicroserviceApi;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.workorder.WorkOrder;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/coreWorkOrder")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ICoreWorkOrderMicroserviceApi extends IConfigurationMicroserviceApi {

    @GET
    @Path("/findById")
    WorkOrder findById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getAssociateWorkOrders")
    List<WorkOrder> getAssociateWorkOrders(@NotNull @QueryParam("workOrderId") String workOrderId);

    @GET
    @Path("/getAssociateAndNonAssociateWorkOrders")
    List<WorkOrder> getAssociateAndNonAssociateWorkOrders(@NotNull @QueryParam("workOrderId") String workOrderId);

    @POST
    @Path("/updateAssociateWorkOrders")
    WorkOrder updateAssociateWorkOrders(@NotNull WorkOrder workOrder);

    @GET
    @Path("/getWorkOrderSearchEngine")
    ESearchEngine getWorkOrderSearchEngine();

    @POST
    @Path("/getWorkOrderSearchResults")
    SearchResult<WorkOrder> getWorkOrderSearchResults(SearchInput searchInput);
}
