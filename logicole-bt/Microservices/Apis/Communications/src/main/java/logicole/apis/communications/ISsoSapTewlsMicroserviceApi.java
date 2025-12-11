package logicole.apis.communications;

import logicole.common.api.IMicroserviceApi;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Path("/ssoSapTewls")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ISsoSapTewlsMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getTewlsUrl")
    String getTewlsUrl();

    @GET
    @Path("/getSapTewlsToken")
    @Produces({MediaType.TEXT_PLAIN})
    String getSapTewlsToken();

}
