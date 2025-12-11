package logicole.servers.user.business.role;

import logicole.common.datamodels.user.PermissionRef;
import logicole.common.datamodels.user.Role;
import logicole.common.general.exception.ObjectNotFoundException;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class RoleCrudTest extends BaseRoleTest {

    @Test
    public void addRoleTest() throws ObjectNotFoundException {
        String roleId = "roleId";
        String childRoleId = "childRoleId";
        List<Role> parentRoles = new ArrayList();
        Role parent = new Role();
        parent.roles = new ArrayList<>();
        Role child = new Role();

        getCurrentUser();

        when(dao.findById(roleId)).thenReturn(parent);
        when(dao.findById(childRoleId)).thenReturn(child);

        Role updatedRole = manager.addRole(roleId, childRoleId);
        verify(dao, times(1)).findById(roleId);
        verify(dao, times(1)).findById(childRoleId);
        verify(dao).update(any(Role.class));
    }

    @Test
    public void createRoleTest() throws ObjectNotFoundException {
        Role role = new Role();
        role.name = "name";
        role.setId("59723d10c657cd24542a5b5b");
        String foundName = null;
        getCurrentUser();
        when(dao.findRoleNameByName("name")).thenReturn(null);

        Role updatedRole = manager.createRole(role);
        verify(dao, times(1)).findById("59723d10c657cd24542a5b5b");
    }

    @Test(expected = ObjectNotFoundException.class)
    public void createRoleNotFoundTest() throws ObjectNotFoundException {
        Role role = new Role();
        role.name = "name";
        role.setId("59723d10c657cd24542a5b5b");
        String foundName = null;
        getCurrentUser();
        when(dao.findRoleNameByName("name")).thenReturn("name");

        Role updatedRole = manager.createRole(role);
    }

    @Test
    public void saveRolePermssionsTest() throws ObjectNotFoundException {
        Role role = new Role();
        role.setId("59723d10c657cd24542a5b5b");
        role.assignedPermissions = new ArrayList<>();
        role.assignedPermissions.add(new PermissionRef());
        Role persistedRole = new Role();
        when(dao.findById("59723d10c657cd24542a5b5b")).thenReturn(persistedRole);

        getCurrentUser();

        persistedRole = manager.saveRolePermissions(role);
        verify(dao, times(2)).findById("59723d10c657cd24542a5b5b");
        Assert.assertEquals(role.assignedPermissions.size(), persistedRole.assignedPermissions.size());
    }

    @Test
    public void addPermissionToRoleTest() throws ObjectNotFoundException {
        Role role = new Role();
        role.setId("59723d10c657cd24542a5b5b");
        role.assignedPermissions = new ArrayList<>();
        PermissionRef permissionRef = new PermissionRef();
        permissionRef.id = "permissionRefId";
        when(dao.findById("59723d10c657cd24542a5b5b")).thenReturn(role);
        when(permissionDao.getPermissionRef("permissionRefId")).thenReturn(permissionRef);

        getCurrentUser();

        Role returnedRole = manager.addPermission("59723d10c657cd24542a5b5b", "permissionRefId", true);
        returnedRole = manager.addPermission("59723d10c657cd24542a5b5b", "permissionRefId");
        verify(dao, times(2)).update(role);
    }

    @Test
    public void removePermissionFromRoleTest() throws ObjectNotFoundException {
        Role role = new Role();
        role.setId("59723d10c657cd24542a5b5b");
        role.assignedPermissions = new ArrayList<>();
        PermissionRef permissionRef = new PermissionRef();
        permissionRef.id = "permissionRefId";
        role.assignedPermissions.add(permissionRef);
        when(dao.findById("59723d10c657cd24542a5b5b")).thenReturn(role);

        getCurrentUser();

        Role returnedRole = manager.removePermission("59723d10c657cd24542a5b5b", "permissionRefId");
        verify(dao, times(1)).update(role);
        Assert.assertEquals(role.assignedPermissions.size(),0);
    }

    @Test
    public void saveRoleDataTest() throws ObjectNotFoundException {
        Role role = new Role();
        role.setId("59723d10c657cd24542a5b5b");
        role.name = "roleName";
        Role persistedRole = new Role();
        persistedRole.setId("59723d10c657cd24542a5b5b");
        when(dao.findById("59723d10c657cd24542a5b5b")).thenReturn(persistedRole);

        getCurrentUser();
        Role returnedRole = manager.saveRoleData(role);
        verify(dao, times(1)).update(persistedRole);
        Assert.assertEquals(role.name, persistedRole.name);
    }

    @Test
    public void setRolePermissionIsActiveTest() throws ObjectNotFoundException {
        Role role = new Role();
        role.setId("59723d10c657cd24542a5b5b");
        role.assignedPermissions = new ArrayList<>();
        PermissionRef permissionRef = new PermissionRef();
        permissionRef.id = "permissionRefId";
        permissionRef.name = "permissionRefName";
        role.assignedPermissions.add(permissionRef);
        when(dao.findById("59723d10c657cd24542a5b5b")).thenReturn(role);

        getCurrentUser();

        Role returnedRole = manager.setPermissionIsActive("59723d10c657cd24542a5b5b","permissionRefName");
        verify(dao, times(1)).update(role);
    }

    @Test(expected = ObjectNotFoundException.class)
    public void setRolePermissionIsActiveNoPermissionTest() throws ObjectNotFoundException {
        Role role = new Role();
        role.setId("59723d10c657cd24542a5b5b");
        role.assignedPermissions = new ArrayList<>();
        PermissionRef permissionRef = new PermissionRef();
        permissionRef.id = "permissionRefId";
        permissionRef.name = "permissionRefName";
        role.assignedPermissions.add(permissionRef);
        when(dao.findById("59723d10c657cd24542a5b5b")).thenReturn(role);

        getCurrentUser();

        Role returnedRole = manager.setPermissionIsActive("59723d10c657cd24542a5b5b","someOtherPermissionRefName");
    }
}
