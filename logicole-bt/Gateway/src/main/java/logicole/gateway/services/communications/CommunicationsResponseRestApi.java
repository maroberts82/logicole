package logicole.gateway.services.communications;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import logicole.common.datamodels.communications.response.CommunicationResponse;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.gateway.rest.ExternalRestApi;

import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;

@Api(tags = {"CommunicationsResponse"})
@ApplicationScoped
@Path("/communicationsResponse")
public class CommunicationsResponseRestApi extends ExternalRestApi<CommunicationsResponseService> {

    @GET
    @Path("/getCommunicationResponseById")
    @ApiOperation(value = "Get communication response by id.")
    public CommunicationResponse getCommunicationResponseById(@QueryParam("id") String id) {
        return service.getCommunicationResponseById(id);
    }

    @GET
    @Path("/getCommunicationResponseList")
    @ApiOperation(value = "Get a list of communication responses for the current user's organization id.")
    public List<CommunicationResponse> getCommunicationResponseList() {
        return service.getCommunicationResponseList();
    }

    @GET
    @Path("/getCommunicationResponseListForOrganizationId")
    @ApiOperation(value = "Get a list of communication responses for a specified organization id")
    public List<CommunicationResponse> getCommunicationResponseListForOrganizationId(@QueryParam("organizationId") String organizationId) {
        return service.getCommunicationResponseListForOrganizationId(organizationId);
    }

    @POST
    @Path("/saveCommunicationResponse")
    @ApiOperation(value = "Save communication response.")
    public CommunicationResponse saveCommunicationResponse(CommunicationResponse response) {
        return service.saveCommunicationResponse(response);
    }

    @GET
    @Path("/getCommunicationsMaximoResponseById")
    @ApiOperation(value = "Get a Maximo response document by ID.")
    public CommunicationsMaximoResponse getCommunicationsMaximoResponseById(@QueryParam("id") String id) {
        return service.getCommunicationsMaximoResponseById(id);
    }

    @GET
    @Path("/getCommunicationsMaximoResponseList")
    @ApiOperation(value = "Get a list of Maximo response documents by organization ID.")
    public List<CommunicationsMaximoResponse> getCommunicationsMaximoResponseList(@QueryParam("organizationId") String organizationId){
        return service.getCommunicationsMaximoResponseList(organizationId);
    }

    @GET
    @Path("/getCommunicationsMaximoResponseByRequestUuid")
    @ApiOperation(value = "Get Maximo response document by requestUuid.")
    public CommunicationsMaximoResponse getCommunicationsMaximoResponseByRequestUuid(@QueryParam("requestUuid") String requestUuid) {
        return service.getCommunicationsMaximoResponseByRequestUuid(requestUuid);
    }

    @POST
    @Path("/saveMaximoResponse")
    @ApiOperation(value = "Save the specified CommunicationsMaximoResponse document.")
    public CommunicationsMaximoResponse saveMaximoResponse(CommunicationsMaximoResponse maximoResponse) {
        return service.saveMaximoResponse(maximoResponse);
    }
}
