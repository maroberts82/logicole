package logicole.apis.inventory;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.inventory.Return.InventoryReturn;
import logicole.common.datamodels.inventory.Return.ReturnType;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/returns")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IReturnsMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getReturnRecordById")
    InventoryReturn getReturnRecordById(@QueryParam("inventoryReturnId") String inventoryReturnId);

    @GET
    @Path("/getReturnRecordsByOrgId")
    List<InventoryReturn> getReturnRecordsByOrgId(@QueryParam("orgId") String orgId);

    @GET
    @Path("/getReturnTypes")
    List<ReturnType> getReturnTypes();

    @POST
    @Path("/saveReturnInfo")
    InventoryReturn saveReturnInfo(InventoryReturn returnRecord);

    @POST
    @Path("/saveReturnPickupInfo")
    InventoryReturn saveReturnPickupInfo(InventoryReturn returnRecord);

    @POST
    @Path("/saveReturnDispositionInfo")
    InventoryReturn saveReturnDispositionInfo(@QueryParam("dispositionType") String dispositionType, InventoryReturn returnRecord);

    @POST
    @Path("/completeReturn")
    InventoryReturn completeReturn(InventoryReturn returnRecord);

    @POST
    @Path("/cancelReturn")
    InventoryReturn cancelReturn(InventoryReturn returnRecord);




}
