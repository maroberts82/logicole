package logicole.apis.abi;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.Business;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/EnterpriseCataloglookup")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IEnterpriseCatalogLookupMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getBusinessByName")
    Business getBusinessByName(@QueryParam("manufacturerName") String manufacturerName);

    @GET
    @Path("/getProvisionalEPI")
    @Produces(MediaType.TEXT_PLAIN)
    String getProvisionalEPI(@QueryParam("manufacturerName") String manufacturerName, @QueryParam("manufacturerPartNumber") String manufacturerPartNumber);
}
