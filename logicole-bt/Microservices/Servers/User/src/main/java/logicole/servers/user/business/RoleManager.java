package logicole.servers.user.business;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.ECreateOrEditProfilePermissionIds;
import logicole.common.datamodels.user.FunctionalArea;
import logicole.common.datamodels.user.Permission;
import logicole.common.datamodels.user.PermissionRef;
import logicole.common.datamodels.user.Role;
import logicole.common.datamodels.user.RoleFunctionalArea;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.general.exception.ObjectNotFoundException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.user.dao.FunctionalAreaDao;
import logicole.servers.user.dao.PermissionDao;
import logicole.servers.user.dao.RoleDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static logicole.common.datamodels.user.RoleConstants.AUTHORIZED_ROLE_ID;
import static logicole.common.datamodels.user.RoleConstants.AUTHORIZED_ROLE_NAME;
import static logicole.common.datamodels.user.RoleConstants.PRE_ACCESS_ROLE_ID;
import static logicole.common.datamodels.user.RoleConstants.PRE_ACCESS_ROLE_NAME;
import static logicole.common.datamodels.user.RoleConstants.READ_ONLY_USER_REQUEST_MANAGEMENT_ROLE_ID;
import static logicole.common.datamodels.user.RoleConstants.ROLE_NOT_FOUND;
import static logicole.common.datamodels.user.RoleConstants.USER_ADMIN_MANAGER_ROLE_ID;
import static logicole.common.datamodels.user.RoleConstants.USER_MANAGER_ROLE_ID;
import static logicole.servers.user.business.UserRequestManager.ACCESS_MANAGER_ROLE_ID;
import static logicole.servers.user.business.UserRequestManager.ACCESS_REVIEWER_ROLE_ID;
import static logicole.servers.user.business.UserRequestManager.SUPERVISOR_ROLE_ID;

@ApplicationScoped
public class RoleManager extends BaseManager {

