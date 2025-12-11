package logicole.apis.system;

import logicole.common.api.IMicroserviceApi;
import logicole.common.crossservice.sync.EDataReferenceEventType;
import logicole.common.datamodels.featureflag.FeatureFlag;
import logicole.common.datamodels.user.ElementRef;
import logicole.common.datamodels.user.EndpointRef;
import logicole.common.datamodels.user.PermissionRef;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.StateRef;

import java.util.List;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/featureFlag")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ISystemFeatureFlagMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getActiveFeatureFlags")
    List<FeatureFlag> getActiveFeatureFlags();

    @GET
    @Path("/getAllFeatureFlags")
    List<FeatureFlag> getAllFeatureFlags();

    @GET
    @Path("/getFeatureFlagsById")
    FeatureFlag getFeatureFlagById(@QueryParam("id") String id);

    @POST
    @Path("/updateFeatureFlag")
    FeatureFlag updateFeatureFlag(FeatureFlag featureFlag);

    @POST
    @Path("/deleteFeatureFlag")
    void deleteFeatureFlag(FeatureFlag featureFlag);

    @POST
    @Path("/createFeatureFlag")
    FeatureFlag createFeatureFlag(FeatureFlag featureFlag);

    @GET
    @Path("/isFeatureFlagActive")
    Boolean isFeatureFlagActive(@QueryParam("name") String name);

    @GET
    @Path("checkIfUserRequestFeatureFlagIsActive")
    boolean checkIfUserRequestFeatureFlagIsActive(@QueryParam("ancestry") String ancestry);

    @POST
    @Path("/updateIncludeOrganizations")
    FeatureFlag updateIncludeOrganizations(FeatureFlag featureFlag);

    @POST
    @Path("/updateExcludeOrganizations")
    FeatureFlag updateExcludeOrganizations(FeatureFlag featureFlag);

    @GET
    @Path("/updateRoleRef")
    Integer updateRoleRef(RoleRef roleRef, EDataReferenceEventType dataReferenceEventType);

    @GET
    @Path("/updatePermissionRef")
    Integer updatePermissionRef(PermissionRef permissionRef, EDataReferenceEventType dataReferenceEventType);

    @GET
    @Path("/updateStateRef")
    Integer updateStateRef(StateRef stateRef, EDataReferenceEventType dataReferenceEventType);

    @GET
    @Path("/updateElementRef")
    Integer updateElementRef(ElementRef elementRef, EDataReferenceEventType dataReferenceEventType);

    @GET
    @Path("/updateEndpointRef")
    Integer updateEndpointRef(EndpointRef endpointRef, EDataReferenceEventType dataReferenceEventType);

    @GET
    @Path("/getFeatureFlagByName")
    FeatureFlag getActiveFeatureFlagByName(@QueryParam("featureFlagName") String featureFlagName, @QueryParam("ancestry") String ancestry);

}
