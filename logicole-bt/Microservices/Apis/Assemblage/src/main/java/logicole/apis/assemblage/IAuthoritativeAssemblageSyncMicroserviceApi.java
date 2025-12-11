package logicole.apis.assemblage;

import logicole.common.api.IMicroserviceApi;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/authoritativeAssemblageSync")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAuthoritativeAssemblageSyncMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/syncAuthoritativeAssemblages")
    void syncAuthoritativeAssemblages();

}
