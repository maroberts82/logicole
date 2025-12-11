package logicole.apis.communications;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.communications.ehr.EhrEndpoint;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.datamodels.communications.transmitproperty.CommunicationsDmlssHost;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/ehrEndpoint")
@Produces({MediaType.APPLICATION_JSON})
@Consumes(MediaType.APPLICATION_JSON)
public interface IEhrEndpointMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/checkDmlssConnectivity")
    EhrRequestResponse checkDmlssConnectivity(List<String> dodaacs);

    @GET
    @Path("/getCommunicationsDmlssHostList")
    List<CommunicationsDmlssHost> getCommunicationsDmlssHostList();

    @GET
    @Path("/getEhrEndpoint")
    EhrEndpoint getEhrEndpoint();

    @POST
    @Path ("/saveEhrEndpoint")
    EhrEndpoint saveEhrEndpoint(EhrEndpoint ehrEndpoint);
}
