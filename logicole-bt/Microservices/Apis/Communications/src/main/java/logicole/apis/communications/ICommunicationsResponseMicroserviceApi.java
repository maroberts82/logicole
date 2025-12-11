package logicole.apis.communications;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.communications.response.CommunicationResponse;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.organization.OrganizationRef;

import java.util.List;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

@Path("/response")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ICommunicationsResponseMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getCommunicationResponseById")
    CommunicationResponse getCommunicationResponseById(@QueryParam("id") String id);

    @GET
    @Path("/getCommunicationResponseList")
    List<CommunicationResponse> getCommunicationResponseList(@QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getCommunicationResponseListForOrganizationId")
    List<CommunicationResponse> getCommunicationResponseListForOrganizationId(@QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getCommunicationResponseByImageDataId")
    CommunicationResponse getCommunicationResponseByImageDataId(@QueryParam("imageDataId") String imageDataId);

    @POST
    @Path("/saveCommunicationResponse")
    CommunicationResponse saveCommunicationResponse(CommunicationResponse response);

    @GET
    @Path("/getCommunicationsMaximoResponseById")
    CommunicationsMaximoResponse getCommunicationsMaximoResponseById(@QueryParam("id") String id);

    @GET
    @Path("/getCommunicationsMaximoResponseList")
    List<CommunicationsMaximoResponse> getCommunicationsMaximoResponseList(@QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getCommunicationsMaximoResponseByRequestUuid")
    CommunicationsMaximoResponse getCommunicationsMaximoResponseByRequestUuid(@QueryParam("requestUuid") String requestUuid);

    @POST
    @Path("/saveMaximoResponse")
    CommunicationsMaximoResponse saveMaximoResponse(CommunicationsMaximoResponse maximoResponse);

    @POST
    @Path("/updateCommunicationResponseNodeRef")
    void updateCommunicationResponseNodeRef(OrganizationRef organizationRef);
}
