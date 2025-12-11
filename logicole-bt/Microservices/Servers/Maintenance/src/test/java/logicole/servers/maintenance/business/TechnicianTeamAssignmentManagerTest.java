package logicole.servers.maintenance.business;

import logicole.common.datamodels.maintenance.team.MaintenanceTeam;
import logicole.common.datamodels.maintenance.technician.Technician;
import logicole.common.datamodels.maintenance.technician.TechnicianTeamAssignment;
import logicole.servers.maintenance.business.validator.TechnicianTeamAssignmentValidator;
import logicole.servers.maintenance.dao.TechnicianTeamAssignmentDao;
import org.bson.types.ObjectId;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class TechnicianTeamAssignmentManagerTest {

    @Spy
    @InjectMocks
    private TechnicianTeamAssignmentManager technicianTeamAssignmentManager;
    @Mock
    private TechnicianTeamAssignmentDao technicianTeamAssignmentDao;
    @Mock
    private TechnicianTeamAssignmentValidator technicianTeamAssignmentValidator;

    private MaintenanceTeam maintenanceTeam1;
    private MaintenanceTeam maintenanceTeam2;
    private Technician technician1;
    private List<TechnicianTeamAssignment> assignments;

    @Before
    public void setup() {
        maintenanceTeam1 = new MaintenanceTeam();
        maintenanceTeam1._id = new ObjectId();
        maintenanceTeam1.name = "Team 1";
        maintenanceTeam2 = new MaintenanceTeam();
        maintenanceTeam2._id = new ObjectId();
        maintenanceTeam2.name = "Team 2";
        technician1 = new Technician();
        technician1._id = new ObjectId();
        assignments = new ArrayList<>();
        TechnicianTeamAssignment assignment1 = new TechnicianTeamAssignment();
        assignment1.maintenanceTeamRef = maintenanceTeam1.getRef();
        assignment1.technicianRef = technician1.getRef();
        assignment1.isPrimaryAssignment = true;
        assignment1.dateAssigned = new Date();
        assignments.add(assignment1);
        TechnicianTeamAssignment assignment2 = new TechnicianTeamAssignment();
        assignment2.maintenanceTeamRef = maintenanceTeam2.getRef();
        assignment2.technicianRef = technician1.getRef();
        assignment2.isPrimaryAssignment = false;
        assignment2.dateAssigned = new Date();
        assignments.add(assignment2);
    }

    private void whenGetAssignmentsForTeam1() {
        List<TechnicianTeamAssignment> team1Assignments = assignments.stream().filter(assignment -> assignment.maintenanceTeamRef.getId().equals(maintenanceTeam1.getId())).collect(Collectors.toUnmodifiableList());
        when(technicianTeamAssignmentDao.getTechnicianTeamAssignmentsByTeamId(maintenanceTeam1.getId())).thenReturn(team1Assignments);
    }

    private void whenGetAssignmentsForTechnician1() {
        List<TechnicianTeamAssignment> tech1Assignments = assignments.stream().filter(assignment -> assignment.technicianRef.getId().equals(technician1.getId())).collect(Collectors.toUnmodifiableList());
        when(technicianTeamAssignmentDao.getTechnicianTeamAssignmentsByTechnicianId(technician1.getId())).thenReturn(tech1Assignments);
    }

    @Test
    public void shouldReturnAssignmentsWhenLookingByMaintenanceTeamId() {
        whenGetAssignmentsForTeam1();
        List<TechnicianTeamAssignment> actual = technicianTeamAssignmentManager.getTechnicianTeamAssignmentsByTeamId(maintenanceTeam1.getId());
        assertEquals(1L, actual.size());
    }

    @Test
    public void shouldReturnAssignmentsWhenLookingByTechnicianId() {
        whenGetAssignmentsForTechnician1();
        List<TechnicianTeamAssignment> actual = technicianTeamAssignmentManager.getTechnicianTeamAssignmentsByTechnicianId(technician1.getId());
        assertEquals(2L, actual.size());
    }

}