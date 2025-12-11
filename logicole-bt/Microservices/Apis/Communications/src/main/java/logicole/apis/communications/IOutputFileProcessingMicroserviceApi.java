package logicole.apis.communications;

import logicole.common.api.IMicroserviceApi;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/outputFileProcessing")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IOutputFileProcessingMicroserviceApi extends IMicroserviceApi {

}
