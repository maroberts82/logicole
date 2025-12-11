package logicole.apis.organization;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.organization.BusinessServiceDefinition;
import logicole.common.datamodels.organization.EEngagementModel;
import logicole.common.datamodels.user.RoleRef;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/businessServiceDefinition")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IBusinessServiceDefinitionMicroserviceApi extends IMicroserviceApi {


    @POST
    @Path("/addBusinessServiceDefinition")
    BusinessServiceDefinition addBusinessServiceDefinition(BusinessServiceDefinition businessService);

    @POST
    @Path("/updateBusinessServiceDefinition")
    BusinessServiceDefinition updateBusinessServiceDefinition(BusinessServiceDefinition businessService);

    @GET
    @Path("/getBusinessServiceDefinition")
    BusinessServiceDefinition getBusinessServiceDefinition(@QueryParam("businessServiceId") String businessServiceId);

    @GET
    @Path("/deleteBusinessServiceDefinition")
    void deleteBusinessServiceDefinition(@QueryParam("id") String id);

    @POST
    @Path("/updateRoles")
    BusinessServiceDefinition updateRoles(@QueryParam("businessServiceDefinitionId") String businessServiceDefinitionId,
                                          @QueryParam("engagementModel") EEngagementModel engagementModel,
                                          List<RoleRef> roleRefs);
    @GET
    @Path("/getBusinessServiceDefinitionRoleRefs")
    List<RoleRef> getBusinessServiceDefinitionRoleRefs(@QueryParam("businessServiceDefinitionId") String businessServiceDefinitionId,
                                                       @QueryParam("engagementModel") EEngagementModel engagementModel);

    @GET
    @Path("/getAllBusinessServiceDefinitions")
    List<BusinessServiceDefinition> getAllBusinessServiceDefinitions();


}
