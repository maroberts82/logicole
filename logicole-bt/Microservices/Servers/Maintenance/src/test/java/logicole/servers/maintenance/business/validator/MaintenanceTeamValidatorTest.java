package logicole.servers.maintenance.business.validator;

import logicole.common.datamodels.maintenance.team.MaintenanceTeam;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.ValidationException;
import logicole.servers.maintenance.dao.MaintenanceTeamDao;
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
public class MaintenanceTeamValidatorTest {

    @Spy
    @InjectMocks
    private MaintenanceTeamValidator maintenanceTeamValidator;

    @Mock
    private MaintenanceTeamDao maintenanceTeamDao;

    private MaintenanceTeam maintenanceTeam;

    @Before
    public void setUp() {
        maintenanceTeam = new MaintenanceTeam();
        maintenanceTeam._id = new ObjectId();
        maintenanceTeam.name = "test";
        maintenanceTeam.managedByNodeRef = new OrganizationRef();
    }

    @Test
    public void shouldThrowExceptionIfTeamNull() {
        assertThrows(ValidationException.class, () -> maintenanceTeamValidator.validate(null));
    }

    @Test
    public void shouldThrowExceptionIfTeamManageByNodeRefNull() {
        maintenanceTeam.managedByNodeRef = null;
        assertThrows(ValidationException.class, () -> maintenanceTeamValidator.validate(maintenanceTeam));
    }

    @Test
    public void shouldThrowExceptionIfAlreadyExistsAndInserting() {
        when(maintenanceTeamDao.isMaintenanceTeamDefined(maintenanceTeam)).thenReturn(true);
        Exception exception = assertThrows(ValidationException.class, () -> maintenanceTeamValidator.validateMaintenanceTeamNotDuplicate(maintenanceTeam));
        assertEquals(MaintenanceTeamValidator.TEAM_ALREADY_EXISTS, exception.getMessage());
    }
}
