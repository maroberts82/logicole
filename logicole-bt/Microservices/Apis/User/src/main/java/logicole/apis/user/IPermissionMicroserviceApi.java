package logicole.apis.user;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.featureflag.FeatureFlagRef;
import logicole.common.datamodels.user.Element;
import logicole.common.datamodels.user.Endpoint;
import logicole.common.datamodels.user.Permission;
import logicole.common.datamodels.user.BiReport;

import logicole.common.datamodels.user.State;
import logicole.common.general.exception.ObjectNotFoundException;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/permission")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IPermissionMicroserviceApi extends IMicroserviceApi {

    // Permissions
    @GET
    @Path("/getAllPermissionsFull")
    List<Permission> getFullPermissions();

    @GET
    @Path("/getPermissionById")
    Permission getPermissionById(@QueryParam("id") String id);

    @POST
    @Path("/createPermission")
    Permission createPermission(Permission permission);

    @POST
    @Path("/savePermissionEndpoints")
    Permission savePermissionEndpoints(Permission permission) throws ObjectNotFoundException;

    @POST
    @Path("/savePermissionStates")
    Permission savePermissionStates(Permission permission) throws ObjectNotFoundException;

    @POST
    @Path("/savePermissionElements")
    Permission savePermissionElements(Permission permission) throws ObjectNotFoundException;

    @POST
    @Path("/savePermissionReports")
    Permission savePermissionReports(Permission permission) throws ObjectNotFoundException;

    @POST
    @Path("/savePermissionDetailed")
    Permission savePermission(Permission permission) throws ObjectNotFoundException;

    @GET
    @Path("/getPermNamesByElement")
    List<String> getPermissionNamesByElement(@QueryParam("elementName") String elementName);

    @GET
    @Path("/getPermNamesByEndpoint")
    List<String> getPermissionNamesByEndpoint(@QueryParam("endpointName") String endpointName);

    @GET
    @Path("/getPermNamesByState")
    List<String> getPermissionNamesByState(@QueryParam("stateName") String stateName);

    @GET
    @Path("/getPermNamesByReport")
    List<String> getPermissionNamesByReport(@QueryParam("reportName") String reportName);

    // Elements
    @GET
    @Path("/getAllElements")
    List<Element> getAllElements();

    @GET
    @Path("/doesElementExistByName")
    Boolean doesElementExistByName(@QueryParam("elementName") String elementName);

    @POST
    @Path("/saveElement")
    Element saveElement(Element element);

    @POST
    @Path("/createElement")
    Element createElement(Element element);

    @GET
    @Path("/deleteElement")
    public Boolean deleteElement(@NotNull @QueryParam("id") String id);

    // Endpoints
    @GET
    @Path("/getAllEnpoints")
    List<Endpoint> getAllEndpoints();

    @GET
    @Path("/getAllEndpointsNotCached")
    List<Endpoint> getAllEndpointsNotCached();

    @GET
    @Path("/doesEndpointExistByBusinessMethod")
    Boolean doesEndpointExistByBusinessMethod(@QueryParam("businessMethod") String businessMethod);

    @POST
    @Path("/createEndpoint")
    Endpoint createEndpoint(Endpoint endpoint);

    @POST
    @Path("/saveEndpoint")
    Endpoint saveEndpoint(Endpoint endpoint);

    @GET
    @Path("/deleteEndpoint")
    public Boolean deleteEndpoint(@NotNull @QueryParam("id") String id);

    // States
    @GET
    @Path("/getAllStates")
    List<State> getAllStates();

    @GET
    @Path("/doesStateExistByName")
    Boolean doesStateExistByName(@QueryParam("stateName") String stateName);

    @POST
    @Path("/saveState")
    State saveState(State state);

    @POST
    @Path("/createState")
    State createState(State state) ;

    @GET
    @Path("/deleteState")
    public Boolean deleteState(@NotNull @QueryParam("id") String id);


    // Reports
    @GET
    @Path("/getAllReports")
    List<BiReport> getAllReports();

    @GET
    @Path("/doesReportExistByName")
    Boolean doesReportExistByName(@QueryParam("reportName") String reportName);

    @POST
    @Path("/saveReport")
    BiReport saveReport(BiReport biReport);

    @POST
    @Path("/createReport")
    BiReport createReport(BiReport biReport);

    @GET
    @Path("/deleteReport")
    Boolean deleteReport(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getReportsForFeatureFlag")
    List<BiReport> getReportsForFeatureFlag(@QueryParam("featureFlagId") String featureFlagId);

    @GET
    @Path("/getReportsByReportId")
    List<BiReport> getReportsByReportId(@QueryParam("id") String reportId);

    /***/

    @GET
    @Path("/getPermission")
    Permission getPermission(@QueryParam("permissionId") String permissionId);

    @GET
    @Path("/getPermissionsForState")
    List<Permission> getPermissionsForState(@QueryParam("id") String id);

    @GET
    @Path("/getPermissionsForElement")
    List<Permission> getPermissionsForElement(@QueryParam("id") String id);

    @GET
    @Path("/getPermissionsForEndpoint")
    List<Permission> getPermissionsForEndpoint(@QueryParam("id") String id);

    @GET
    @Path("/getPermissionsForReport")
    List<Permission> getPermissionsForReport(@QueryParam("id") String id);

    @GET
    @Path("/deletePermission")
    public Boolean deletePermission(@NotNull @QueryParam("id") String id);

    @POST
    @Path("addReportFeatureFlag")
    BiReport addReportFeatureFlag(BiReport report);

    @POST
    @Path("removeReportFeatureFlag")
    BiReport removeReportFeatureFlag(BiReport report);

    @POST
    @Path("removeReportFeatureFlags")
    void removeReportFeatureFlags(FeatureFlagRef featureFlagRef);

    @POST
    @Path("updateReportFeatureFlags")
    void updateReportFeatureFlags(FeatureFlagRef featureFlagRef);
}
