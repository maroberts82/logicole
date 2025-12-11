package logicole.apis.abi.item;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.item.ItemTaskRequest;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/item/taskrequest")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IItemTaskRequestMicroserviceApi extends IMicroserviceApi {
    @GET
    @Path("/getAllItemTaskRequests")
    List<ItemTaskRequest> getAllItemTaskRequests();

    @GET
    @Path("/deleteTaskRequest")
    Integer deleteTaskRequest(@QueryParam("id") String id);

    @POST
    @Path("/saveRequest")
    ItemTaskRequest saveRequest(ItemTaskRequest request);

    @POST
    @Path("/updateStatus")
    ItemTaskRequest updateStatus(@QueryParam("id") String id, String status);

    @POST
    @Path("/addInformationMessage")
    ItemTaskRequest addInformationMessage(@QueryParam("id") String id, @QueryParam("category") String category, String message);

    @POST
    @Path("/addErrorMessage")
    ItemTaskRequest addErrorMessage(@QueryParam("id") String id, @QueryParam("category") String category, String message);

    @POST
    @Path("/addException")
    ItemTaskRequest addException(@QueryParam("id") String id, @QueryParam("category") String category, Exception exception);
}