    @Inject
    private PermissionDao permissionDao;
    @Inject
    private PermissionMapper permissionMapper;
    @Inject
    private RoleDao roleDao;
    @Inject
    private UserManager userManager;
    @Inject
    private RoleUtil roleUtil;
    @Inject
    private FunctionalAreaDao functionalAreaDao;

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  roleDao;
    }

    // TODO: Call DAO to get the actual role, use app mem to store
    public RoleRef getAuthRoleRef() {
        RoleRef roleRef = new RoleRef();
        roleRef.id = AUTHORIZED_ROLE_ID;
        roleRef.name = AUTHORIZED_ROLE_NAME;
        return roleRef;
    }

    // TODO: Call DAO to get the actual role, use app mem to store
    public RoleRef getPreAccessRoleRef() {
        RoleRef roleRef = new RoleRef();
        roleRef.id = PRE_ACCESS_ROLE_ID;
        roleRef.name = PRE_ACCESS_ROLE_NAME;
        return roleRef;
    }

    public Boolean isRoleRefFound(String roleRefId, List<RoleRef> roleRefs) {
        Boolean isFound = false;
        for (RoleRef roleRef : roleRefs) {
            if (roleRef.getId() != null && roleRef.getId().equals(roleRefId)) {
                isFound = true;
                break;
            }
        }
        return isFound;
    }

    public Role addRole(@NotNull String roleId, @NotNull String childRoleId) throws ObjectNotFoundException {
        Role parent = getPersistedRoleById(roleId);
        Role child = getPersistedRoleById(childRoleId);
        List<Role> parentRoles = parent.roles;

        parentRoles.add(child);
        parent.updatedBy = getFullName();

        return roleDao.update(parent);
    }

    // Is this redundant to addRole?
    public Role createRole(@NotNull Role role) throws ObjectNotFoundException {

        Boolean isFound = doesRoleExistByName(role.name);
        Role updatedRole;
        role.updatedBy = getFullName();

        if (!isFound) {
            roleDao.insert(role);
            updatedRole = roleDao.findById(role.getId());
        } else {
            throw new ObjectNotFoundException(String.format("Role name already exists %s", role.name));
        }

        return updatedRole;
    }

    public Boolean doesRoleExistByName(@NotNull String roleName) {
        Boolean doesExist = false;
        String existingRoleName = roleDao.findRoleNameByName(roleName);
        if (!StringUtil.isEmptyOrNull(existingRoleName)) {
            doesExist = true;
        }
        return doesExist;
    }

    public List<Role> getAllRoles() {
        return roleDao.findAllAppRoles();
    }


    public Role getRoleById(@NotNull String roleId) throws ObjectNotFoundException {
        return getPersistedRoleById(roleId);
    }

    public Role getRoleByName(@NotNull String roleName) throws ObjectNotFoundException {
        return getPersistedRoleByName(roleName);
    }

    public List<Role> getRolesFromRoleRefs(List<RoleRef> roleRefs) {
        return roleUtil.getRolesByRefs(roleRefs);
    }

    public List<FunctionalArea> getRoleFunctionalAreaConfigs() {
        return functionalAreaDao.findAll();
    }

    public List<Role> getRoles(@NotNull String[] roleIds) throws ObjectNotFoundException {
        return roleDao.findByIds(roleIds);
    }

    public List<Role> getRolesByRoleIdsAndOrgType(List<String> roleIds, String organizationTypeRefId,
                                                  OrganizationRef organizationRef) throws ObjectNotFoundException {

        List<Role> roleDOs = new ArrayList<>();
        if (!StringUtil.isEmptyOrNull(organizationTypeRefId)) {
            roleDOs = roleDao.findByIdsAndNodeTypeId(organizationTypeRefId, ListUtil.listOfStringsToArray(roleIds));
        }

        // Override currentUserOrgRef if organizationRef is passed in
        OrganizationRef currentUserOrgRef = userManager.getUserProfile().currentNodeRef;
        if(organizationRef != null){
            currentUserOrgRef = organizationRef;
        }

        if (!userCanAssignManagerRoles(currentUserOrgRef)) {
            roleDOs = roleDOs.stream().filter(r -> !USER_ADMIN_MANAGER_ROLE_ID.equals(r.getId())).collect(Collectors.toList());
        }

        return roleDOs;
    }

    public List<Role> getRolesByRoleIdsAndOrgTypeIds(List<String> roleIds,
                                                     List<String> orgTypeIds) {

        Set<Role> allRoles = new HashSet<>();
        for (String orgTypeId : orgTypeIds) {
            allRoles.addAll(roleDao.findByIdsAndNodeTypeId(orgTypeId, ListUtil.listOfStringsToArray(roleIds)));
        }

        List<Role> filteredRoles = new ArrayList<>(allRoles);
        if (!roleUtil.isRootLevelUserWithAdminManagerRole(roleIds, orgTypeIds)) {
            filteredRoles = filteredRoles.stream().filter(r -> !USER_ADMIN_MANAGER_ROLE_ID.contains(r.name) || !USER_MANAGER_ROLE_ID.contains(r.name)).collect(Collectors.toList());
        }

        return filteredRoles;
    }

    public List<Role> getRolesByNodeType(@NotNull String nodeType) throws ObjectNotFoundException {
        return roleDao.findByNodeType(nodeType);
    }

    Role getPersistedRoleByName(String roleName) throws ObjectNotFoundException {
        List<Role> roles = roleDao.findByName(roleName);
        if (roles == null || roles.isEmpty()) {
            throw new ObjectNotFoundException(String.format(ROLE_NOT_FOUND, roleName));
        }
        return roles.get(0);
    }

    public Role getPersistedRoleById(String roleId) throws ObjectNotFoundException {
        Role role = roleDao.findById(roleId);
        if (role == null) {
            throw new ObjectNotFoundException(String.format(ROLE_NOT_FOUND, roleId));
        }
        return role;
    }

    public Role saveRolePermissions(@NotNull Role role) throws ObjectNotFoundException {
        Role persistedRole = this.getPersistedRoleById(role.getId());

        persistedRole.assignedPermissions = role.assignedPermissions;
        persistedRole.updatedBy = getFullName();
        roleDao.update(persistedRole);
        return getRoleById(role.getId());
    }

    public Role setIsActive(@NotNull String roleId, Boolean isActive) throws ObjectNotFoundException {
        Role role = getPersistedRoleById(roleId);
        if (isActive == null) {
            Boolean currentIsActive = (role.isActive == null) ? false : role.isActive;
            role.isActive = !currentIsActive;
        } else {
            role.isActive = isActive;
        }
        // TODO was merge
        role.updatedBy = getFullName();
        return roleDao.update(role);
    }

    public Role renameRole(@NotNull String roleId, @NotNull String newRoleName) throws ObjectNotFoundException {
        Role role = getPersistedRoleById(roleId);
        role.name = newRoleName;
        role.updatedBy = getFullName();
        // TODO was merge
        return roleDao.update(role);
    }

    public Role toggleIsActive(String roleId) throws ObjectNotFoundException {
        return this.setIsActive(roleId, null);
    }

    // Permission Logic
    public Role addPermission(@NotNull String roleId, @NotNull String permissionId) throws ObjectNotFoundException {
        return addPermission(roleId, permissionId, Boolean.TRUE);
    }

    public Role addPermission(@NotNull String roleId, @NotNull String permissionId, @NotNull Boolean allowed) throws ObjectNotFoundException {
        Role role = getPersistedRoleById(roleId);
        role = roleUtil.addPermissionToRole(role, permissionId, allowed);
        role.updatedBy = getFullName();
        role = roleDao.update(role);
        return role;
    }

    public List<RoleFunctionalArea> getAllPermissions() {
        List<Permission> permissionDOs = permissionDao.findAll();
        return permissionMapper.mapRoleFunctionalAreas(permissionDOs);
    }

    public Role removePermission(@NotNull String roleId, @NotNull String assignedPermissionId) throws ObjectNotFoundException {
        Role role = getPersistedRoleById(roleId);
        role = roleUtil.removePersistedPermission(role, assignedPermissionId);
        role.updatedBy = getFullName();
        return roleDao.update(role);
    }

    public Boolean removePermissionFromRoles(@NotNull String permissionId){
        List<Role> roles = roleDao.getRolesForPermission(permissionId);
        for(Role role : roles){
            role = roleUtil.removePersistedPermission(role, permissionId);
            role.updatedBy = getFullName();
            roleDao.update(role);
        }
        return true;
    }

    // Not currently used, but it could be if needed
    public Role setPermissionIsActive(@NotNull String roleId, @NotNull String assignedPermissionName)
            throws ObjectNotFoundException {
        Role role = getPersistedRoleById(roleId);

        List<PermissionRef> aperms = role.assignedPermissions;
        PermissionRef aperm = getAssignedPermission(aperms, assignedPermissionName);
        if (aperm == null) {
            throw new ObjectNotFoundException(String.format("Assigned permission %s was not found for Role %s",
                    assignedPermissionName, roleId));
        }
        role.updatedBy = getFullName();
        return roleDao.update(role);
    }

    public String getFullName() {
        return getCurrentUser().fullName;
    }

    private PermissionRef getAssignedPermission(List<PermissionRef> permissions, String permName) {
        PermissionRef aperm = null;
        for (PermissionRef perm : permissions) {
            if (permName.equals(perm.name)) {
                aperm = perm;
                break;
            }
        }
        return aperm;
    }

    public List<Role> getRolesForPermission(String permissionId) {
        return roleDao.getRolesForPermission(permissionId);
    }

    public List<Role> getRolesByFunctionalArea(@NotNull String functionalArea) {
        return roleDao.findByFunctionalArea(functionalArea);
    }

    public Role saveRoleData(@NotNull Role role) throws ObjectNotFoundException {

        Role persistedRole = this.getPersistedRoleById(role.getId());

        persistedRole = roleUtil.mergeRoleShallow(persistedRole, role);
        persistedRole.updatedBy = getFullName();
        return roleDao.update(persistedRole);
    }

    public List<RoleRef> getSysRoles(List<String> roleIds) {
        List<Role> roles = roleDao.findSysRolesById(roleIds);
        List<RoleRef> roleRefs = new ArrayList<>();
        for (Role role : roles) {
            roleRefs.add(role.getRef());
        }
        return roleRefs;
    }

    public Boolean deleteRoleById(String id) {
        Boolean isRoleRemoved;
        isRoleRemoved = userManager.removeRoleFromProfiles(id);
        roleDao.deleteById(id);
        return isRoleRemoved;
    }

    public boolean determineIfRoleWithAssignableRolesAssigned(boolean isUserRequestFeatureFlagActive, List<RoleRef> roleRefs) {
        boolean isRoleWithAssignableRolesAssigned = false;
        List<RoleRef> roleRefsWithAssignableRoles;

        List<String> roleIdsWithCreateEditProfilePermission = getRoleIdsWithCreateEditProfilePermission(isUserRequestFeatureFlagActive);

        if (!roleIdsWithCreateEditProfilePermission.isEmpty()) {
            for (String id : roleIdsWithCreateEditProfilePermission) {
                roleRefsWithAssignableRoles = roleRefs.stream().filter(roleRef -> id.equals(roleRef.getId()))
                        .collect(Collectors.toList());

                if (!roleRefsWithAssignableRoles.isEmpty()) {
                    isRoleWithAssignableRolesAssigned = true;
                    break;
                }
            }
        }
        return isRoleWithAssignableRolesAssigned;
    }

    public List<String> getRoleIdsWithCreateEditProfilePermission(boolean isUserRequestFeatureFlagActive) {
        List<String> roleIdsWithCreateEditProfilePermission = new ArrayList<>();
        List<String> canCreateEditProfilePermissionIds = Stream.of(ECreateOrEditProfilePermissionIds.values())
                .map(e -> e.displayText)
                .collect(Collectors.toList());

        if (!canCreateEditProfilePermissionIds.isEmpty()) {
            List<Role> rolesWithCreateEditProfilePermission = roleDao.getRolesForPermissions(canCreateEditProfilePermissionIds);
            if (!rolesWithCreateEditProfilePermission.isEmpty()) {
                roleIdsWithCreateEditProfilePermission = rolesWithCreateEditProfilePermission.stream()
                        .map(PersistedEntity::getId)
                        .collect(Collectors.toList());

                if (!isUserRequestFeatureFlagActive) {
                    roleIdsWithCreateEditProfilePermission = roleIdsWithCreateEditProfilePermission.stream()
                            .filter(id -> !SUPERVISOR_ROLE_ID.equals(id))
                            .filter(id -> !ACCESS_MANAGER_ROLE_ID.equals(id))
                            .filter(id -> !ACCESS_REVIEWER_ROLE_ID.equals(id))
                            .filter(id -> !READ_ONLY_USER_REQUEST_MANAGEMENT_ROLE_ID.equals(id))
                            .collect(Collectors.toList());
                }
            }
        }
        return roleIdsWithCreateEditProfilePermission;
    }

    public boolean assignedRolesIncludeManagerRoles(List<RoleRef> roleRefs) {
        return roleRefs.stream().anyMatch(ref -> roleDao.isManagerRole(ref.id));
    }

    public boolean userCanAssignManagerRoles(OrganizationRef organizationRef) {
        return roleUtil.isRootLevelUserWithAdminManagerRole(getCurrentUser(), organizationRef);
    }

    public List<Role> getRealPropertyAssignableRoles() {
        return roleDao.getRealPropertyAssignableRoles();
    }

    public List<Role> getLogisticsAssignableRoles() {
        return roleDao.getLogisticsAssignableRoles();
    }

    public List<Role> getSlepAssignableRoles() {
        return roleDao.getSlepAssignableRoles();
    }
}
