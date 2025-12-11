package logicole.apis.communications;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.communications.maximo.MaximoDocument;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Path("/xmlValidation")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_XML)
public interface ICommunicationsXmlValidationMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/validateMaximoWorkOrder")
    @Consumes(MediaType.APPLICATION_XML)
    @Produces(MediaType.TEXT_PLAIN)
    String validateMaximoWorkOrder(MaximoDocument workOrder);
}
