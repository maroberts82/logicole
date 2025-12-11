package logicole.gateway.remote;

import logicole.common.api.IMicroserviceApi;

import javax.ws.rs.Consumes;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IDefaultRemoteApi extends IMicroserviceApi  {

}
