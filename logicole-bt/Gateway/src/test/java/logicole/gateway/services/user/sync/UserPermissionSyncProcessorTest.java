package logicole.gateway.services.user.sync;

import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.user.PermissionRef;
import logicole.common.datamodels.user.Role;
import logicole.common.general.exception.ObjectNotFoundException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.user.RoleService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class UserPermissionSyncProcessorTest {

    @Spy
    private JSONUtil jsonUtil;
    @Mock
    private RoleService roleService;
    @Mock
    private ILogger logger;
    @Mock
    private SyncUtil syncUtil;

    private List<Role> roleList;
    private Role role1;

    private PermissionRef permissionRef1;
    private PermissionRef permissionRef2;

    private PermissionRef permissionRefDelete;
    private PermissionRef permissionRefUpdate;

    @Spy
    @InjectMocks
    private UserPermissionSyncProcessor spy;

    @Before
    public void before() {
        setup();
    }

    private void setup() {
        role1 = new Role();
        role1.setId("5c3653cc93f521351a77711a");
        role1.name = "Oatmeal Role";

        permissionRef1 = new PermissionRef();
        permissionRef1.id = "5c3653cb93f521351a7770ef";
        permissionRef1.name = "Cook Oatmeal";

        permissionRef2 = new PermissionRef();
        permissionRef2.id = "5c3653cc93f521351a77711b";
        permissionRef2.name = "Cook Cream of Wheat";

        role1.assignedPermissions = new ArrayList<>();
        role1.assignedPermissions.add(permissionRef1);
        role1.assignedPermissions.add(permissionRef2);

        roleList = new ArrayList<>();
        roleList.add(role1);

        // Create the PermissionRefs we will use for testing delete and update
        permissionRefDelete = new PermissionRef();  // Note -- same as permissionRef2
        permissionRefDelete.id = "5c3653cc93f521351a77711b";
        permissionRefDelete.name = "Cook Cream of Wheat";

        permissionRefUpdate = new PermissionRef();  // Note -- same as permissionRef2 but updated
        permissionRefUpdate.id = "5c3653cc93f521351a77711b";
        permissionRefUpdate.name = "Cook Cream of Wheat Mixed with oatmeal";

        // Verify Role and PermissionRefs are set up correctly, for starters
        assertEquals(role1.assignedPermissions.size(), 2);
        assertTrue(role1.assignedPermissions.contains(permissionRef1));
        assertTrue(role1.assignedPermissions.contains(permissionRef2));
        assertEquals(roleList.size(), 1);
    }

    @Test
    public void testDeleteRef() throws ObjectNotFoundException {

        // Setup expected behavior
        when(syncUtil.refObjectsHaveDeletes(any(List.class), any(PermissionRef.class))).thenCallRealMethod();
        when(syncUtil.refShouldBeUpdated(any(PermissionRef.class), any(PermissionRef.class))).thenCallRealMethod();
        when(roleService.saveRolePermissions(any(Role.class))).thenReturn(role1);

        // Run the method
        spy.deleteRolePermissionRefs(role1, permissionRefDelete);

        // Verify that the PermissionRef was removed from the Role
        assertEquals(role1.assignedPermissions.size(), 1);
        assertTrue(role1.assignedPermissions.contains(permissionRef1));
        assertFalse(role1.assignedPermissions.contains(permissionRef2));
    }

    @Test
    public void testUpdateRef() throws ObjectNotFoundException {

        // Setup expected behavior
        when(syncUtil.refObjectsHaveUpdates(any(List.class), any(PermissionRef.class))).thenCallRealMethod();
        when(syncUtil.refShouldBeUpdated(any(PermissionRef.class), any(PermissionRef.class))).thenCallRealMethod();
        when(roleService.saveRolePermissions(any(Role.class))).thenReturn(role1);

        // Run the method
        spy.updateRolePermissionRefs(role1, permissionRefUpdate);

        // Verify that the appropriate PermissionRef was updated within the Role
        assertEquals(role1.assignedPermissions.size(), 2);
        assertTrue(role1.assignedPermissions.contains(permissionRef1));
        assertTrue(role1.assignedPermissions.contains(permissionRefUpdate));
    }

    @Test
    public void testProcessUpdate() throws IOException, ObjectNotFoundException {

        JSONUtil localJsonUtil = new JSONUtil();

        DataReferenceUpdate dataReferenceUpdate = new DataReferenceUpdate(
                EReferences.PERMISSION.name(), localJsonUtil.serialize(permissionRefUpdate), false);

        // Setup expected behavior
        when(roleService.getRolesForPermission(anyString())).thenReturn(roleList);
        when(syncUtil.refObjectsHaveUpdates(any(List.class), any(PermissionRef.class))).thenCallRealMethod();
        when(syncUtil.refShouldBeUpdated(any(PermissionRef.class), any(PermissionRef.class))).thenCallRealMethod();
        when(roleService.saveRolePermissions(any(Role.class))).thenReturn(role1);

        // Run the method
        spy.process(dataReferenceUpdate);

        // Verify that the appropriate PermissionRef was updated within the Role
        assertEquals(role1.assignedPermissions.size(), 2);
        assertTrue(role1.assignedPermissions.contains(permissionRef1));

        // Verify 2nd element in ArrayList matches what was passed in (need to do this way to account for deserialization that occurred)
        assertTrue(role1.assignedPermissions.get(1).id.equals(permissionRefUpdate.id));
        assertTrue(role1.assignedPermissions.get(1).name.equals(permissionRefUpdate.name));
    }
}
