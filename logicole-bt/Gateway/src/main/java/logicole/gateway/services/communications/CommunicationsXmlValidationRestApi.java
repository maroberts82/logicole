package logicole.gateway.services.communications;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import logicole.common.datamodels.communications.maximo.MaximoDocument;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Api(tags = {"CommunicationsXmlValidation"})
@ApplicationScoped
@Path("/communicationsXmlValidation")
public class CommunicationsXmlValidationRestApi extends ExternalRestApi<CommunicationsXmlValidationService> {

    @POST
    @Path("/validateMaximoWorkOrder")
    @ApiOperation(value = "This accepts a MAXIMO work order XML which is marshalled to a MaximoDocument for validation.")
    @Consumes(MediaType.APPLICATION_XML)
    @Produces(MediaType.TEXT_PLAIN)
    public String validateMaximoWorkOrder(MaximoDocument workOrder) {
        return service.validateMaximoWorkOrder(workOrder);
    }
}
