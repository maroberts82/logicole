package logicole.gateway.services.user.sync;

import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.user.Permission;
import logicole.common.datamodels.user.StateRef;
import logicole.common.general.exception.ObjectNotFoundException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.user.PermissionService;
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
public class UserStateSyncProcessorTest {

    @Spy
    private JSONUtil jsonUtil;
    @Mock
    private PermissionService permissionService;
    @Mock
    private ILogger logger;
    @Mock
    private SyncUtil syncUtil;

    private List<Permission> permissionList;
    private Permission permission1;

    private StateRef stateRef1;
    private StateRef stateRef2;

    private StateRef stateRefDelete;
    private StateRef stateRefUpdate;

    @Spy
    @InjectMocks
    private UserStateSyncProcessor spy;

    @Before
    public void before() {
        setup();
    }

    private void setup() {
        permission1 = new Permission();
        permission1.setId("5c3653cb93f521351a7770ee");
        permission1.name = "Cook Oatmeal";

        stateRef1 = new StateRef();
        stateRef1.id = "5c3653cb93f521351a7770ef";
        stateRef1.name = "quaker.toasted.oats.state";

        stateRef2 = new StateRef();
        stateRef2.id = "5c3653cc93f521351a7770f6";
        stateRef2.name = "steel.cut.oats.state";

        permission1.stateRefs = new ArrayList<>();
        permission1.stateRefs.add(stateRef1);
        permission1.stateRefs.add(stateRef2);

        permissionList = new ArrayList<>();
        permissionList.add(permission1);

        // Create the StateRefs we will use for testing delete and update
        stateRefDelete = new StateRef();  // Note -- same as stateRef2
        stateRefDelete.id = "5c3653cc93f521351a7770f6";
        stateRefDelete.name = "steel.cut.oats.state";

        stateRefUpdate = new StateRef();  // Note -- same as stateRef2 but updated
        stateRefUpdate.id = "5c3653cc93f521351a7770f6";
        stateRefUpdate.name = "steel.cut.oats.quick.cook.state";

        // Verify Permission and StateRefs are set up correctly, for starters
        assertEquals(permission1.stateRefs.size(), 2);
        assertTrue(permission1.stateRefs.contains(stateRef1));
        assertTrue(permission1.stateRefs.contains(stateRef2));
        assertEquals(permissionList.size(), 1);
    }

    @Test
    public void testDeleteRef() throws ObjectNotFoundException {

        // Setup expected behavior
        when(syncUtil.refObjectsHaveDeletes(any(List.class), any(StateRef.class))).thenCallRealMethod();
        when(syncUtil.refShouldBeUpdated(any(StateRef.class), any(StateRef.class))).thenCallRealMethod();
        when(permissionService.savePermissionStates(any(Permission.class))).thenReturn(permission1);

        // Run the method
        spy.deletePermissionStateRefs(permission1, stateRefDelete);

        // Verify that the StateRef was removed from the Permission
        assertEquals(permission1.stateRefs.size(), 1);
        assertTrue(permission1.stateRefs.contains(stateRef1));
        assertFalse(permission1.stateRefs.contains(stateRef2));
    }

    @Test
    public void testUpdateRef() throws ObjectNotFoundException {

        // Setup expected behavior
        when(syncUtil.refObjectsHaveUpdates(any(List.class), any(StateRef.class))).thenCallRealMethod();
        when(syncUtil.refShouldBeUpdated(any(StateRef.class), any(StateRef.class))).thenCallRealMethod();
        when(permissionService.savePermissionStates(any(Permission.class))).thenReturn(permission1);

        // Run the method
        spy.updatePermissionStateRefs(permission1, stateRefUpdate);

        // Verify that the appropriate StateRef was updated within the Permission
        assertEquals(permission1.stateRefs.size(), 2);
        assertTrue(permission1.stateRefs.contains(stateRef1));
        assertTrue(permission1.stateRefs.contains(stateRefUpdate));
    }

    @Test
    public void testProcessUpdate() throws IOException, ObjectNotFoundException {

        JSONUtil localJsonUtil = new JSONUtil();

        DataReferenceUpdate dataReferenceUpdate = new DataReferenceUpdate(
                EReferences.STATE.name(), localJsonUtil.serialize(stateRefUpdate), false);

        // Setup expected behavior
        when(permissionService.getPermissionsForState(anyString())).thenReturn(permissionList);
        when(syncUtil.refObjectsHaveUpdates(any(List.class), any(StateRef.class))).thenCallRealMethod();
        when(syncUtil.refShouldBeUpdated(any(StateRef.class), any(StateRef.class))).thenCallRealMethod();
        when(permissionService.savePermissionStates(any(Permission.class))).thenReturn(permission1);

        // Run the method
        spy.process(dataReferenceUpdate);

        // Verify that the appropriate StateRef was updated within the Permission
        assertEquals(permission1.stateRefs.size(), 2);
        assertTrue(permission1.stateRefs.contains(stateRef1));

        // Verify 2nd state in ArrayList matches what was passed in (need to do this way to account for deserialization that occurred)
        assertTrue(permission1.stateRefs.get(1).id.equals(stateRefUpdate.id));
        assertTrue(permission1.stateRefs.get(1).name.equals(stateRefUpdate.name));
    }

}
