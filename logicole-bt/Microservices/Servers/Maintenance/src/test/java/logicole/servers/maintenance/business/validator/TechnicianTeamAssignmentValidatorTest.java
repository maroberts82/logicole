package logicole.servers.maintenance.business.validator;

import logicole.common.datamodels.maintenance.team.MaintenanceTeamRef;
import logicole.common.datamodels.maintenance.technician.TechnicianRef;
import logicole.common.datamodels.maintenance.technician.TechnicianTeamAssignment;
import logicole.common.general.exception.ValidationException;
import logicole.servers.maintenance.dao.TechnicianTeamAssignmentDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Date;

import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class TechnicianTeamAssignmentValidatorTest {

    @Spy
    @InjectMocks
    private TechnicianTeamAssignmentValidator technicianTeamAssignmentValidator;

    @Mock
    private TechnicianTeamAssignmentDao technicianTeamAssignmentDao;

    private TechnicianTeamAssignment technicianTeamAssignment;

    @Before
    public void setup() {
        technicianTeamAssignment = new TechnicianTeamAssignment();
        technicianTeamAssignment.technicianRef = new TechnicianRef();
        technicianTeamAssignment.technicianRef.id = "techId";
        technicianTeamAssignment.maintenanceTeamRef = new MaintenanceTeamRef();
        technicianTeamAssignment.maintenanceTeamRef.id = "mtId";
        technicianTeamAssignment.dateAssigned = new Date();
        technicianTeamAssignment.isPrimaryAssignment = true;
    }

    @Test
    public void shouldDoNothingWhenValid() {
        technicianTeamAssignmentValidator.validate(technicianTeamAssignment);
        assertTrue(true);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenAssignmentNull() {
        technicianTeamAssignmentValidator.validate(null);
    }

    @Test
    public void shouldThrowExceptionWhenAssignmentTechnicianInvalid() {
        technicianTeamAssignment.technicianRef = null;
        assertThrows(ValidationException.class, () -> technicianTeamAssignmentValidator.validate(technicianTeamAssignment));
        technicianTeamAssignment.technicianRef = new TechnicianRef();
        assertThrows(ValidationException.class, () -> technicianTeamAssignmentValidator.validate(technicianTeamAssignment));
    }

    @Test
    public void shouldThrowExceptionWhenAssignmentTeamInvalid() {
        technicianTeamAssignment.maintenanceTeamRef = null;
        assertThrows(ValidationException.class, () -> technicianTeamAssignmentValidator.validate(technicianTeamAssignment));
        technicianTeamAssignment.maintenanceTeamRef = new MaintenanceTeamRef();
        assertThrows(ValidationException.class, () -> technicianTeamAssignmentValidator.validate(technicianTeamAssignment));
    }

    @Test
    public void shouldThrowExceptionWhenAssignmentDateAssignedInvalid() {
        technicianTeamAssignment.dateAssigned = null;
        assertThrows(ValidationException.class, () -> technicianTeamAssignmentValidator.validate(technicianTeamAssignment));
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenPrimaryAssignmentsExist() {
        when(technicianTeamAssignmentDao.getMaintenanceTeamPrimaryAssignments(anyString())).thenReturn(1L);
        technicianTeamAssignmentValidator.validateNoPrimaryAssignments("mtId");
    }

    @Test
    public void shouldDoNothingWhenNoPrimaryAssignmentsExist() {
        when(technicianTeamAssignmentDao.getMaintenanceTeamPrimaryAssignments(anyString())).thenReturn(0L);
        technicianTeamAssignmentValidator.validateNoPrimaryAssignments("mtId");
        assertTrue(true);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenRemovingPrimaryAssignmentAndOtherAssignmentsExist() {
        when(technicianTeamAssignmentDao.getTechnicianTeamAssignmentCountByTechnicianId(anyString())).thenReturn(2L);
        technicianTeamAssignmentValidator.validateRemove(technicianTeamAssignment);
    }

    @Test
    public void shouldDoNothingWhenRemovingPrimaryAssignmentAndNoOtherAssignmentsExist() {
        when(technicianTeamAssignmentDao.getTechnicianTeamAssignmentCountByTechnicianId(anyString())).thenReturn(1L);
        technicianTeamAssignmentValidator.validateRemove(technicianTeamAssignment);
        assertTrue(true);
    }

}