package logicole.servers.maintenance.business.validator;

import logicole.common.datamodels.maintenance.activity.MaintenanceActivity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.ValidationException;
import logicole.servers.maintenance.dao.MaintenanceActivityDao;
import org.bson.types.ObjectId;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MaintenanceActivityValidatorTest {

    @Spy
    @InjectMocks
    private MaintenanceActivityValidator maintenanceActivityValidator;

    @Mock
    private MaintenanceActivityDao maintenanceActivityDao;

    private MaintenanceActivity maintenanceActivity;

    @Before
    public void setUp() {
        maintenanceActivity = new MaintenanceActivity();
        maintenanceActivity._id = new ObjectId();
        maintenanceActivity.serviceName = "test";
        maintenanceActivity.managedByNodeRef = new OrganizationRef();
    }

    @Test
    public void shouldThrowExceptionIfActivityNull() {
        assertThrows(ValidationException.class, () -> maintenanceActivityValidator.validate(null));
    }

    @Test
    public void shouldThrowExceptionIfActivityManageByNodeRefNull() {
        maintenanceActivity.managedByNodeRef = null;
        assertThrows(ValidationException.class, () -> maintenanceActivityValidator.validate(maintenanceActivity));
    }

    @Test
    public void shouldThrowExceptionIfAlreadyExistsAndInserting() {
        when(maintenanceActivityDao.isMaintenanceActivityDefined(maintenanceActivity)).thenReturn(true);
        Exception exception = assertThrows(ValidationException.class, () -> maintenanceActivityValidator.validateMaintenanceActivityNotDuplicate(maintenanceActivity));
        assertEquals(MaintenanceActivityValidator.ACTIVITY_ALREADY_EXISTS, exception.getMessage());
    }
}
