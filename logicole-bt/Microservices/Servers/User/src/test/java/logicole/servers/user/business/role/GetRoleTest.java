package logicole.servers.user.business.role;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.*;

import logicole.common.datamodels.organization.OrganizationTypeRef;
import logicole.common.datamodels.user.FunctionalArea;
import logicole.common.datamodels.user.Role;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.general.exception.ObjectNotFoundException;
import logicole.servers.user.business.RoleManager;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RunWith(MockitoJUnitRunner.class)
public class GetRoleTest extends BaseRoleTest {

    @Test
    public void testValid() throws ObjectNotFoundException {
        String id = "id";
        List<Role> roles = new ArrayList<>();
        Role role = mock(Role.class);
        roles.add(role);

        when(dao.findByName(id)).thenReturn(roles);

        manager.getRoleByName(id);

        verify(dao).findByName(id);
    }

    @Test
    public void getRoleDOById() throws ObjectNotFoundException {
        RoleManager roleManagerSpy = spy(manager);
        Role role = new Role();
        when(dao.findById("roleId")).thenReturn(role);

        Role returnedRole = roleManagerSpy.getRoleById("roleId");

        verify(roleManagerSpy, times(1)).getPersistedRoleById("roleId");
        verify(dao, times(1)).findById("roleId");
        assertNotNull(returnedRole);
    }

    @Test
    public void getRoleById() throws ObjectNotFoundException {
        RoleManager roleManagerSpy = spy(manager);
        Role roleDo = new Role();
        when(dao.findById("roleId")).thenReturn(roleDo);

        Role role = new Role();

        Role returnedRole = roleManagerSpy.getRoleById("roleId");

        verify(roleManagerSpy, times(1)).getPersistedRoleById("roleId");
        verify(dao, times(1)).findById("roleId");
    }

    @Test(expected = ObjectNotFoundException.class)
    public void getRoleDOByIdException() throws ObjectNotFoundException {
        manager.getRoleById("roleId");
    }

    @Test(expected = ObjectNotFoundException.class)
    public void getRoleByIdException() throws ObjectNotFoundException {
        manager.getRoleById("roleId");
    }

    @Test
    public void getRoleFunctionalAreaConfigs() {
        List<FunctionalArea> configs = new ArrayList<>();
        when(roleFunctionalAreaConfigDao.findAll()).thenReturn(configs);

        List<FunctionalArea> returnedArea = manager.getRoleFunctionalAreaConfigs();
        assertNotNull(returnedArea);
    }

    @Test(expected = ObjectNotFoundException.class)
    public void getRoleByName() throws ObjectNotFoundException {
        when(dao.findByName("roleName")).thenReturn(null);
        Role role = manager.getRoleByName("roleName");
        verify(dao, times(1)).findByName("roleName");
    }

    @Test
    public void doesRoleExistByNameTest() {
        String roleName = "roleName";
        when(dao.findRoleNameByName(roleName)).thenReturn(roleName);

        boolean exists = manager.doesRoleExistByName(roleName);
        verify(dao, times(1)).findRoleNameByName(roleName);
    }

    @Test
    public void getRoleRefs() {
        manager.setBaseDao();
        RoleRef authRoleRef = manager.getAuthRoleRef();
        RoleRef preAccessRoleRef = manager.getPreAccessRoleRef();
        assertNotNull(authRoleRef);
        assertNotNull(preAccessRoleRef);

        List<RoleRef> roleRefs = new ArrayList<>();
        RoleRef roleRef = new RoleRef();
        roleRef.id = "roleRefId";
        roleRefs.add(roleRef);

        boolean found = manager.isRoleRefFound("roleRefId", roleRefs);
        Assert.assertTrue(found);

        // try RoleRef not found in RoleRefs list
        roleRefs = new ArrayList<>();
        RoleRef roleRef2 = new RoleRef();
        roleRef2.id = "roleRefId2";
        roleRefs.add(roleRef2);
        boolean foundFalse = manager.isRoleRefFound("roleRefId", roleRefs);
        Assert.assertFalse(foundFalse);

        getCurrentUser();
        String fullName = manager.getFullName();
    }
    @Test
    public void getRolesFromRoleRefsTest() {
        List<RoleRef> roleRefs = new ArrayList<>();
        RoleRef ref = new RoleRef();
        ref.id = "refId";
        roleRefs.add(ref);
        List<Role> roles = new ArrayList<>();
        List<Role> rolesReturned = manager.getRolesFromRoleRefs(roleRefs);
        verify(roleUtil, times(1)).getRolesByRefs(roleRefs);
    }

