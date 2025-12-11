package logicole.servers.user.business.role;

import logicole.common.datamodels.user.Permission;
import logicole.common.datamodels.user.PermissionRef;
import logicole.common.datamodels.user.Role;
import logicole.common.general.exception.ObjectNotFoundException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static junit.framework.TestCase.assertNotNull;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class GetAllRolesTest extends BaseRoleTest {

    @Test
    public void testValid() throws ObjectNotFoundException {
        String[] names = new String[1];
        String id = "id";
        names[0] = id;

        List<Role> roles = mock(List.class);

        when(dao.findByIds(names)).thenReturn(roles);

        manager.getRoles(names);

        verify(dao).findByIds(names);
    }

    @Test
    public void getAllRoles() {

        List<Role> roleDOs = new ArrayList<>();
        Role roleDO = new Role();
        roleDOs.add(roleDO);

        List<Role> roles = new ArrayList<>();
        Role role = new Role();
        PermissionRef assignedPerm = new PermissionRef();
        assignedPerm.id = "permId";
        role.assignedPermissions = new ArrayList<>();
        role.assignedPermissions.add(assignedPerm);

        roles.add(role);

        when(dao.findAllAppRoles()).thenReturn(roleDOs);

        List<Role> returnedRoles = manager.getAllRoles();
        assertNotNull(returnedRoles);
        verify(dao).findAllAppRoles();

        Role role2 = new Role();
        PermissionRef assignedPerm2 = new PermissionRef();
        assignedPerm2.id = "permId";
        role2.assignedPermissions = new ArrayList<>();
        role2.assignedPermissions.add(assignedPerm2);
    }
}
