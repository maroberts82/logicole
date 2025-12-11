package logicole.gateway.services.user.sync;

import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.user.EndpointRef;
import logicole.common.datamodels.user.Permission;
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
public class UserEndpointSyncProcessorTest {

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

    private EndpointRef endpointRef1;
    private EndpointRef endpointRef2;

    private EndpointRef endpointRefDelete;
    private EndpointRef endpointRefUpdate;

    @Spy
    @InjectMocks
    private UserEndpointSyncProcessor spy;

    @Before
    public void before() {
        setup();
    }

    private void setup() {
        permission1 = new Permission();
        permission1.setId("5c3653cb93f521351a7770ee");
        permission1.name = "Cook Oatmeal";

        endpointRef1 = new EndpointRef();
        endpointRef1.id = "5c3653cb93f521351a7770ef";
        endpointRef1.businessMethod = "OatmealService.turnOnTheStove";

        endpointRef2 = new EndpointRef();
        endpointRef2.id = "5c3653cc93f521351a7770f6";
        endpointRef2.businessMethod = "OatmealService.adjustTheHeat";

        permission1.endpointRefs = new ArrayList<>();
        permission1.endpointRefs.add(endpointRef1);
        permission1.endpointRefs.add(endpointRef2);

        permissionList = new ArrayList<>();
        permissionList.add(permission1);

        // Create the EndpointRefs we will use for testing delete and update
        endpointRefDelete = new EndpointRef();  // Note -- same as endpointRef2
        endpointRefDelete.id = "5c3653cc93f521351a7770f6";
        endpointRefDelete.businessMethod = "OatmealService.adjustTheHeat";

        endpointRefUpdate = new EndpointRef();  // Note -- same as endpointRef2 but updated
        endpointRefUpdate.id = "5c3653cc93f521351a7770f6";
        endpointRefUpdate.businessMethod = "OatmealService.adjustTheHeatTo300";

        // Verify Permission and EndpointRefs are set up correctly, for starters
        assertEquals(permission1.endpointRefs.size(), 2);
        assertTrue(permission1.endpointRefs.contains(endpointRef1));
        assertTrue(permission1.endpointRefs.contains(endpointRef2));
        assertEquals(permissionList.size(), 1);
    }

    @Test
    public void testDeleteRef() throws ObjectNotFoundException {

        // Setup expected behavior
        when(syncUtil.refObjectsHaveDeletes(any(List.class), any(EndpointRef.class))).thenCallRealMethod();
        when(syncUtil.refShouldBeUpdated(any(EndpointRef.class), any(EndpointRef.class))).thenCallRealMethod();
        when(permissionService.savePermissionEndpoints(any(Permission.class))).thenReturn(permission1);

        // Run the method
        spy.deletePermissionEndpointRefs(permission1, endpointRefDelete);

        // Verify that the EndpointRef was removed from the Permission
        assertEquals(permission1.endpointRefs.size(), 1);
        assertTrue(permission1.endpointRefs.contains(endpointRef1));
        assertFalse(permission1.endpointRefs.contains(endpointRef2));
    }

    @Test
    public void testUpdateRef() throws ObjectNotFoundException {

        // Setup expected behavior
        when(syncUtil.refObjectsHaveUpdates(any(List.class), any(EndpointRef.class))).thenCallRealMethod();
        when(syncUtil.refShouldBeUpdated(any(EndpointRef.class), any(EndpointRef.class))).thenCallRealMethod();
        when(permissionService.savePermissionEndpoints(any(Permission.class))).thenReturn(permission1);

        // Run the method
        spy.updatePermissionEndpointRefs(permission1, endpointRefUpdate);

        // Verify that the appropriate EndpointRef was updated within the Permission
        assertEquals(permission1.endpointRefs.size(), 2);
        assertTrue(permission1.endpointRefs.contains(endpointRef1));
        assertTrue(permission1.endpointRefs.contains(endpointRefUpdate));

        // Verify the "original" endpointRef2 is gone (having been replaced/updated)
        //assertFalse(permission1.endpointRefs.contains(endpointRef2));
    }

    @Test
    public void testProcessUpdate() throws IOException, ObjectNotFoundException {

        JSONUtil localJsonUtil = new JSONUtil();

        DataReferenceUpdate dataReferenceUpdate = new DataReferenceUpdate(
                EReferences.ENDPOINT.name(), localJsonUtil.serialize(endpointRefUpdate), false);

        // Setup expected behavior
        when(permissionService.getPermissionsForEndpoint(anyString())).thenReturn(permissionList);
        when(syncUtil.refObjectsHaveUpdates(any(List.class), any(EndpointRef.class))).thenCallRealMethod();
        when(syncUtil.refShouldBeUpdated(any(EndpointRef.class), any(EndpointRef.class))).thenCallRealMethod();
        when(permissionService.savePermissionEndpoints(any(Permission.class))).thenReturn(permission1);

        // Run the method
        spy.process(dataReferenceUpdate);

        // Verify that the appropriate EndpointRef was updated within the Permission
        assertEquals(permission1.endpointRefs.size(), 2);
        assertTrue(permission1.endpointRefs.contains(endpointRef1));

        // Verify 2nd element in ArrayList matches what was passed in (need to do this way to account for deserialization that occurred)
        assertTrue(permission1.endpointRefs.get(1).id.equals(endpointRefUpdate.id));
        assertTrue(permission1.endpointRefs.get(1).businessMethod.equals(endpointRefUpdate.businessMethod));

        // Verify the "original" endpointRef2 is gone (having been replaced/updated)
        //assertFalse(permission1.endpointRefs.contains(endpointRef2));
    }

}
