package logicole.servers.maintenance.business;

import logicole.common.datamodels.maintenance.team.MaintenanceTeam;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ValidationException;
import logicole.servers.maintenance.business.validator.MaintenanceTeamValidator;
import logicole.servers.maintenance.dao.MaintenanceTeamDao;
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
public class MaintenanceTeamManagerTest {

    @Spy
    @InjectMocks
    private MaintenanceTeamManager maintenanceTeamManager;
    @Mock
    private MaintenanceTeamDao maintenanceTeamDao;
    @Mock
    private MaintenanceTeamValidator maintenanceTeamValidator;
    @Mock
    public CurrentUserBtRef currentUser;

    private MaintenanceTeam maintenanceTeam;

    @Before
    public void setUp() {
        maintenanceTeam = new MaintenanceTeam();
        maintenanceTeam._id = new ObjectId();
        maintenanceTeam.name = "Test";
        maintenanceTeam.managedByNodeRef = new OrganizationRef();

        currentUser.currentOrgId = "currentOrgId";
        currentUser.id = "currentUserId";
        currentUser.fullName = "Full Name";

        doReturn(currentUser).when(maintenanceTeamManager).getCurrentUser();
    }

    @Test
    public void whenFindById_shouldReturnTeam() {
        when(maintenanceTeamDao.findById(maintenanceTeam.getId())).thenReturn(maintenanceTeam);
        MaintenanceTeam actual = maintenanceTeamManager.findById(maintenanceTeam.getId());
        assertSame(maintenanceTeam, actual);
    }

    @Test
    public void whenCreatingTeam_shouldReturnCreatedTeam() {
        whenDaoInsertThenReturnMaintenanceTeam(maintenanceTeam);
        MaintenanceTeam actual = maintenanceTeamManager.createMaintenanceTeam(maintenanceTeam);
        assertEquals(maintenanceTeam, actual);
    }

    private void whenDaoInsertThenReturnMaintenanceTeam(MaintenanceTeam team) {
        when(maintenanceTeamDao.insert(team)).thenReturn(team);
    }

    @Test(expected = ValidationException.class)
    public void whenCreatingTeam_shouldThrowExceptionWhenInvalid() {
        doThrow(new ValidationException("test exception")).when(maintenanceTeamValidator).validateMaintenanceTeamNotDuplicate(any());
        maintenanceTeamManager.createMaintenanceTeam(maintenanceTeam);
    }

    @Test
    public void whenGettingTeams_shouldReturnTeams() {
        List<MaintenanceTeam> expected = new ArrayList<>();
        when(maintenanceTeamDao.getMaintenanceTeams(currentUser.currentOrgId)).thenReturn(expected);
        List<MaintenanceTeam> actual = maintenanceTeamManager.getMaintenanceTeams();
        assertSame(expected, actual);
    }
}