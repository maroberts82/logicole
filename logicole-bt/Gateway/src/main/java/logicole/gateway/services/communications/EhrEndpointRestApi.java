package logicole.gateway.services.communications;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import logicole.common.datamodels.communications.ehr.EhrEndpoint;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.datamodels.communications.transmitproperty.CommunicationsDmlssHost;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import java.util.List;

@Api(tags = {"CommunicationsEhr"})
@ApplicationScoped
@Path("/communicationsEhr")
public class EhrEndpointRestApi extends ExternalRestApi<EhrEndpointService> {

    @GET
    @Path("/checkAllDmlssConnectivity")
    @ApiOperation(value = "Checks connections for each DMLSS site in the DmlssHost with an ip")
    public EhrRequestResponse checkAllDmlssConnectivity() {

        return service.checkAllDmlssConnectivity();
    }

    @POST
    @Path("/checkDmlssConnectivity")
    @ApiOperation(value = "Checks connections for selected DMLSS sites")
    public EhrRequestResponse checkDmlssConnectivity(List<String> dodaacs) {

        return service.checkDmlssConnectivity(dodaacs);
    }

    @GET
    @Path("/getCommunicationsDmlssHostList")
    @ApiOperation(value="Get the CommunicationsDmlssHost list.")
    public List<CommunicationsDmlssHost> getCommunicationsDmlssHostList() {
        return service.getCommunicationsDmlssHostList();
    }

    @GET
    @Path("/getEhrEndpoint")
    @ApiOperation(value="Get the EhrEndpoint.")
    public EhrEndpoint getEhrEndpoint() {
        return service.getEhrEndpoint();
    }

    @POST
    @Path("/saveEhrEndpoint")
    @ApiOperation(value="Save the EhrEndpoint.")
    public EhrEndpoint saveEhrEndpoint(EhrEndpoint ehrEndpoint) {
        return service.saveEhrEndpoint(ehrEndpoint);
    }
}
