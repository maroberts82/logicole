package logicole.gateway.services.user.sync;

import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.user.ElementRef;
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
public class UserElementSyncProcessorTest {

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

    private ElementRef elementRef1;
    private ElementRef elementRef2;

    private ElementRef elementRefDelete;
    private ElementRef elementRefUpdate;

    @Spy
    @InjectMocks
    private UserElementSyncProcessor spy;

    @Before
    public void before() {
        setup();
    }

    private void setup() {
        permission1 = new Permission();
        permission1.setId("5c3653cb93f521351a7770ee");
        permission1.name = "Cook Oatmeal";

        elementRef1 = new ElementRef();
        elementRef1.id = "5c3653cb93f521351a7770ef";
        elementRef1.name = "quaker-toasted-oats-view";

        elementRef2 = new ElementRef();
        elementRef2.id = "5c3653cc93f521351a7770f6";
        elementRef2.name = "steel-cut-oats-view";

        permission1.elementRefs = new ArrayList<>();
        permission1.elementRefs.add(elementRef1);
        permission1.elementRefs.add(elementRef2);

        permissionList = new ArrayList<>();
        permissionList.add(permission1);

        // Create the ElementRefs we will use for testing delete and update
        elementRefDelete = new ElementRef();  // Note -- same as elementRef2
        elementRefDelete.id = "5c3653cc93f521351a7770f6";
        elementRefDelete.name = "steel-cut-oats-view";

        elementRefUpdate = new ElementRef();  // Note -- same as elementRef2 but updated
        elementRefUpdate.id = "5c3653cc93f521351a7770f6";
        elementRefUpdate.name = "steel-cut-oats-quick-cook-view";

        // Verify Permission and ElementRefs are set up correctly, for starters
        assertEquals(permission1.elementRefs.size(), 2);
        assertTrue(permission1.elementRefs.contains(elementRef1));
        assertTrue(permission1.elementRefs.contains(elementRef2));
        assertEquals(permissionList.size(), 1);
    }

    @Test
    public void testDeleteRef() throws ObjectNotFoundException {

        // Setup expected behavior
        when(syncUtil.refObjectsHaveDeletes(any(List.class), any(ElementRef.class))).thenCallRealMethod();
        when(syncUtil.refShouldBeUpdated(any(ElementRef.class), any(ElementRef.class))).thenCallRealMethod();
        when(permissionService.savePermissionElements(any(Permission.class))).thenReturn(permission1);

        // Run the method
        spy.deletePermissionElementRefs(permission1, elementRefDelete);

        // Verify that the ElementRef was removed from the Permission
        assertEquals(permission1.elementRefs.size(), 1);
        assertTrue(permission1.elementRefs.contains(elementRef1));
        assertFalse(permission1.elementRefs.contains(elementRef2));
    }

    @Test
    public void testUpdateRef() throws ObjectNotFoundException {

        // Setup expected behavior
        when(syncUtil.refObjectsHaveUpdates(any(List.class), any(ElementRef.class))).thenCallRealMethod();
        when(syncUtil.refShouldBeUpdated(any(ElementRef.class), any(ElementRef.class))).thenCallRealMethod();
        when(permissionService.savePermissionElements(any(Permission.class))).thenReturn(permission1);

        // Run the method
        spy.updatePermissionElementRefs(permission1, elementRefUpdate);

        // Verify that the appropriate ElementRef was updated within the Permission
        assertEquals(permission1.elementRefs.size(), 2);
        assertTrue(permission1.elementRefs.contains(elementRef1));
        assertTrue(permission1.elementRefs.contains(elementRefUpdate));
    }

    @Test
    public void testProcessUpdate() throws IOException, ObjectNotFoundException {

        JSONUtil localJsonUtil = new JSONUtil();

        DataReferenceUpdate dataReferenceUpdate = new DataReferenceUpdate(
                EReferences.ELEMENT.name(), localJsonUtil.serialize(elementRefUpdate), false);

        // Setup expected behavior
        when(permissionService.getPermissionsForElement(anyString())).thenReturn(permissionList);
        when(syncUtil.refObjectsHaveUpdates(any(List.class), any(ElementRef.class))).thenCallRealMethod();
        when(syncUtil.refShouldBeUpdated(any(ElementRef.class), any(ElementRef.class))).thenCallRealMethod();
        when(permissionService.savePermissionElements(any(Permission.class))).thenReturn(permission1);

        // Run the method
        spy.process(dataReferenceUpdate);

        // Verify that the appropriate ElementRef was updated within the Permission
        assertEquals(permission1.elementRefs.size(), 2);
        assertTrue(permission1.elementRefs.contains(elementRef1));

        // Verify 2nd element in ArrayList matches what was passed in (need to do this way to account for deserialization that occurred)
        assertTrue(permission1.elementRefs.get(1).id.equals(elementRefUpdate.id));
        assertTrue(permission1.elementRefs.get(1).name.equals(elementRefUpdate.name));
    }
}
