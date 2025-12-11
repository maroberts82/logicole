package logicole.servers.maintenance.business.validator;

import logicole.common.datamodels.maintenance.technician.EEmployeeType;
import logicole.common.datamodels.maintenance.technician.JobClassRef;
import logicole.common.datamodels.maintenance.technician.Technician;
import logicole.common.datamodels.maintenance.technician.TechnicianNode;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.maintenance.dao.TechnicianDao;
import org.bson.types.ObjectId;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class TechnicianValidatorTest {

    @Spy
    @InjectMocks
    private TechnicianValidator technicianValidator;

    @Mock
    private TechnicianDao technicianDao;

    private Technician technician;

    @Before
    public void setUp() {
        technician = new Technician();
        technician._id = new ObjectId();
        technician.pkiDn =  "CN=PETTIGREW.PETER.A.9999999999,OU=CONTRACTOR,OU=PKI,OU=DoD,O=U.S. Government,C=US";
        technician.fullName = StringUtil.parseNameFromPkiDn(technician.pkiDn);
        technician.email = "peter.pettigrew@oatmeal.mil";
        technician.title = "Quaker Oats Man";
        technician.rankGrade = "Fiber 99";
    }

    private void populateGoodTechnician() {
        technician.jobClassRef = new JobClassRef();
        technician.jobClassRef.id = new ObjectId().toHexString();
        technician.employeeType = EEmployeeType.CONTRACTOR;

        UserProfileRef userProfileRef = new UserProfileRef();
        userProfileRef.id = new ObjectId().toString();
        technician.userProfileRefs = List.of(userProfileRef);

        TechnicianNode technicianNode = new TechnicianNode();
        technicianNode.nodeRef = new OrganizationRef();
        technicianNode.nodeRef.id = new ObjectId().toString();
        technicianNode.arrivalDate = new Date(new Date().getTime() - 10000L); // 10 seconds ago
        technicianNode.isPrimary = true;
        technicianNode.isActive = true;
        technician.technicianNodes = List.of(technicianNode);
    }

    @Test
    public void shouldThrowExceptionIfNull() {
        assertThrows(ValidationException.class, () -> technicianValidator.validateTechnicianCreate(null));
        assertThrows(ValidationException.class, () -> technicianValidator.validateTechnicianUpdate(null));
    }

    @Test
    public void shouldThrowExceptionIfPkiDnNull() {
        technician.pkiDn = null;
        assertThrows(ValidationException.class, () -> technicianValidator.validateTechnicianCreate(null));
        assertThrows(ValidationException.class, () -> technicianValidator.validateTechnicianUpdate(null));
    }

    @Test
    public void showThrowExceptionIfEmailNull() {
        technician.email = null;
        assertThrows(ValidationException.class, () -> technicianValidator.validateTechnicianCreate(null));
        assertThrows(ValidationException.class, () -> technicianValidator.validateTechnicianUpdate(null));
    }

    @Test
    public void shouldThrowExceptionIfAlreadyExistsAndInserting() {
        populateGoodTechnician();
        when(technicianDao.isExistingTechnicianFound(technician.pkiDn)).thenReturn(true);
        Exception exception = assertThrows(ValidationException.class, () -> technicianValidator.validateTechnicianCreate(technician));
        assertEquals(TechnicianValidator.TECHNICIAN_ALREADY_EXISTS, exception.getMessage());
    }

    @Test
    public void shouldNotThrowExceptionIfAlreadyExistsAndUpdating() {
        populateGoodTechnician();
        technicianValidator.validateTechnicianCreate(technician);
        assertTrue(true);
    }

    @Test
    public void shouldThrowExceptionIfJobClassNull() {
        String exceptionMsg = "zzz";
        when(technicianDao.isExistingTechnicianFound(technician.pkiDn)).thenReturn(false);

        try {
            technicianValidator.validateTechnicianCreate(technician);
        } catch (ValidationException e) {
            exceptionMsg = e.getMessage();
        }
        assertEquals(TechnicianValidator.JOB_CLASS_REQUIRED, exceptionMsg);

        try {
            technicianValidator.validateTechnicianUpdate(technician);
        } catch (ValidationException e) {
            exceptionMsg = e.getMessage();
        }
        assertEquals(TechnicianValidator.JOB_CLASS_REQUIRED, exceptionMsg);
    }

    @Test
    public void shouldThrowExceptionIfJobClassBad() {
        String exceptionMsg = "zzz";
        technician.jobClassRef = new JobClassRef();
        when(technicianDao.isExistingTechnicianFound(technician.pkiDn)).thenReturn(false);

        try {
            technicianValidator.validateTechnicianCreate(technician);
        } catch (ValidationException e) {
            exceptionMsg = e.getMessage();
        }
        assertEquals(TechnicianValidator.JOB_CLASS_REQUIRED, exceptionMsg);

        try {
            technicianValidator.validateTechnicianUpdate(technician);
        } catch (ValidationException e) {
            exceptionMsg = e.getMessage();
        }
        assertEquals(TechnicianValidator.JOB_CLASS_REQUIRED, exceptionMsg);
    }

    @Test
    public void shouldThrowExceptionIfEmployeeTypeNull() {
        String exceptionMsg = "zzz";
        technician.jobClassRef = new JobClassRef();
        technician.jobClassRef.id = new ObjectId().toString();
        technician.employeeType = null;
        when(technicianDao.isExistingTechnicianFound(technician.pkiDn)).thenReturn(false);

        try {
            technicianValidator.validateTechnicianCreate(technician);
        } catch (ValidationException e) {
            exceptionMsg = e.getMessage();
        }
        assertEquals(TechnicianValidator.EMPLOYEE_TYPE_REQUIRED, exceptionMsg);

        try {
            technicianValidator.validateTechnicianUpdate(technician);
        } catch (ValidationException e) {
            exceptionMsg = e.getMessage();
        }
        assertEquals(TechnicianValidator.EMPLOYEE_TYPE_REQUIRED, exceptionMsg);
    }

    @Test(expected = ValidationException.class)
    public void showThrowExceptionIfTechnicianProfilesNull() {
        technician.userProfileRefs = null;
        technicianValidator.validateTechnicianCreate(technician);
    }

    @Test(expected = ValidationException.class)
    public void showThrowExceptionIfTechnicianProfilesEmpty() {
        technician.userProfileRefs = new ArrayList<>();
        technicianValidator.validateTechnicianCreate(technician);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionIfTechnicianNodesNull() {
        technician.technicianNodes = null;
        technicianValidator.validateTechnicianCreate(technician);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionIfTechnicianNodesEmpty() {
        technician.technicianNodes = new ArrayList<>();
        technicianValidator.validateTechnicianCreate(technician);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionIfTechnicianNodesHasInvalidOrg() {
        TechnicianNode technicianNode = new TechnicianNode();
        technicianNode.nodeRef = new OrganizationRef();
        technicianNode.nodeRef.id = null;
        technicianNode.arrivalDate = new Date(new Date().getTime() - 1000);
        technician.technicianNodes = new ArrayList<>();
        technician.technicianNodes.add(technicianNode);
        technicianValidator.validateTechnicianCreate(technician);
    }

    @Test
    public void shouldThrowExceptionIfTechnicianNodesNoPrimaries() {
        populateGoodTechnician();

        TechnicianNode technicianNode = new TechnicianNode();
        technicianNode.nodeRef = new OrganizationRef();
        technicianNode.nodeRef.id = new ObjectId().toString();
        technicianNode.arrivalDate = new Date(new Date().getTime() - 1000);
        technician.technicianNodes = List.of(technicianNode);

        String exceptionMsg = "zzz";
        try {
            technicianValidator.validateTechnicianCreate(technician);
        } catch (Exception e) {
            exceptionMsg = e.getMessage();
        }
        assertEquals(TechnicianValidator.MUST_HAVE_ONE_PRIMARY_TECH_NODE, exceptionMsg);
    }

    @Test
    public void shouldThrowExceptionIfTechnicianNodesTwoPrimaries() {
        populateGoodTechnician();

        TechnicianNode technicianNode1 = new TechnicianNode();
        technicianNode1.nodeRef = new OrganizationRef();
        technicianNode1.nodeRef.id = new ObjectId().toString();
        technicianNode1.arrivalDate = new Date(new Date().getTime() - 2000);
        technicianNode1.isPrimary = true;

        TechnicianNode technicianNode2 = new TechnicianNode();
        technicianNode2.nodeRef = new OrganizationRef();
        technicianNode2.nodeRef.id = new ObjectId().toString();
        technicianNode2.arrivalDate = new Date(new Date().getTime() - 1000);
        technicianNode2.isPrimary = true;

        technician.technicianNodes = Arrays.asList(technicianNode1, technicianNode2);

        String exceptionMsg = "zzz";
        try {
            technicianValidator.validateTechnicianCreate(technician);
        } catch (Exception e) {
            exceptionMsg = e.getMessage();
        }
        assertEquals(TechnicianValidator.MUST_HAVE_ONE_PRIMARY_TECH_NODE, exceptionMsg);
    }

    @Test
    public void shouldThrowExceptionIfInactivatingWithNullDepartureDate() {
        populateGoodTechnician();

        TechnicianNode primaryNode = technician.technicianNodes.get(0);
        primaryNode.isActive = false;
        primaryNode.departureDate = null;

        String exceptionMsg = "zzz";
        try {
            technicianValidator.validateTechnicianUpdate(technician);
        } catch (Exception e) {
            exceptionMsg = e.getMessage();
        }
        assertEquals(TechnicianValidator.DEPARTURE_DATE_IS_REQUIRED_WHEN_INACTIVATING, exceptionMsg);
    }

    @Test
    public void shouldThrowExceptionIfArrivalDateIsNull() {
        populateGoodTechnician();
        TechnicianNode primaryNode = technician.technicianNodes.get(0);
        primaryNode.arrivalDate = null;

        String exceptionMsg = "zzz";
        try {
            technicianValidator.validateTechnicianUpdate(technician);
        } catch (Exception e) {
            exceptionMsg = e.getMessage();
        }
        assertEquals(TechnicianValidator.TECH_NODE_MUST_HAVE_NON_FUTURE_ARRIVAL_DATE, exceptionMsg);
    }

    @Test
    public void shouldThrowExceptionIfArrivalDateIsInTheFuture() {
        populateGoodTechnician();
        TechnicianNode primaryNode = technician.technicianNodes.get(0);
        primaryNode.arrivalDate = new Date(new Date().getTime() + 10000L);

        String exceptionMsg = "zzz";
        try {
            technicianValidator.validateTechnicianUpdate(technician);
        } catch (Exception e) {
            exceptionMsg = e.getMessage();
        }
        assertEquals(TechnicianValidator.TECH_NODE_MUST_HAVE_NON_FUTURE_ARRIVAL_DATE, exceptionMsg);
    }

    @Test
    public void shouldThrowExceptionIfDepartureDateIsInTheFuture() {
        Date today = new Date();
        populateGoodTechnician();
        TechnicianNode primaryNode = technician.technicianNodes.get(0);
        primaryNode.arrivalDate = new Date(today.getTime() - 10000);
        primaryNode.departureDate = new Date(today.getTime() + 10000);

        String exceptionMsg = "zzz";
        try {
            technicianValidator.validateTechnicianUpdate(technician);
        } catch (Exception e) {
            exceptionMsg = e.getMessage();
        }
        assertEquals(TechnicianValidator.TECH_NODE_DATES_CANT_BE_OUT_OF_ORDER, exceptionMsg);
    }

    @Test
    public void shouldThrowExceptionIfDatesAreOutOfOrder_pt1() {
        populateGoodTechnician();

        TechnicianNode primaryNode = technician.technicianNodes.get(0);
        primaryNode.arrivalDate = new Date(new Date().getTime() - 100000L);
        primaryNode.departureDate = new Date(new Date().getTime() - 200000L);

        String exceptionMsg = "zzz";
        try {
            technicianValidator.validateTechnicianUpdate(technician);
        } catch (Exception e) {
            exceptionMsg = e.getMessage();
        }
        assertEquals(TechnicianValidator.TECH_NODE_DATES_CANT_BE_OUT_OF_ORDER, exceptionMsg);
    }

    @Test
    public void shouldThrowExceptionIfDatesAreOutOfOrder_pt2() {
        // With this one, we are inactivating the technician also
        populateGoodTechnician();

        TechnicianNode primaryNode = technician.technicianNodes.get(0);
        primaryNode.isActive = false;
        primaryNode.arrivalDate = new Date(new Date().getTime() - 100000L);
        primaryNode.departureDate = new Date(new Date().getTime() - 200000L);

        String exceptionMsg = "zzz";
        try {
            technicianValidator.validateTechnicianUpdate(technician);
        } catch (Exception e) {
            exceptionMsg = e.getMessage();
        }
        assertEquals(TechnicianValidator.TECH_NODE_DATES_CANT_BE_OUT_OF_ORDER, exceptionMsg);
    }

    @Test
    public void shouldThrowExceptionIfUpdaterIsOutOfScope() {
        TechnicianNode technicianNode = new TechnicianNode();
        technicianNode.nodeRef = new OrganizationRef();
        technicianNode.nodeRef.id = new ObjectId().toString();
        technicianNode.arrivalDate = new Date();
        technicianNode.isPrimary = true;
        technician.technicianNodes = new ArrayList<>();
        technician.technicianNodes.add(technicianNode);

        String currentUserNodeId = new ObjectId().toString();

        String exceptionMsg = "zzz";
        try {
            technicianValidator.validateScopeForUpdateOrDelete(technician, currentUserNodeId);
        } catch (Exception e) {
            exceptionMsg = e.getMessage();
        }
        assertEquals(TechnicianValidator.UPDATER_MUST_BE_PRIMARY_NODE, exceptionMsg);
    }

    @Test
    public void shouldFollowHappyPathIfUpdaterIsInScope() {
        TechnicianNode technicianNode = new TechnicianNode();
        technicianNode.nodeRef = new OrganizationRef();
        technicianNode.nodeRef.id = new ObjectId().toString();
        technicianNode.arrivalDate = new Date();
        technicianNode.isPrimary = true;
        technician.technicianNodes = new ArrayList<>();
        technician.technicianNodes.add(technicianNode);

        String currentUserNodeId = technicianNode.nodeRef.getId();

        boolean exceptionThrown = false;
        try {
            technicianValidator.validateScopeForUpdateOrDelete(technician, currentUserNodeId);
        } catch (Exception e) {
            exceptionThrown = true;
        }
        assertFalse(exceptionThrown);
    }

    @Test
    public void shouldFollowHappyPathForCreate() {
        populateGoodTechnician();

        when(technicianDao.isExistingTechnicianFound(technician.pkiDn)).thenReturn(false);

        boolean exceptionThrown = false;
        try {
            technicianValidator.validateTechnicianCreate(technician);
        } catch (ValidationException e) {
            exceptionThrown = true;
        }
        assertFalse(exceptionThrown);
    }

    @Test
    public void shouldFollowHappyPathForUpdate() {
        populateGoodTechnician();

        boolean exceptionThrown = false;
        try {
            technicianValidator.validateTechnicianUpdate(technician);
        } catch (ValidationException e) {
            exceptionThrown = true;
        }
        assertFalse(exceptionThrown);
    }

    @Test
    public void shouldFollowHappyPathForDeactivation() {
        populateGoodTechnician();
        TechnicianNode primaryNode = technician.technicianNodes.get(0);
        primaryNode.departureDate = new Date(new Date().getTime() - 1L);
        primaryNode.isActive = false;

        boolean exceptionThrown = false;
        try {
            technicianValidator.validateTechnicianUpdate(technician);
        } catch (ValidationException e) {
            exceptionThrown = true;
        }
        assertFalse(exceptionThrown);
    }

}
