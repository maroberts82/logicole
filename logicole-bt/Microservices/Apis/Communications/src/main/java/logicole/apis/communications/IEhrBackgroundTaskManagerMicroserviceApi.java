package logicole.apis.communications;

import logicole.common.api.IMicroserviceApi;

import javax.ws.rs.Consumes;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Path("/ehrBackgroundTaskManager")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IEhrBackgroundTaskManagerMicroserviceApi extends IMicroserviceApi {
}
