package logicole.apis.user;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.FilterRolesFromFeaturesWrapper;
import logicole.common.datamodels.user.FunctionalArea;
import logicole.common.datamodels.user.Role;
import logicole.common.datamodels.user.RoleFunctionalArea;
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

@Path("/role")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IRoleMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/doesRoleExistByName")
    Boolean doesRoleExistByName(@QueryParam("roleName") String roleName);

    @GET
    @Path("/renameRole")
    Role renameRole(@QueryParam("roleId") String roleId,
                    @QueryParam("newRoleName") String newRoleName) throws ObjectNotFoundException;

    @GET
    @Path("/deleteRoleById")
    Boolean deleteRoleById(@QueryParam("id") String id);

    @GET
    @Path("/getAllRoles")
    List<Role> getAllRoles();

    @GET
    @Path("/getRole")
    Role getRoleById(@QueryParam("roleId") String roleId) throws ObjectNotFoundException;

    @GET
    @Path("/getRoleByName")
    Role getRoleByName(@QueryParam("roleName") String roleName) throws ObjectNotFoundException;

    @POST
    @Path("/getRoles")
    List<Role> getRoles(String... roleIds) throws ObjectNotFoundException;

    @GET
    @Path("/getRolesByFunctionalArea")
    List<Role> getRolesByFunctionalArea(@QueryParam("functionalArea") String functionalArea);

    @GET
    @Path("/getRolesByNodeType")
    List<Role> getRolesByNodeType(@QueryParam("nodeTypeQ") String nodeTypeQ) throws ObjectNotFoundException;

    @POST
    @Path("/getRolesByRoleIdsAndOrgType")
    List<Role> getRolesByRoleIdsAndOrgType(@QueryParam("roleIds") List<String> roleIds,
                                           @QueryParam("organizationTypeRefId") String organizationTypeRefId,
                                           OrganizationRef organizationRef) throws ObjectNotFoundException;

    @GET
    @Path("/getRolesByRoleIdsAndOrgTypeIds")
    List<Role> getRolesByRoleIdsAndOrgTypeIds(@QueryParam("roleIds") List<String> roleIds,
                                              @QueryParam("orgTypeIds") List<String> orgTypeIds);

    @POST
    @Path("/createRole")
    Role createRole(Role role) throws ObjectNotFoundException;

    @POST
    @Path("/addRolePermission")
    Role addRolePermission(@QueryParam("roleId") String roleId,
                           @QueryParam("permissionId") String permissionId) throws ObjectNotFoundException;

    @POST
    @Path("/removeRolePermission")
    Role removeRolePermission(@QueryParam("roleId") String roleId,
                              @QueryParam("permissionId") String permissionId) throws ObjectNotFoundException;

    @GET
    @Path("/removePermissionFromRoles")
    Boolean removePermissionFromRoles(@QueryParam("permissionId") String permissionId);

    @POST
    @Path("/addRole")
    Role addRole(@QueryParam("roleId") String parentRoleId,
                 @QueryParam("childRoleId") String childRoleId) throws ObjectNotFoundException;

    @GET
    @Path("/getAllPermissions")
    List<RoleFunctionalArea> getAllPermissions();

    @GET
    @Path("/getRolesForPermission")
    List<Role> getRolesForPermission(@NotNull @QueryParam("permissionId") String permissionId);

    @POST
    @Path("/saveRolePermissions")
    Role saveRolePermissions(Role role) throws ObjectNotFoundException;

    @GET
    @Path("/activateRole")
    Role activateRole(@NotNull @QueryParam("roleId") String roleId) throws ObjectNotFoundException;

    @GET
    @Path("/deactivateRole")
    Role deactivateRole(@NotNull @QueryParam("roleId") String roleId) throws ObjectNotFoundException;

    @POST
    @Path("/toggleRoleEnabled")
    Role toggleRoleEnabled(String roleId) throws ObjectNotFoundException;

    @POST
    @Path("/saveRoleData")
    Role saveRoleData(Role role) throws ObjectNotFoundException;

    @GET
    @Path("/getRoleFunctionalAreaConfigs")
    List<FunctionalArea> getRoleFunctionalAreaConfigs();

    @POST
    @Path("/filterRolesFromFeatures")
    List<Role> filterRolesFromFeatures(FilterRolesFromFeaturesWrapper filterRolesFromFeaturesWrapper);

}
