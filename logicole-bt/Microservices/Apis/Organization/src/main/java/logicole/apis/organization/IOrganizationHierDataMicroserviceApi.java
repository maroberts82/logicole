package logicole.apis.organization;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.general.EHDataType;
import logicole.common.datamodels.general.HierData;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

@Path("/organizationHierData")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IOrganizationHierDataMicroserviceApi extends IMicroserviceApi {
    @POST
    @Path("/setHierDataRawValue")
    void setHierDataRawValue(@QueryParam("nodeId") String nodeId, @QueryParam("dataType") EHDataType dataType, String jsonValue);

    @GET
    @Path("/clearData")
    void clearData(@QueryParam("nodeId") String nodeId, @QueryParam("dataType") EHDataType dataType);

    @GET
    @Path("/getHierData")
    HierData getHierData(@QueryParam("nodeId") String nodeId,  @QueryParam("dataType") EHDataType dataType);

    @GET
    @Path("/getHierDataRawValue")
    String getHierDataRawValue(@QueryParam("nodeId") String nodeId,  @QueryParam("dataType") EHDataType dataType);

    @GET
    @Path("/removeHierData")
    void removeHierData(@QueryParam("nodeId") String nodeId, @QueryParam("dataType") EHDataType dataType);

}
