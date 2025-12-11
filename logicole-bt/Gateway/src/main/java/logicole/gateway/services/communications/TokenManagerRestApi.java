package logicole.gateway.services.communications;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import logicole.common.datamodels.communications.transmitproperty.LogiColeAuthToken;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.Path;

@Api(tags = {"TokenManager"})
@ApplicationScoped
@Path("/tokenManager")
public class TokenManagerRestApi extends ExternalRestApi<TokenManagerService> {

    @GET
    @Path("/getLogiColeAuthToken")
    @ApiOperation(value = "Get a LogiColeAuthToken object.")
    public LogiColeAuthToken getLogiColeAuthToken() {
        return service.getLogiColeAuthToken();
    }

}
