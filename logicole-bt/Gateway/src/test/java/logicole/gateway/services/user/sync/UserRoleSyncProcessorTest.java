package logicole.gateway.services.user.sync;

import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.user.UserRequestService;
import logicole.gateway.services.user.UserService;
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
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class UserRoleSyncProcessorTest {

    @Spy
    private JSONUtil jsonUtil;
    @Mock
    private UserService userService;
    @Mock
    private UserRequestService userRequestService;
    @Mock
    private ILogger logger;
    @Mock
    private SyncUtil syncUtil;

    private List<UserProfile> userProfileList;
    private UserProfile userProfile1;
    private UserProfile userProfile2;

    private RoleRef roleRef1;
    private RoleRef roleRef2;

    private RoleRef roleRefUpdate;

    @Spy
    @InjectMocks
    private UserRoleSyncProcessor spy;

    @Before
    public void before() {
        setup();
    }

    private void setup() {

        userProfile1 = new UserProfile();
        userProfile1.setId("5c3653cb93f521351a7770ea");
        userProfile1.firstName = "James";
        userProfile1.lastName = "Kirk";

        roleRef1 = new RoleRef();
        roleRef1.id = "57800b36768bbb531eecd244";
        roleRef1.isActive = true;
        roleRef1.name = "Manage Helm";

        roleRef2 = new RoleRef();
        roleRef2.id = "59243e109e5f820f3720db89";
        roleRef2.isActive = true;
        roleRef2.name = "Manage Weapons";

        userProfile1.roleRefs = new ArrayList<>();
        userProfile1.roleRefs.add(roleRef1);
        userProfile1.roleRefs.add(roleRef2);

        userProfileList = new ArrayList<>();
        userProfileList.add(userProfile1);

        // Create the RoleRef we will use for testing update
        roleRefUpdate = new RoleRef(); // Note -- same as roleRef2 but updated
        roleRefUpdate.id = "59243e109e5f820f3720db89";
        roleRefUpdate.isActive = true;
        roleRefUpdate.name = "Manage Phasers";

        // Verify UserProfile and RoleRefs are set up correctly, for starters
        assertEquals(userProfile1.roleRefs.size(), 2);
        assertTrue(userProfile1.roleRefs.contains(roleRef1));
        assertTrue(userProfile1.roleRefs.contains(roleRef2));
        assertEquals(userProfileList.size(), 1);
    }

    @Test
    public void testUpdateRef() {

        // Setup expected behavior
        when(syncUtil.refObjectsHaveUpdates(any(List.class), any(RoleRef.class))).thenCallRealMethod();
        when(syncUtil.refShouldBeUpdated(any(RoleRef.class), any(RoleRef.class))).thenCallRealMethod();
        doNothing().when(userService).updateRoleRefs(any(UserProfile.class)); // Gotta do nothing beacause it returns void

        // Run the method
        spy.updateUserRoleRefs(userProfile1, roleRefUpdate);

        // Verify that the RoleRef was updated in the UserProfile
        assertEquals(userProfile1.roleRefs.size(), 2);
        assertTrue(userProfile1.roleRefs.contains(roleRef1));
        assertTrue(userProfile1.roleRefs.contains(roleRefUpdate));
    }

    @Test
    public void testProcessUpdate() throws IOException {

        JSONUtil localJsonUtil = new JSONUtil();

        DataReferenceUpdate dataReferenceUpdate = new DataReferenceUpdate(
                EReferences.ROLE.name(), localJsonUtil.serialize(roleRefUpdate), false);

        // Setup expected behavior
        when(userService.getUsersForRoleId(anyString())).thenReturn(userProfileList);
        when(syncUtil.refObjectsHaveUpdates(any(List.class), any(RoleRef.class))).thenCallRealMethod();
        when(syncUtil.refShouldBeUpdated(any(RoleRef.class), any(RoleRef.class))).thenCallRealMethod();
        doNothing().when(userService).updateRoleRefs(any(UserProfile.class)); // Gotta do nothing beacause it returns void

        // Run the method
        spy.process(dataReferenceUpdate);

        // Verify that the appropriate RoleRef was updated within the UserProfile
        assertEquals(userProfile1.roleRefs.size(), 2);
        assertTrue(userProfile1.roleRefs.contains(roleRef1));

        // Verify 2nd element in ArrayList matches what was passed in (need to do this way to account for deserialization that occurred)
        assertTrue(userProfile1.roleRefs.get(1).id.equals(roleRefUpdate.id));
        assertTrue(userProfile1.roleRefs.get(1).name.equals(roleRefUpdate.name));
        assertTrue(userProfile1.roleRefs.get(1).isActive.equals(roleRefUpdate.isActive));
    }

}
