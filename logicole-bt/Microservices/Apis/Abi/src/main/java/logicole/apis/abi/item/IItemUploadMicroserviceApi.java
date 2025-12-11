package logicole.apis.abi.item;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.item.ItemTaskRequest;
import logicole.common.datamodels.catalog.CatalogNote;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.List;


@Path("/item/upload")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IItemUploadMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/processUploadRequest")
    ItemTaskRequest processUploadRequest(@QueryParam("requestId") String requestId, String filePath);

}