    @Test
    public void getRolesByNodeTypeTest() throws ObjectNotFoundException {
        String nodeType = "nodeType";
        List<Role> roles = new ArrayList<>();
        when(dao.findByNodeType(nodeType)).thenReturn(roles);
        List<Role> rolesReturned = manager.getRolesByNodeType(nodeType);
        verify(dao, times(1)).findByNodeType(nodeType);
    }

//    @Test
//    public void getRolesByNodeIdTest() throws ObjectNotFoundException {
//        List<String> roleIds = new ArrayList<>();
//        roleIds.add("roleId1");
//        roleIds.add("roleId2");
//        OrganizationTypeRef orgTypeRef = new OrganizationTypeRef();
//        orgTypeRef.id = "orgTypeRefId";
//
//        manager.getRolesByRoleIdsAndOrgType(roleIds, orgTypeRef);
//    }
//
//    @Test
//    public void getAssignableRolesByRoleIdsAndOrgTypeTest() {
//        List<String> roleIds = new ArrayList<>();
//        roleIds.add("roleId1");
//        roleIds.add("roleId2");
//        OrganizationTypeRef orgTypeRef = new OrganizationTypeRef();
//        orgTypeRef.id = "orgTypeRefId";
//
//        manager.getAssignableRolesByRoleIdsAndOrgType( roleIds, orgTypeRef);
//    }

    @Test
    public void getRolesForPermissionTest() {
        String permissionId = "permissionId";
        List<Role> roles = new ArrayList<>();
        when(dao.getRolesForPermission(permissionId)).thenReturn(roles);

        roles = manager.getRolesForPermission(permissionId);
        assertNotNull(roles);
    }

    @Test
    public void getRolesByFunctionalAreaTest() {
        String functionalArea = "functionalArea";
        List<Role> roles = new ArrayList<>();
        when(dao.findByFunctionalArea(functionalArea)).thenReturn(roles);

        roles = manager.getRolesByFunctionalArea(functionalArea);
        assertNotNull(roles);
    }

    @Test
    public void getSysRolesTest() {
        List<Role> roles = new ArrayList<>();
        Role role = new Role();
        roles.add(role);
        List<String> roleIds = new ArrayList<>();
        roleIds.add("roleId");
        when(dao.findSysRolesById(roleIds)).thenReturn(roles);

        List<RoleRef> roleRefs = manager.getSysRoles(roleIds);
        verify(dao, times(1)).findSysRolesById(roleIds);
        Assert.assertEquals(roles.size(), roleRefs.size());
    }

    @Test
    public void testIsActive() throws ObjectNotFoundException {
        Role role = new Role();
        when(dao.findById("roleId")).thenReturn(role);
        doReturn("John Doe").when(manager).getFullName();

        Role returnedRole = manager.setIsActive("roleId", null);
        Role returnedToggleRole = manager.toggleIsActive("roleId");
        verify(dao, times(2)).update(role);
    }

    @Test
    public void assignedRolesIncludeManagerRoles() {
        RoleRef roleRef1 = new RoleRef();
        roleRef1.name = "JMLFDC Support - User Admin Manager";
        roleRef1.isActive = true;
        RoleRef roleRef2 = new RoleRef();
        roleRef2.name = "Manage Users";
        roleRef2.isActive = true;
        RoleRef roleRef3 = new RoleRef();
        roleRef3.name = "Some other Role";
        roleRef3.isActive = true;
        final List<RoleRef> MANAGER_ROLES1 = Stream.of(roleRef1, roleRef3)
                .collect(Collectors.toList());
        final List<RoleRef> MANAGER_ROLES2 = Stream.of(roleRef3)
                .collect(Collectors.toList());

        when(manager.assignedRolesIncludeManagerRoles(MANAGER_ROLES1)).thenReturn(true);

        when(manager.assignedRolesIncludeManagerRoles(MANAGER_ROLES2)).thenReturn(false);


    }
}
