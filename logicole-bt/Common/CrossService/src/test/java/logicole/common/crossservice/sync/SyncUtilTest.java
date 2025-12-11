package logicole.common.crossservice.sync;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.general.logging.ILogger;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class SyncUtilTest {
    @Mock
    private ILogger logger;
    @Spy
    @InjectMocks
    private SyncUtil syncUtil;

    @Test
    public void updateRefObjectTest1() {

        run(false, true, "2");
    }

    @Test
    public void updateRefObjectTest2() {

        run(false, false, "9");
    }

    @Test
    public void deleteRefObjectTest1() {

        run(true, true, "2");
    }

    @Test
    public void deleteRefObjectTest2() {

        run(true, false, "9");
    }

    private void run(boolean isDeleted, boolean expectedResult, String id) {

        RoleRef updatedOrDeletedRef = new RoleRef();
        updatedOrDeletedRef.id = id;

        List<RoleRef> list = new ArrayList<>();
        RoleRef listRef1 = new RoleRef();
        listRef1.id = "1";
        list.add(listRef1);

        RoleRef listRef2 = new RoleRef();
        listRef2.id = "2";
        list.add(listRef2);

        RoleRef listRef3 = new RoleRef();
        listRef3.id = "3";
        list.add(listRef3);

        if (isDeleted) {
            doCallRealMethod().when(syncUtil).refObjectsHaveDeletes(any(List.class), any(RoleRef.class));

            boolean result = syncUtil.refObjectsHaveDeletes(list, updatedOrDeletedRef);
            assertEquals(expectedResult, result);
            verify(syncUtil, times(1)).refObjectsHaveDeletes(any(List.class), any(RoleRef.class));
            verify(syncUtil, times(3)).refShouldBeUpdated(any(ReferenceObject.class), any(ReferenceObject.class));

        } else {
            doCallRealMethod().when(syncUtil).refObjectsHaveUpdates(any(List.class), any(RoleRef.class));

            boolean result = syncUtil.refObjectsHaveUpdates(list, updatedOrDeletedRef);
            assertEquals(expectedResult, result);
            verify(syncUtil, times(1)).refObjectsHaveUpdates(any(List.class), any(RoleRef.class));
            verify(syncUtil, times(3)).refShouldBeUpdated(any(ReferenceObject.class), any(ReferenceObject.class));
        }

    }
}
