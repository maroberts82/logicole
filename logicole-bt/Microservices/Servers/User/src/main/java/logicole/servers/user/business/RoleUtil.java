package logicole.servers.user.business;

import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.datamodels.user.PermissionRef;
import logicole.common.datamodels.user.Role;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.util.ListUtil;
import logicole.servers.user.dao.PermissionDao;
import logicole.servers.user.dao.RoleDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

import static logicole.common.datamodels.user.RoleConstants.USER_ADMIN_MANAGER_ROLE_ID;

@ApplicationScoped
public class RoleUtil {

    @Inject
    private RoleDao roleDao;
    @Inject
    private PermissionDao permissionDao;
    @Inject
    private ListUtil listUtil;
    @Inject
    private CurrentUserManager currentUserManager;

    public Role mergeRoleShallow(Role toRole, Role fromRole) {
        toRole.isActive = fromRole.isActive;
        toRole.name = fromRole.name;
        toRole.setId(fromRole.getId());
        toRole.functionalArea = fromRole.functionalArea;
        toRole.description = fromRole.description;
        toRole.nodeTypeRefs = fromRole.nodeTypeRefs;
        return toRole;
    }

    public Role removePersistedPermission(Role role, String permissionId) {
        PermissionRef removeMe = null;
        for(PermissionRef permissionRef: role.assignedPermissions) {
            if (permissionRef.id.equals(permissionId)) {
                removeMe = permissionRef;
            }
        }
        if (removeMe != null) {
            role.assignedPermissions.remove(removeMe);
        }

        return role;
    }

    public Role addPermissionToRole(Role role, String permissionId, boolean allowed) {
        PermissionRef perm = permissionDao.getPermissionRef(permissionId);
        role.assignedPermissions.add(perm);

        return role;
    }

    public Role updatePermissions(Role persistedRole, List<PermissionRef> permsToUpdate) {
        listUtil.updateItems(persistedRole.assignedPermissions, permsToUpdate);
        return persistedRole;
    }

    public void allowActiveRolesFromProfile(List<UserProfile> profiles) {
        for (UserProfile profile : profiles) {
            List<Role> roles = getRolesByRefs(profile.roleRefs);
            allowActiveRoles(roles);
        }
    }

    public void allowActiveRoles(UserProfile profile) {
        List<Role> roles = getRolesByRefs(profile.roleRefs);
        allowActiveRoles(roles);
    }

    public void allowActiveRoles(List<Role> roles) {
        Iterator<Role> iter = roles.iterator();
        while (iter.hasNext()) {
            Role role = iter.next();
            if (!role.isActive) {
                iter.remove();
            }
        }
    }

    public List<Role> getRolesByRefs(List<RoleRef> roleRefs) {

        // Uses List Stream to map and pull out id from a list of objects.
        List<String> roleIds = roleRefs.stream()
                .map(RoleRef::getId)
                .collect(Collectors.toList());

        List<? extends Role> roles = roleDao.findByIds(roleIds.toArray(new String[roleIds.size()]));

        return (List<Role>) roles;
    }

    public List<RoleRef> addRoleRefsNotInCurrentUserAssignableRoles(List<RoleRef> persistedRoleRefs,
                                                                 List<RoleRef> newRoleRefs,
                                                                 List<RoleRef> currentUserAssignableRoles) {
        if (!persistedRoleRefs.isEmpty()) {
            for (RoleRef roleRef : persistedRoleRefs) {
                if (currentUserAssignableRoles.stream().noneMatch(o -> o.getId().equals(roleRef.getId()))
                        && newRoleRefs.stream().noneMatch(o -> o.getId().equals(roleRef.getId()))) {
                    newRoleRefs.add(roleRef);
                }
            }
        }
        return newRoleRefs;
    }

    public boolean checkIfRoleRefsNotInCurrentUserAssignableRoles(List<RoleRef> persistedRoleRefs,
                                                                    List<RoleRef> currentUserAssignableRoles) {
        boolean hasRoleRefsNotInCurrentUserAssignableRoles = false;
        if (!persistedRoleRefs.isEmpty()) {
            for (RoleRef roleRef : persistedRoleRefs) {
                if (currentUserAssignableRoles.stream().noneMatch(o -> o.getId().equals(roleRef.getId()))) {
                    hasRoleRefsNotInCurrentUserAssignableRoles = true;
                    break;
                }
            }
        }
        return hasRoleRefsNotInCurrentUserAssignableRoles;
    }

    public boolean isRootLevelUserWithAdminManagerRole(List<String> roleIds, List<String> orgTypeIds) {
        List<String> devAndRootTypes = Arrays.asList(OrganizationConstants.DEV_ORG_TYPE_ID, OrganizationConstants.ROOT_ORG_TYPE_ID);

        boolean isAdminManager = roleIds.stream().anyMatch(rId -> rId.equals(USER_ADMIN_MANAGER_ROLE_ID));
        if(!isAdminManager){
            return false;
        }

        return orgTypeIds.stream().anyMatch(o -> (o.equals(devAndRootTypes.get(0))
                || (o.equals(devAndRootTypes.get(1)))));
    }

    public boolean isRootLevelUserWithAdminManagerRole(CurrentUserBtRef currentUserBtRef, OrganizationRef currentUserOrgRef) {
        List<String> rootAndDev = Arrays.asList("LogiCole", "DEV");
        Role role = roleDao.getAdminManagerRole();
        boolean isRootLevelUser = rootAndDev.contains(currentUserOrgRef.name);
        boolean hasAdminRole = currentUserManager.getCurrentUserRoles(currentUserBtRef.id).stream().anyMatch(r -> r.id.equals(role.getId()));

        return isRootLevelUser && hasAdminRole;
    }
}
