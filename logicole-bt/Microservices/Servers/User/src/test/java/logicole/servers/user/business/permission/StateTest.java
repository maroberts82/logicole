package logicole.servers.user.business.permission;

import static junit.framework.TestCase.assertNotNull;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import logicole.common.datamodels.user.*;
import org.bson.types.ObjectId;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.BDDMockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class StateTest extends BasePermissionTest {

    private static final String STATE_NAME = "stateName";
    private static final String OTHER_NAME = "otherName";
    private static final String STATE_ID = "59a94ac1ef312bf5454f8847";

    @Test
    public void testStates() {
        // test getAllStates()
        List<State> states = new ArrayList<>();
        states.add(new State());


        List<State> returnedStates = permissionManager.getAllStates();
        verify(stateDao, times(1)).findAll();
        assertNotNull(returnedStates);

        // test doesStateExistByName()
        State stateDO = new State();
        stateDO.name = STATE_NAME;
        states.add(stateDO);
        when(stateDao.findByName(STATE_NAME)).thenReturn(states);

        boolean returnedStateFound = permissionManager.doesStateExistByName(STATE_NAME);
        verify(stateDao, times(1)).findByName(STATE_NAME);
        assertEquals(true, returnedStateFound);

        when(stateDao.findByName(OTHER_NAME)).thenReturn(null);

        boolean returnedStateNotFound = permissionManager.doesStateExistByName(OTHER_NAME);
        verify(stateDao, times(1)).findByName(OTHER_NAME);
        assertEquals(false, returnedStateNotFound);
    }

    @Test
    public void crudStateTest() {
        String id = ObjectId.get().toHexString();
        State state = new State();
        state.setId(id);

        StateRef stateRef = new StateRef();
        stateRef.id = id;

        List<StateRef> stateRefs = new ArrayList<>();
        stateRefs.add(stateRef);

        Permission permission = new Permission();
        permission.stateRefs = stateRefs;

        List<Permission> stateIds = new ArrayList<>();
        stateIds.add(permission);
        doNothing().when(stateDao).deleteById(id);

        Boolean isDeleted = permissionManager.deleteState(id);

        verify(stateDao, times(1)).deleteById(id);
        assertTrue(isDeleted);
    }
}
