package logicole.apis.abi;

import logicole.common.api.IMicroserviceApi;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/toSiteRecordLink")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAbiToSiteRecordLinkMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/updateSiteCountForEnterpriseProductIdentifier")
    Integer updateSiteCountForEnterpriseProductIdentifier(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier, Integer siteCount);

    @POST
    @Path("/updateStagingSiteCountForEnterpriseProductIdentifier")
    Integer updateStagingSiteCountForEnterpriseProductIdentifier(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier, Integer siteCount);
}


