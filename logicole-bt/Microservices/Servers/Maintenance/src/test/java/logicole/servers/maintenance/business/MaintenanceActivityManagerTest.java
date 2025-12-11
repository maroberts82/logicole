package logicole.servers.maintenance.business;

import logicole.common.datamodels.maintenance.activity.MaintenanceActivity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ValidationException;
import logicole.servers.maintenance.business.validator.MaintenanceActivityValidator;
import logicole.servers.maintenance.dao.MaintenanceActivityDao;
import org.bson.types.ObjectId;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MaintenanceActivityManagerTest {

    @Spy
    @InjectMocks
    private MaintenanceActivityManager maintenanceActivityManager;
    @Mock
    private MaintenanceActivityDao maintenanceActivityDao;
    @Mock
    private MaintenanceActivityValidator maintenanceActivityValidator;
    @Mock
    public CurrentUserBtRef currentUser;

    private MaintenanceActivity maintenanceActivity;

    @Before
    public void setUp() {
        maintenanceActivity = new MaintenanceActivity();
        maintenanceActivity._id = new ObjectId();
        maintenanceActivity.serviceName = "Test";
        maintenanceActivity.serviceId = "Test2";
        maintenanceActivity.managedByNodeRef = new OrganizationRef();

        currentUser.currentOrgId = "currentOrgId";
        currentUser.id = "currentUserId";
        currentUser.fullName = "Full Name";

        doReturn(currentUser).when(maintenanceActivityManager).getCurrentUser();
    }

    @Test
    public void whenFindById_shouldReturnActivity() {
        when(maintenanceActivityDao.findById(maintenanceActivity.getId())).thenReturn(maintenanceActivity);
        MaintenanceActivity actual = maintenanceActivityManager.findById(maintenanceActivity.getId());
        assertSame(maintenanceActivity, actual);
    }

    @Test
    public void whenCreatingActivity_shouldReturnCreatedActivity() {
        whenDaoInsertThenReturnMaintenanceActivity(maintenanceActivity);
        MaintenanceActivity actual = maintenanceActivityManager.createMaintenanceActivity(maintenanceActivity);
        assertEquals(maintenanceActivity, actual);
    }

    private void whenDaoInsertThenReturnMaintenanceActivity(MaintenanceActivity activity) {
        when(maintenanceActivityDao.insert(activity)).thenReturn(activity);
    }

    @Test(expected = ValidationException.class)
    public void whenCreatingActivity_shouldThrowExceptionWhenInvalid() {
        doThrow(new ValidationException("test exception")).when(maintenanceActivityValidator).validateMaintenanceActivityNotDuplicate(any());
        maintenanceActivityManager.createMaintenanceActivity(maintenanceActivity);
    }

    @Test
    public void whenGettingActivities_shouldReturnActivities() {
        List<MaintenanceActivity> expected = new ArrayList<>();
        when(maintenanceActivityDao.getMaintenanceActivities(currentUser.currentOrgId)).thenReturn(expected);
        List<MaintenanceActivity> actual = maintenanceActivityManager.getMaintenanceActivities();
        assertSame(expected, actual);
    }

}