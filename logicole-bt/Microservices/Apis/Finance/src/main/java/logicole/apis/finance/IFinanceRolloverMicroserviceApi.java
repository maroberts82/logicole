package logicole.apis.finance;

import logicole.common.api.IMicroserviceApi;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/rollover")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IFinanceRolloverMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/rolloverOrg")
    void rolloverOrg(@QueryParam("rolloverOrg") String orgId);
}
