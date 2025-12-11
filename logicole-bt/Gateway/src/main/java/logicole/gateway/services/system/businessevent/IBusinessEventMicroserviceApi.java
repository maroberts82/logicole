package logicole.gateway.services.system.businessevent;

import logicole.common.api.IMicroserviceApi;

import javax.ws.rs.Consumes;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Path("/businessEventHistory")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IBusinessEventMicroserviceApi extends IMicroserviceApi {

}
