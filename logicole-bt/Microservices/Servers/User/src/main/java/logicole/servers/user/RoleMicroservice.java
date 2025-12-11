package logicole.servers.user;

import logicole.apis.user.IRoleMicroserviceApi;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.FilterRolesFromFeaturesWrapper;
import logicole.common.datamodels.user.FunctionalArea;
import logicole.common.datamodels.user.Role;
import logicole.common.datamodels.user.RoleFunctionalArea;
import logicole.common.general.exception.ObjectNotFoundException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.user.business.RoleManager;
import logicole.servers.user.business.UserManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class RoleMicroservice extends Microservice implements IRoleMicroserviceApi {

    @Inject
    private RoleManager roleManager;
    @Inject
    private UserManager userManager;

    public RoleMicroservice() {
        super("User Role");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = roleManager;
    }

    public Boolean doesRoleExistByName(@QueryParam("roleName") String roleName) {
        return roleManager.doesRoleExistByName(roleName);
    }

    public Role renameRole(String roleId, String newRoleName) throws ObjectNotFoundException {
        return roleManager.renameRole(roleId, newRoleName);
    }

    @Override
    public Boolean deleteRoleById(String id) {
        return roleManager.deleteRoleById(id);
    }

    public List<Role> getAllRoles() {
        return roleManager.getAllRoles();
    }

    public Role getRoleById(@QueryParam("roleId") String roleId) throws ObjectNotFoundException {
        return roleManager.getRoleById(roleId);
    }

    public Role getRoleByName(@QueryParam("roleName") String roleName) throws ObjectNotFoundException {
        return roleManager.getRoleByName(roleName);
    }

    public List<Role> getRoles(String... roleIds) throws ObjectNotFoundException {
        return roleManager.getRoles(roleIds);
    }

    public List<Role> getRolesByFunctionalArea(@QueryParam("functionalArea") String functionalArea) {
        return roleManager.getRolesByFunctionalArea(functionalArea);
    }

    public List<Role> getRolesByNodeType(@QueryParam("nodeTypeQ") String nodeTypeQ) throws ObjectNotFoundException {
        return roleManager.getRolesByNodeType(nodeTypeQ);
    }

    public List<Role> getRolesByRoleIdsAndOrgType(@QueryParam("roleIds") List<String> roleIds,
                                                  @QueryParam("organizationTypeRefId") String organizationTypeRefId,
                                                  OrganizationRef organizationRef) throws ObjectNotFoundException {
        return roleManager.getRolesByRoleIdsAndOrgType(roleIds, organizationTypeRefId, organizationRef);
    }

    public List<Role> getRolesByRoleIdsAndOrgTypeIds(@QueryParam("roleIds") List<String> roleIds, @QueryParam("orgTypeIds") List<String> orgTypeIds) {
        return roleManager.getRolesByRoleIdsAndOrgTypeIds(roleIds, orgTypeIds);
    }

    public List<Role> getRolesForPermission(@NotNull @QueryParam("permissionId") String permissionId) {
        return roleManager.getRolesForPermission(permissionId);
    }

    public Role createRole(Role role) throws ObjectNotFoundException {
        return roleManager.createRole(role);
    }

    public Role addRolePermission(@QueryParam("roleId") String roleId,
                                  @QueryParam("permissionId") String permissionId) throws ObjectNotFoundException {
        return roleManager.addPermission(roleId, permissionId);
    }

    public Role removeRolePermission(@QueryParam("roleId") String roleId,
                                     @QueryParam("permissionId") String permissionId) throws ObjectNotFoundException {
        return roleManager.removePermission(roleId, permissionId);
    }

    public Boolean removePermissionFromRoles(@QueryParam("permissionId") String permissionId) {
        return roleManager.removePermissionFromRoles(permissionId);
    }

    public Role addRole(@QueryParam("roleId") String parentRoleId,
                        @QueryParam("childRoleId") String childRoleId) throws ObjectNotFoundException {
        return roleManager.addRole(childRoleId, childRoleId);
    }

    public List<RoleFunctionalArea> getAllPermissions() {
        return roleManager.getAllPermissions();
    }

    public Role saveRolePermissions(Role role) throws ObjectNotFoundException {
        return roleManager.saveRolePermissions(role);
    }

    public Role activateRole(@NotNull @QueryParam("roleId") String roleId) throws ObjectNotFoundException {
        return roleManager.setIsActive(roleId, true);
    }

    public Role deactivateRole(@NotNull @QueryParam("roleId") String roleId) throws ObjectNotFoundException {
        return roleManager.setIsActive(roleId, false);
    }

    public Role toggleRoleEnabled(String roleId) throws ObjectNotFoundException {
        return roleManager.toggleIsActive(roleId);
    }

    public Role saveRoleData(Role role) throws ObjectNotFoundException {
        return roleManager.saveRoleData(role);
    }

    public List<FunctionalArea> getRoleFunctionalAreaConfigs() {
        return roleManager.getRoleFunctionalAreaConfigs();
    }

    @Override
    public List<Role> filterRolesFromFeatures(FilterRolesFromFeaturesWrapper filterRolesFromFeaturesWrapper) {
        return userManager.filterRolesFromFeatures(filterRolesFromFeaturesWrapper);
    }

}
