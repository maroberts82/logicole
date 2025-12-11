package logicole.servers.maintenance.business.validator;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.filemanager.FileRef;
import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.maintenance.plan.EMaintenanceIntervalType;
import logicole.common.datamodels.maintenance.plan.MaintenancePlanRef;
import logicole.common.datamodels.maintenance.procedure.CalibrationTask;
import logicole.common.datamodels.maintenance.procedure.CatalogedPart;
import logicole.common.datamodels.maintenance.procedure.GenericPartRef;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedure;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureCatalogedPart;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureGenericPart;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureMiscellaneousSupply;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureTestEquipmentSpecialTool;
import logicole.common.datamodels.maintenance.procedure.MiscellaneousSupplyRef;
import logicole.common.datamodels.maintenance.procedure.Task;
import logicole.common.datamodels.maintenance.procedure.TestEquipmentSpecialToolRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.ValidationException;
import logicole.servers.maintenance.dao.MaintenanceProcedureDao;
import org.bson.types.ObjectId;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MaintenanceProcedureValidatorTest {

    @Spy
    @InjectMocks
    private MaintenanceProcedureValidator maintenanceProcedureValidator;
    @Mock
    private MaintenanceProcedureDao maintenanceProcedureDao;
    @Mock
    private TaskValidator taskValidator;

    private MaintenanceProcedure maintenanceProcedure;
    private String site = "testSite";
    private static final String AGENCY_SITE = "testAgencySite";

    @Before
    public void setUp() {
        maintenanceProcedure = new MaintenanceProcedure();
        maintenanceProcedure._id = new ObjectId();
        maintenanceProcedure.procedureTitle = "Test";
        maintenanceProcedure.managedByNodeRef = new OrganizationRef();
        maintenanceProcedure.managedByNodeRef.id = site;
        maintenanceProcedure.maintenanceProcedureDomain = EMaintenanceDomain.MEDICAL_EQUIPMENT;
        maintenanceProcedure.isActive = true;
    }

    @Test(expected = ValidationException.class)
    public void whenCreatingNewProcedureDraft_shouldThrowExceptionIfNull() {
        maintenanceProcedureValidator.validateNewMaintenanceProcedureDraft(null);
    }

    @Test(expected = ValidationException.class)
    public void whenCloningAgencyProcedureToLocalProcedure_shouldThrowExceptionIfNotActive() {
        maintenanceProcedure.isActive = false;
        maintenanceProcedureValidator.validateProcedureIsActive(maintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenCreatingNewProcedureDraft_shouldThrowExceptionIfProcedureTitleNull() {
        maintenanceProcedure.isDraft = true;
        maintenanceProcedure.procedureTitle = null;
        maintenanceProcedureValidator.validateNewMaintenanceProcedureDraft(maintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateExistingAgencyClonedProcedure_shouldThrowExceptionIfExist() {
        when(maintenanceProcedureDao.isProcedureAlreadyClonedOrPromoted(maintenanceProcedure.getId())).thenReturn(true);
        maintenanceProcedureValidator.validateExistingAgencyClonedProcedure(maintenanceProcedure.getId());
    }

    @Test(expected = ValidationException.class)
    public void whenValidateExistingSitePromotedProcedure_shouldThrowExceptionIfExist() {
        when(maintenanceProcedureDao.isProcedureAlreadyClonedOrPromoted(maintenanceProcedure.getId())).thenReturn(true);
        maintenanceProcedureValidator.validateExistingSitePromotedProcedure(maintenanceProcedure.getId());
    }

    @Test(expected = ValidationException.class)
    public void whenFinalizingProcedureDraft_shouldThrowExceptionIfNull() {
        maintenanceProcedure.isDraft = true;
        maintenanceProcedureValidator.validateFinalizeMaintenanceProcedureDraft(null);
    }

    @Test(expected = ValidationException.class)
    public void whenFinalizingProcedureDraft_shouldThrowExceptionIfNotDraft() {
        Task task = new Task();
        task.statement = "test";
        maintenanceProcedure.isDraft = false;
        maintenanceProcedure.inspectionTasks = List.of(task);

        maintenanceProcedureValidator.validateFinalizeMaintenanceProcedureDraft(maintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenFinalizingProcedureDraft_shouldThrowExceptionIfThereAreNoTaskStatements() {
        maintenanceProcedure.isDraft = true;
        maintenanceProcedureValidator.validateFinalizeMaintenanceProcedureDraft(maintenanceProcedure);
    }

    @Test
    public void whenFinalizingProcedureDraft_shouldNotThrowExceptionWhenAtLeastOneTaskStatementIsDefined() {
        Task task = new Task();
        task.statement = "test";
        maintenanceProcedure.isDraft = true;

        maintenanceProcedure.inspectionTasks = List.of(task);
        maintenanceProcedureValidator.validateFinalizeMaintenanceProcedureDraft(maintenanceProcedure);

        maintenanceProcedure.inspectionTasks = null;
        maintenanceProcedure.preventiveMaintenanceTasks = List.of(task);
        maintenanceProcedureValidator.validateFinalizeMaintenanceProcedureDraft(maintenanceProcedure);

        CalibrationTask calibrationTask = new CalibrationTask();
        calibrationTask.statement = "test";
        maintenanceProcedure.preventiveMaintenanceTasks = null;
        maintenanceProcedure.calibrationTasks = List.of(calibrationTask);
        maintenanceProcedureValidator.validateFinalizeMaintenanceProcedureDraft(maintenanceProcedure);

        maintenanceProcedure.calibrationTasks = null;
        maintenanceProcedure.scheduledPartsReplacementTasks = List.of(task);
        maintenanceProcedureValidator.validateFinalizeMaintenanceProcedureDraft(maintenanceProcedure);

        maintenanceProcedure.scheduledPartsReplacementTasks = null;
        maintenanceProcedure.acceptanceCalibrationTasks = List.of(calibrationTask);
        maintenanceProcedureValidator.validateFinalizeMaintenanceProcedureDraft(maintenanceProcedure);

        maintenanceProcedure.acceptanceCalibrationTasks = null;
        maintenanceProcedure.acceptanceInspectionTasks = List.of(task);
        maintenanceProcedureValidator.validateFinalizeMaintenanceProcedureDraft(maintenanceProcedure);

        assertTrue(true);
    }

    @Test(expected = ValidationException.class)
    public void whenInactivating_shouldThrowExceptionForNullMaintProc() {
        maintenanceProcedureValidator.validateInactivateMaintenanceProcedure(null, "61e18ea11ce884482478cbd2");
    }

    @Test(expected = ValidationException.class)
    public void whenInactivating_shouldThrowExceptionForNullMaintProcId() {
        String userOrgNodeId = maintenanceProcedure.managedByNodeRef.getId();
        maintenanceProcedure._id = null;
        maintenanceProcedureValidator.validateInactivateMaintenanceProcedure(maintenanceProcedure, userOrgNodeId);
    }

    @Test(expected = ValidationException.class)
    public void whenInactivating_shouldThrowExceptionIfMaintProcAlreadyInactive() {
        String userOrgNodeId = maintenanceProcedure.managedByNodeRef.getId();
        maintenanceProcedure.isActive = false;
        maintenanceProcedureValidator.validateInactivateMaintenanceProcedure(maintenanceProcedure, userOrgNodeId);
    }

    @Test(expected = ValidationException.class)
    public void whenInactivating_shouldThrowExceptionIfMaintProcIsDraft() {
        String userOrgNodeId = maintenanceProcedure.managedByNodeRef.getId();
        maintenanceProcedure.isActive = true;
        maintenanceProcedure.isDraft = true;
        maintenanceProcedureValidator.validateInactivateMaintenanceProcedure(maintenanceProcedure, userOrgNodeId);
    }

    @Test(expected = ValidationException.class)
    public void whenInactivating_shouldThrowExceptionForNullUserOrgNodeId() {
        maintenanceProcedureValidator.validateInactivateMaintenanceProcedure(maintenanceProcedure, null);
    }

    @Test(expected = ValidationException.class)
    public void whenInactivating_shouldThrowExceptionForBlankOrgNodeId() {
        String userOrgNodeId = " ";
        maintenanceProcedureValidator.validateInactivateMaintenanceProcedure(maintenanceProcedure, userOrgNodeId);
    }

    @Test(expected = ValidationException.class)
    public void whenInactivating_shouldThrowExceptionForNullManagedByNodeRef() {
        String userOrgNodeId = "61e18ea11ce884482478cbd2";
        maintenanceProcedure.managedByNodeRef = null;
        maintenanceProcedureValidator.validateInactivateMaintenanceProcedure(maintenanceProcedure, userOrgNodeId);
    }

    @Test(expected = ValidationException.class)
    public void whenInactivating_shouldThrowExceptionForNonMatchingOrgNode() {
        String userOrgNodeId = "61e18ea11ce884482478cbd2";
        maintenanceProcedure.managedByNodeRef = null;
        maintenanceProcedureValidator.validateInactivateMaintenanceProcedure(maintenanceProcedure, userOrgNodeId);
    }

    @Test(expected = ValidationException.class)
    public void whenInactivating_shouldThrowExceptionIfMaintenancePlanRefsExist() {
        String userOrgNodeId = maintenanceProcedure.managedByNodeRef.getId();
        maintenanceProcedure.maintenancePlanRefs = List.of(new MaintenancePlanRef());
        maintenanceProcedureValidator.validateInactivateMaintenanceProcedure(maintenanceProcedure, userOrgNodeId);
    }

    @Test
    public void whenInactivating_shouldNotThrowExceptionIfDataIsValid() {
        String userOrgNodeId = maintenanceProcedure.managedByNodeRef.getId();
        maintenanceProcedureValidator.validateInactivateMaintenanceProcedure(maintenanceProcedure, userOrgNodeId);
        assertTrue(true);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionIfNullForDraft() {
        maintenanceProcedureValidator.validateMaintenanceProcedureDraft(null);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionIfProcedureTitleNullForDraft() {
        maintenanceProcedure.procedureTitle = null;
        maintenanceProcedureValidator.validateMaintenanceProcedureDraft(maintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionIfNotDraftForDraft() {
        maintenanceProcedure.isDraft = false;
        maintenanceProcedureValidator.validateMaintenanceProcedureDraft(maintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionIfNullForDelete() {
        maintenanceProcedureValidator.validateDelete(null);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingGeneralInformation_shouldThrowExceptionIfNull() {
        maintenanceProcedureValidator.validateGeneralInformation(null);
    }

    @Test
    public void whenUpdatingGeneralInformation_shouldThrowExceptionIfInvalidInspectionHours() {
        maintenanceProcedure.isDraft = true;
        maintenanceProcedure.inspectionHoursRequired = -1;
        assertThrows(ValidationException.class, () -> maintenanceProcedureValidator.validateGeneralInformation(maintenanceProcedure));
        maintenanceProcedure.inspectionHoursRequired = 1000;
        assertThrows(ValidationException.class, () -> maintenanceProcedureValidator.validateGeneralInformation(maintenanceProcedure));

        maintenanceProcedure.inspectionHoursRequired = 0;
        maintenanceProcedure.preventativeMaintenanceHoursRequired = -1;
        assertThrows(ValidationException.class, () -> maintenanceProcedureValidator.validateGeneralInformation(maintenanceProcedure));
        maintenanceProcedure.preventativeMaintenanceHoursRequired = 1000;
        assertThrows(ValidationException.class, () -> maintenanceProcedureValidator.validateGeneralInformation(maintenanceProcedure));

        maintenanceProcedure.preventativeMaintenanceHoursRequired = 0;
        maintenanceProcedure.calibrationHoursRequired = -1;
        assertThrows(ValidationException.class, () -> maintenanceProcedureValidator.validateGeneralInformation(maintenanceProcedure));
        maintenanceProcedure.calibrationHoursRequired = 1000;
        assertThrows(ValidationException.class, () -> maintenanceProcedureValidator.validateGeneralInformation(maintenanceProcedure));

        maintenanceProcedure.calibrationHoursRequired = 0;
        maintenanceProcedure.scheduledPartsReplacementHoursRequired = -1;
        assertThrows(ValidationException.class, () -> maintenanceProcedureValidator.validateGeneralInformation(maintenanceProcedure));
        maintenanceProcedure.scheduledPartsReplacementHoursRequired = 1000;
        assertThrows(ValidationException.class, () -> maintenanceProcedureValidator.validateGeneralInformation(maintenanceProcedure));
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionIfNotDraftWhenDelete() {
        maintenanceProcedure.isDraft = false;
        maintenanceProcedureValidator.validateDelete(maintenanceProcedure);
    }

    @Test(expected = ValidationException.class)
    public void whenCreatingDraftFromProcedure_shouldThrowExceptionIfProcedureIsNotTheCurrentActiveVersion() {
        maintenanceProcedure.isDraft = false;
        when(maintenanceProcedureDao.isCurrentActiveVersion(maintenanceProcedure.getId())).thenReturn(false);
        maintenanceProcedureValidator.validateCreateDraftFromProcedure(maintenanceProcedure, site);
    }

    @Test(expected = ValidationException.class)
    public void whenCreatingDraftFromProcedure_shouldThrowExceptionIfSiteLevelDraftAlreadyExists() {
        maintenanceProcedure.isDraft = false;
        when(maintenanceProcedureDao.isCurrentActiveVersion(maintenanceProcedure.getId())).thenReturn(true);
        when(maintenanceProcedureDao.isDraftAlreadyCreated(maintenanceProcedure)).thenReturn(true);
        maintenanceProcedureValidator.validateCreateDraftFromProcedure(maintenanceProcedure, site);
    }

    @Test(expected = ValidationException.class)
    public void whenCreatingDraftFromProcedure_shouldThrowExceptionIfSiteDoesNotMatchUserSite() {
        maintenanceProcedure.isDraft = false;
        maintenanceProcedureValidator.validateCreateDraftFromProcedure(maintenanceProcedure, "otherSite");
    }

    @Test(expected = ValidationException.class)
    public void whenCreatingDraftFromProcedure_shouldThrowExceptionIfTryingToCreateDraftFromDraft() {
        maintenanceProcedure.isDraft = true;
        maintenanceProcedureValidator.validateCreateDraftFromProcedure(maintenanceProcedure, site);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateAddGenericPart_shouldThrowExceptionIfIdIsNull() {
        maintenanceProcedureValidator.validateAddGenericPart(null, new MaintenanceProcedureGenericPart());
    }

    @Test(expected = ValidationException.class)
    public void whenValidateAddGenericPart_shouldThrowExceptionIfGenericPartIsNull() {
        maintenanceProcedureValidator.validateAddGenericPart("testId", null);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateAddGenericPart_shouldThrowExceptionIfGenericPartTypeIsNull() {
        MaintenanceProcedureGenericPart genericPart = new MaintenanceProcedureGenericPart();
        genericPart.genericPartRef = new GenericPartRef();
        genericPart.genericPartRef.id = "testId";
        maintenanceProcedureValidator.validateAddGenericPart("testId", genericPart);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateAddGenericPart_shouldThrowExceptionIfGenericPartQuantityExceedsFourCharacters() {
        String id = "testId";
        MaintenanceProcedureGenericPart genericPart = new MaintenanceProcedureGenericPart();
        genericPart.genericPartRef = new GenericPartRef();
        genericPart.genericPartRef.id = "testId";
        genericPart.quantity = 10000;
        genericPart.maintenanceIntervalType = EMaintenanceIntervalType.PREVENTATIVE_MAINTENANCE;
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateAddGenericPart(id, genericPart);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateAddGenericPart_shouldThrowExceptionIfIsDuplicateGenericPart() {
        String id = "testId";
        MaintenanceProcedureGenericPart genericPart = new MaintenanceProcedureGenericPart();
        genericPart.genericPartRef = new GenericPartRef();
        genericPart.genericPartRef.id = "testId";
        genericPart.maintenanceIntervalType = EMaintenanceIntervalType.PREVENTATIVE_MAINTENANCE;
        maintenanceProcedure.genericParts.add(genericPart);
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateAddGenericPart(id, genericPart);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateUpdateGenericPart_shouldThrowExceptionIfIdIsNull() {
        maintenanceProcedureValidator.validateUpdateGenericPart(null, new MaintenanceProcedureGenericPart());
    }

    @Test(expected = ValidationException.class)
    public void whenValidateUpdateGenericPart_shouldThrowExceptionIfGenericPartIsNull() {
        maintenanceProcedureValidator.validateUpdateGenericPart("testId", null);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateUpdateGenericPart_shouldThrowExceptionIfGenericPartTypeIsNull() {
        MaintenanceProcedureGenericPart genericPart = new MaintenanceProcedureGenericPart();
        genericPart.genericPartRef = new GenericPartRef();
        genericPart.genericPartRef.id = "testId";
        maintenanceProcedureValidator.validateUpdateGenericPart("testId", genericPart);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateUpdateGenericPart_shouldThrowExceptionIfGenericPartQuantityExceedsFourCharacters() {
        String id = "testId";
        MaintenanceProcedureGenericPart genericPart = new MaintenanceProcedureGenericPart();
        genericPart.genericPartRef = new GenericPartRef();
        genericPart.genericPartRef.id = "testId";
        genericPart.quantity = 10000;
        genericPart.maintenanceIntervalType = EMaintenanceIntervalType.PREVENTATIVE_MAINTENANCE;
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateUpdateGenericPart(id, genericPart);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateUpdateGenericPart_shouldThrowExceptionIfIsDuplicateGenericPart() {
        String id = "testId";
        MaintenanceProcedureGenericPart genericPart = new MaintenanceProcedureGenericPart();
        genericPart.genericPartRef = new GenericPartRef();
        genericPart.genericPartRef.id = "testId";
        genericPart.maintenanceIntervalType = EMaintenanceIntervalType.PREVENTATIVE_MAINTENANCE;
        maintenanceProcedure.genericParts.add(genericPart);
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateUpdateGenericPart(id, genericPart);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateUpdateGenericPart_shouldThrowExceptionIfGenericPartIdIsNull() {
        String id = "testId";
        MaintenanceProcedureGenericPart genericPart = new MaintenanceProcedureGenericPart();
        genericPart.genericPartRef = new GenericPartRef();
        genericPart.genericPartRef.id = "testId";
        genericPart.maintenanceIntervalType = EMaintenanceIntervalType.PREVENTATIVE_MAINTENANCE;
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateUpdateGenericPart(id, genericPart);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateDeleteGenericPart_shouldThrowExceptionIfIdIsNull() {
        maintenanceProcedureValidator.validateDeleteGenericPart(null, new MaintenanceProcedureGenericPart());
    }

    @Test(expected = ValidationException.class)
    public void whenValidateDeleteGenericPart_shouldThrowExceptionIfGenericPartIsNull() {
        maintenanceProcedureValidator.validateDeleteGenericPart("testId", null);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateDeleteGenericPart_shouldThrowExceptionIfGenericPartTypeIsNull() {
        MaintenanceProcedureGenericPart genericPart = new MaintenanceProcedureGenericPart();
        genericPart.genericPartRef = new GenericPartRef();
        genericPart.genericPartRef.id = "testId";
        maintenanceProcedureValidator.validateDeleteGenericPart("testId", genericPart);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingCalibrationTask_shouldThrowExceptionWhenProcedureIdNull() {
        maintenanceProcedureValidator.validateAddCalibrationTask(null, createDefaultCalibrationTask());
    }

    @Test(expected = ValidationException.class)
    public void whenAddingCalibrationTask_shouldThrowExceptionWhenNotDraft() {
        String id = maintenanceProcedure.getId();
        CalibrationTask calibrationTask = createDefaultCalibrationTask();
        calibrationTask.statement = "test";
        maintenanceProcedure.isDraft = false;
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);

        maintenanceProcedureValidator.validateAddCalibrationTask(id, calibrationTask);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingCalibrationTask_shouldThrowExceptionWhenCalibrationTaskStatementIsNull() {
        String id = "testId";
        CalibrationTask calibrationTask = createDefaultCalibrationTask();
        calibrationTask.statement = null;
        maintenanceProcedure.isDraft = true;
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateAddCalibrationTask(id, calibrationTask);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingCalibrationTask_shouldThrowExceptionWhenCalibrationTaskTestPointsIsNull() {
        String id = "testId";
        CalibrationTask calibrationTask = createDefaultCalibrationTask();
        calibrationTask.testPoint = null;
        maintenanceProcedure.isDraft = true;
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateAddCalibrationTask(id, calibrationTask);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingCalibrationTask_shouldThrowExceptionWhenCalibrationTaskIsNull() {
        String id = "testId";
        maintenanceProcedureValidator.validateUpdateCalibrationTask(id, null);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingCalibrationTask_shouldThrowExceptionWhenNotDraft() {
        String id = maintenanceProcedure.getId();
        CalibrationTask calibrationTask = createDefaultCalibrationTask();
        calibrationTask.statement = "test";
        maintenanceProcedure.isDraft = false;
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateUpdateCalibrationTask(id, calibrationTask);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingCalibrationTask_shouldThrowExceptionWhenCalibrationTaskAcceptableValueIsNull() {
        String id = "testId";
        CalibrationTask calibrationTask = createDefaultCalibrationTask();
        calibrationTask.acceptableValuesText = null;
        maintenanceProcedure.isDraft = true;
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateUpdateCalibrationTask(id, calibrationTask);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingCalibrationTask_shouldThrowExceptionWhenCalibrationTaskTestPointsIsOutOfRange() {
        String id = "testId";
        CalibrationTask calibrationTask = createDefaultCalibrationTask();
        calibrationTask.testPoint = 0;
        maintenanceProcedure.isDraft = true;
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateUpdateCalibrationTask(id, calibrationTask);
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingCalibrationTask_shouldThrowExceptionWhenProcedureIdNull() {
        maintenanceProcedureValidator.validateDeleteCalibrationTask(null, createDefaultCalibrationTask());
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingCalibrationTask_shouldThrowExceptionWhenCalibrationTaskNull() {
        String id = "testId";
        maintenanceProcedure.isDraft = true;
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateDeleteCalibrationTask(id, null);
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingCalibrationTask_shouldThrowExceptionWhenNotDraft() {
        String id = maintenanceProcedure.getId();
        CalibrationTask calibrationTask = createDefaultCalibrationTask();
        calibrationTask.statement = "test";
        maintenanceProcedure.isDraft = false;
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateDeleteCalibrationTask(id, calibrationTask);
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingCalibrationTask_shouldThrowExceptionWhenCalibrationTaskIdIsNull() {
        String id = "testId";
        CalibrationTask calibrationTask = createDefaultCalibrationTask();
        calibrationTask.taskId = null;
        maintenanceProcedure.isDraft = true;
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateDeleteCalibrationTask(id, calibrationTask);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingTestEquipmentSpecialTool_shouldThrowExceptionWhenProcedureIdNull() {
        maintenanceProcedureValidator.validateAddTestEquipmentSpecialTool(null, createDefaultEquipmentSpecialTool());
    }

    private MaintenanceProcedureTestEquipmentSpecialTool createDefaultEquipmentSpecialTool() {
        MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool = new MaintenanceProcedureTestEquipmentSpecialTool();
        testEquipmentSpecialTool.testEquipmentSpecialToolId = "testEquipmentSpecialToolId";
        testEquipmentSpecialTool.testEquipmentSpecialToolRef = new TestEquipmentSpecialToolRef();
        testEquipmentSpecialTool.testEquipmentSpecialToolRef.id = "test";
        testEquipmentSpecialTool.testEquipmentSpecialToolRef.description = "testDescription";
        testEquipmentSpecialTool.testEquipmentSpecialToolRef.managedByNodeRef = new OrganizationRef();
        testEquipmentSpecialTool.inspection = true;
        testEquipmentSpecialTool.preventativeMaintenance = true;
        testEquipmentSpecialTool.calibration = true;
        testEquipmentSpecialTool.scheduledPartsReplacement = true;
        testEquipmentSpecialTool.acceptance = true;
        return testEquipmentSpecialTool;
    }

    private CalibrationTask createDefaultCalibrationTask() {
        CalibrationTask calibrationTask = new CalibrationTask();
        calibrationTask.taskId = "testId";
        calibrationTask.text = "testText";
        calibrationTask.acceptableValuesText = "acceptableValuesTestText";
        calibrationTask.statement = "testStatement";
        calibrationTask.testPoint = 1;
        return calibrationTask;
    }

    @Test(expected = ValidationException.class)
    public void whenAddingTestEquipmentSpecialTool_shouldThrowExceptionWhenTestEquipmentSpecialToolIsNull() {
        String id = "testId";
        MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool = createDefaultEquipmentSpecialTool();
        testEquipmentSpecialTool.testEquipmentSpecialToolRef = null;
        maintenanceProcedureValidator.validateAddTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingTestEquipmentSpecialTool_shouldThrowExceptionWhenDescriptionIsNull() {
        String id = "testId";
        MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool = createDefaultEquipmentSpecialTool();
        testEquipmentSpecialTool.testEquipmentSpecialToolRef.description = null;
        maintenanceProcedureValidator.validateAddTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingTestEquipmentSpecialTool_shouldThrowExceptionWhenManagedByIsNull() {
        String id = "testId";
        MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool = createDefaultEquipmentSpecialTool();
        testEquipmentSpecialTool.testEquipmentSpecialToolRef.managedByNodeRef = null;
        maintenanceProcedureValidator.validateAddTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingTestEquipmentSpecialTool_shouldThrowExceptionWhenAllTasksAreFalse() {
        String id = "testId";
        MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool = createDefaultEquipmentSpecialTool();
        testEquipmentSpecialTool.inspection = false;
        testEquipmentSpecialTool.preventativeMaintenance = false;
        testEquipmentSpecialTool.calibration = false;
        testEquipmentSpecialTool.scheduledPartsReplacement = false;
        testEquipmentSpecialTool.acceptance = false;
        maintenanceProcedureValidator.validateAddTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingTestEquipmentSpecialTool_shouldThrowExceptionWhenIsDuplicateOnMaintenanceProcedure() {
        String id = "testId";
        MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool = createDefaultEquipmentSpecialTool();
        testEquipmentSpecialTool.testEquipmentSpecialToolId = "otherId";
        maintenanceProcedure.testEquipmentSpecialTools = List.of(createDefaultEquipmentSpecialTool());
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateAddTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingTestEquipmentSpecialTool_shouldThrowExceptionWhenProcedureIdNull() {
        maintenanceProcedureValidator.validateUpdateTestEquipmentSpecialTool(null, createDefaultEquipmentSpecialTool());
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingTestEquipmentSpecialTool_shouldThrowExceptionWhenTestEquipmentSpecialToolIsNull() {
        String id = "testId";
        MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool = createDefaultEquipmentSpecialTool();
        testEquipmentSpecialTool.testEquipmentSpecialToolRef = null;
        maintenanceProcedureValidator.validateUpdateTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingTestEquipmentSpecialTool_shouldThrowExceptionWhenDescriptionIsNull() {
        String id = "testId";
        MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool = createDefaultEquipmentSpecialTool();
        testEquipmentSpecialTool.testEquipmentSpecialToolRef.description = null;
        maintenanceProcedureValidator.validateUpdateTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingTestEquipmentSpecialTool_shouldThrowExceptionWhenManagedByIsNull() {
        String id = "testId";
        MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool = createDefaultEquipmentSpecialTool();
        testEquipmentSpecialTool.testEquipmentSpecialToolRef.managedByNodeRef = null;
        maintenanceProcedureValidator.validateUpdateTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingTestEquipmentSpecialTool_shouldThrowExceptionWhenTestEquipmentSpecialToolIdIsNull() {
        String id = "testId";
        MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool = new MaintenanceProcedureTestEquipmentSpecialTool();
        testEquipmentSpecialTool.testEquipmentSpecialToolRef = new TestEquipmentSpecialToolRef();
        testEquipmentSpecialTool.testEquipmentSpecialToolRef.description = "testDescription";
        testEquipmentSpecialTool.testEquipmentSpecialToolRef.managedByNodeRef = new OrganizationRef();
        maintenanceProcedureValidator.validateUpdateTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingTestEquipmentSpecialTool_shouldThrowExceptionWhenAllTasksAreFalse() {
        String id = "testId";
        MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool = createDefaultEquipmentSpecialTool();
        testEquipmentSpecialTool.inspection = false;
        testEquipmentSpecialTool.preventativeMaintenance = false;
        testEquipmentSpecialTool.calibration = false;
        testEquipmentSpecialTool.scheduledPartsReplacement = false;
        testEquipmentSpecialTool.acceptance = false;
        maintenanceProcedureValidator.validateUpdateTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingTestEquipmentSpecialTool_shouldThrowExceptionWhenIsDuplicateOnMaintenanceProcedure() {
        String id = "testId";
        MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool = createDefaultEquipmentSpecialTool();
        testEquipmentSpecialTool.testEquipmentSpecialToolId = "otherId";
        maintenanceProcedure.testEquipmentSpecialTools = List.of(createDefaultEquipmentSpecialTool());
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateUpdateTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingTestEquipmentSpecialTool_shouldThrowExceptionWhenProcedureIdNull() {
        maintenanceProcedureValidator.validateDeleteTestEquipmentSpecialTool(null, createDefaultEquipmentSpecialTool());
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingTestEquipmentSpecialTool_shouldThrowExceptionWhenTestEquipmentSpecialToolIsNull() {
        maintenanceProcedureValidator.validateDeleteTestEquipmentSpecialTool("testId", null);
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingTestEquipmentSpecialTool_shouldThrowExceptionWhenTestEquipmentSpecialToolIdIsNull() {
        String id = "testId";
        MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool = createDefaultEquipmentSpecialTool();
        testEquipmentSpecialTool.testEquipmentSpecialToolId = null;
        maintenanceProcedureValidator.validateDeleteTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingMiscellaneousSupply_shouldThrowExceptionWhenProcedureIdNull() {
        maintenanceProcedureValidator.validateAddMiscellaneousSupply(null, createDefaultMiscellaneousSupply());
    }

    private MaintenanceProcedureMiscellaneousSupply createDefaultMiscellaneousSupply() {
        MaintenanceProcedureMiscellaneousSupply miscellaneousSupply = new MaintenanceProcedureMiscellaneousSupply();
        miscellaneousSupply.miscellaneousSupplyId = "miscellaneousSupplyId";
        miscellaneousSupply.miscellaneousSupplyRef = new MiscellaneousSupplyRef();
        miscellaneousSupply.miscellaneousSupplyRef.id = "test";
        miscellaneousSupply.miscellaneousSupplyRef.description = "testDescription";
        miscellaneousSupply.miscellaneousSupplyRef.managedByNodeRef = new OrganizationRef();
        miscellaneousSupply.inspection = true;
        miscellaneousSupply.preventativeMaintenance = true;
        miscellaneousSupply.calibration = true;
        miscellaneousSupply.scheduledPartsReplacement = true;
        miscellaneousSupply.acceptance = true;
        return miscellaneousSupply;
    }

    @Test(expected = ValidationException.class)
    public void whenAddingMiscellaneousSupply_shouldThrowExceptionWhenMiscellaneousSupplyIsNull() {
        String id = "testId";
        MaintenanceProcedureMiscellaneousSupply miscellaneousSupply = createDefaultMiscellaneousSupply();
        miscellaneousSupply.miscellaneousSupplyRef = null;
        maintenanceProcedureValidator.validateAddMiscellaneousSupply(id, miscellaneousSupply);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingMiscellaneousSupply_shouldThrowExceptionWhenDescriptionIsNull() {
        String id = "testId";
        MaintenanceProcedureMiscellaneousSupply miscellaneousSupply = createDefaultMiscellaneousSupply();
        miscellaneousSupply.miscellaneousSupplyRef.description = null;
        maintenanceProcedureValidator.validateAddMiscellaneousSupply(id, miscellaneousSupply);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingMiscellaneousSupply_shouldThrowExceptionWhenManagedByIsNull() {
        String id = "testId";
        MaintenanceProcedureMiscellaneousSupply miscellaneousSupply = createDefaultMiscellaneousSupply();
        miscellaneousSupply.miscellaneousSupplyRef.managedByNodeRef = null;
        maintenanceProcedureValidator.validateAddMiscellaneousSupply(id, miscellaneousSupply);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingMiscellaneousSupply_shouldThrowExceptionWhenAllTasksAreFalse() {
        String id = "testId";
        MaintenanceProcedureMiscellaneousSupply miscellaneousSupply = createDefaultMiscellaneousSupply();
        miscellaneousSupply.inspection = false;
        miscellaneousSupply.preventativeMaintenance = false;
        miscellaneousSupply.calibration = false;
        miscellaneousSupply.scheduledPartsReplacement = false;
        miscellaneousSupply.acceptance = false;
        maintenanceProcedureValidator.validateAddMiscellaneousSupply(id, miscellaneousSupply);
    }

    @Test(expected = ValidationException.class)
    public void whenAddingMiscellaneousSupply_shouldThrowExceptionWhenIsDuplicateOnMaintenanceProcedure() {
        String id = "testId";
        MaintenanceProcedureMiscellaneousSupply miscellaneousSupply = createDefaultMiscellaneousSupply();
        miscellaneousSupply.miscellaneousSupplyId = "otherId";
        maintenanceProcedure.miscellaneousSupplies = List.of(createDefaultMiscellaneousSupply());
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateAddMiscellaneousSupply(id, miscellaneousSupply);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingMiscellaneousSupply_shouldThrowExceptionWhenProcedureIdNull() {
        maintenanceProcedureValidator.validateUpdateMiscellaneousSupply(null, createDefaultMiscellaneousSupply());
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingMiscellaneousSupply_shouldThrowExceptionWhenTestEquipmentSpecialToolIsNull() {
        String id = "testId";
        MaintenanceProcedureMiscellaneousSupply miscellaneousSupply = createDefaultMiscellaneousSupply();
        miscellaneousSupply.miscellaneousSupplyRef = null;
        maintenanceProcedureValidator.validateUpdateMiscellaneousSupply(id, miscellaneousSupply);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingMiscellaneousSupply_shouldThrowExceptionWhenDescriptionIsNull() {
        String id = "testId";
        MaintenanceProcedureMiscellaneousSupply miscellaneousSupply = createDefaultMiscellaneousSupply();
        miscellaneousSupply.miscellaneousSupplyRef.description = null;
        maintenanceProcedureValidator.validateUpdateMiscellaneousSupply(id, miscellaneousSupply);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingMiscellaneousSupply_shouldThrowExceptionWhenManagedByIsNull() {
        String id = "testId";
        MaintenanceProcedureMiscellaneousSupply miscellaneousSupply = createDefaultMiscellaneousSupply();
        miscellaneousSupply.miscellaneousSupplyRef.managedByNodeRef = null;
        maintenanceProcedureValidator.validateUpdateMiscellaneousSupply(id, miscellaneousSupply);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingMiscellaneousSupply_shouldThrowExceptionWhenMiscellaneousSupplyIdIsNull() {
        String id = "testId";
        MaintenanceProcedureMiscellaneousSupply miscellaneousSupply = new MaintenanceProcedureMiscellaneousSupply();
        miscellaneousSupply.miscellaneousSupplyRef = new MiscellaneousSupplyRef();
        miscellaneousSupply.miscellaneousSupplyRef.description = "testDescription";
        miscellaneousSupply.miscellaneousSupplyRef.managedByNodeRef = new OrganizationRef();
        maintenanceProcedureValidator.validateUpdateMiscellaneousSupply(id, miscellaneousSupply);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingMiscellaneousSupply_shouldThrowExceptionWhenAllTasksAreFalse() {
        String id = "testId";
        MaintenanceProcedureMiscellaneousSupply miscellaneousSupply = createDefaultMiscellaneousSupply();
        miscellaneousSupply.inspection = false;
        miscellaneousSupply.preventativeMaintenance = false;
        miscellaneousSupply.calibration = false;
        miscellaneousSupply.scheduledPartsReplacement = false;
        miscellaneousSupply.acceptance = false;
        maintenanceProcedureValidator.validateUpdateMiscellaneousSupply(id, miscellaneousSupply);
    }

    @Test(expected = ValidationException.class)
    public void whenUpdatingMiscellaneousSupply_shouldThrowExceptionWhenIsDuplicateOnMaintenanceProcedure() {
        String id = "testId";
        MaintenanceProcedureMiscellaneousSupply miscellaneousSupply = createDefaultMiscellaneousSupply();
        miscellaneousSupply.miscellaneousSupplyId = "otherId";
        maintenanceProcedure.miscellaneousSupplies = List.of(createDefaultMiscellaneousSupply());
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateUpdateMiscellaneousSupply(id, miscellaneousSupply);
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingMiscellaneousSupply_shouldThrowExceptionWhenProcedureIdNull() {
        maintenanceProcedureValidator.validateDeleteMiscellaneousSupply(null, createDefaultMiscellaneousSupply());
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingMiscellaneousSupply_shouldThrowExceptionWhenTestEquipmentSpecialToolIsNull() {
        maintenanceProcedureValidator.validateDeleteMiscellaneousSupply("testId", null);
    }

    @Test(expected = ValidationException.class)
    public void whenDeletingMiscellaneousSupply_shouldThrowExceptionWhenMiscellaneousSupplyIsNull() {
        String id = "testId";
        MaintenanceProcedureMiscellaneousSupply miscellaneousSupply = createDefaultMiscellaneousSupply();
        miscellaneousSupply.miscellaneousSupplyId = null;
        maintenanceProcedureValidator.validateDeleteMiscellaneousSupply(id, miscellaneousSupply);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateAddCatalogPart_shouldThrowExceptionIfIdIsNull() {
        maintenanceProcedureValidator.validateAddCatalogPart(null, new MaintenanceProcedureCatalogedPart());
    }

    @Test(expected = ValidationException.class)
    public void whenValidateAddCatalogPart_shouldThrowExceptionIfCatalogPartIsNull() {
        maintenanceProcedureValidator.validateAddCatalogPart("testId", null);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateAddCatalogPart_shouldThrowExceptionIfMaintIntervalTypeIsNull() {
        MaintenanceProcedureCatalogedPart mpCatalogPart = new MaintenanceProcedureCatalogedPart();
        mpCatalogPart.catalogedPart = new CatalogedPart();
        mpCatalogPart.catalogedPartId = "catalogedPartId";
        mpCatalogPart.maintenanceIntervalType = null;
        maintenanceProcedureValidator.validateAddCatalogPart("testId", mpCatalogPart);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateAddCatalogPart_shouldThrowExceptionIfCatalogPartQuantityExceedsFourCharacters() {
        String id = "testId";
        MaintenanceProcedureCatalogedPart mpCatalogPart = new MaintenanceProcedureCatalogedPart();
        mpCatalogPart.catalogedPart = new CatalogedPart();
        mpCatalogPart.catalogedPartId = "catalogedPartId";
        mpCatalogPart.maintenanceIntervalType = EMaintenanceIntervalType.PREVENTATIVE_MAINTENANCE;
        mpCatalogPart.quantity = 10000;
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateAddCatalogPart(id, mpCatalogPart);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateAddCatalogPart_shouldThrowExceptionIfIsDuplicateCatalogPart() {
        String id = "testId";
        MaintenanceProcedureCatalogedPart mpCatalogPart = new MaintenanceProcedureCatalogedPart();
        mpCatalogPart.catalogedPart = new CatalogedPart();
        mpCatalogPart.catalogedPartId = "catalogedPartId";
        mpCatalogPart.maintenanceIntervalType = EMaintenanceIntervalType.PREVENTATIVE_MAINTENANCE;
        maintenanceProcedure.catalogedParts.add(mpCatalogPart);
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateAddCatalogPart(id, mpCatalogPart);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateUpdateCatalogPart_shouldThrowExceptionIfIdIsNull() {
        maintenanceProcedureValidator.validateUpdateCatalogPart(null, new MaintenanceProcedureCatalogedPart());
    }

    @Test(expected = ValidationException.class)
    public void whenValidateUpdateCatalogPart_shouldThrowExceptionIfCatalogPartIsNull() {
        maintenanceProcedureValidator.validateUpdateCatalogPart("testId", null);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateUpdateCatalogPart_shouldThrowExceptionIfCatalogPartTypeIsNull() {
        MaintenanceProcedureCatalogedPart mpCatalogPart = new MaintenanceProcedureCatalogedPart();
        mpCatalogPart.catalogedPart = new CatalogedPart();
        mpCatalogPart.catalogedPart.id = "testId";
        maintenanceProcedureValidator.validateUpdateCatalogPart("testId", mpCatalogPart);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateUpdateCatalogPart_shouldThrowExceptionIfCatalogPartQuantityExceedsFourCharacters() {
        String id = "testId";
        MaintenanceProcedureCatalogedPart mpCatalogPart = new MaintenanceProcedureCatalogedPart();
        mpCatalogPart.catalogedPart = new CatalogedPart();
        mpCatalogPart.catalogedPart.id = "testId";
        mpCatalogPart.maintenanceIntervalType = EMaintenanceIntervalType.PREVENTATIVE_MAINTENANCE;
        mpCatalogPart.quantity = 10000;

        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateUpdateCatalogPart(id, mpCatalogPart);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateUpdateCatalogPart_shouldThrowExceptionIfIsDuplicateCatalogPart() {
        String id = "testId";
        MaintenanceProcedureCatalogedPart mpCatalogPart = new MaintenanceProcedureCatalogedPart();
        mpCatalogPart.catalogedPart = new CatalogedPart();
        mpCatalogPart.catalogedPart.id = "testId";
        mpCatalogPart.maintenanceIntervalType = EMaintenanceIntervalType.PREVENTATIVE_MAINTENANCE;
        maintenanceProcedure.catalogedParts.add(mpCatalogPart);
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateUpdateCatalogPart(id, mpCatalogPart);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateUpdateCatalogPart_shouldThrowExceptionIfCatalogPartIdIsNull() {
        String id = "testId";
        MaintenanceProcedureCatalogedPart mpCatalogPart = new MaintenanceProcedureCatalogedPart();
        mpCatalogPart.catalogedPart = new CatalogedPart();
        mpCatalogPart.catalogedPart.id = "testId";
        mpCatalogPart.maintenanceIntervalType = EMaintenanceIntervalType.PREVENTATIVE_MAINTENANCE;
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateUpdateCatalogPart(id, mpCatalogPart);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateDeleteCatalogPart_shouldThrowExceptionIfIdIsNull() {
        maintenanceProcedureValidator.validateDeleteCatalogPart(null, new MaintenanceProcedureCatalogedPart());
    }

    @Test(expected = ValidationException.class)
    public void whenValidateDeleteCatalogPart_shouldThrowExceptionIfCatalogPartIsNull() {
        maintenanceProcedureValidator.validateDeleteCatalogPart("testId", null);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateAddingTask_shouldThrowExceptionIfInvalidTask() {
        String id = maintenanceProcedure.getId();
        Task task = new Task();
        maintenanceProcedure.isDraft = true;
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        doThrow(new ValidationException("Test")).when(taskValidator).validate(task);
        maintenanceProcedureValidator.validateAddTask(id, task);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateAddingTask_shouldThrowExceptionIfNotDraft() {
        String id = maintenanceProcedure.getId();
        Task task = new Task();
        maintenanceProcedure.isDraft = false;
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateAddTask(id, task);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateUpdatingTask_shouldThrowExceptionIfInvalidTask() {
        String id = maintenanceProcedure.getId();
        Task task = new Task();
        maintenanceProcedure.isDraft = true;
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        doThrow(new ValidationException("Test")).when(taskValidator).validate(task);
        maintenanceProcedureValidator.validateUpdateTask(id, task);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateUpdatingTask_shouldThrowExceptionIfNotDraft() {
        String id = maintenanceProcedure.getId();
        Task task = new Task();
        maintenanceProcedure.isDraft = false;
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateUpdateTask(id, task);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateDeletingTask_shouldThrowExceptionIfNotDraft() {
        String id = maintenanceProcedure.getId();
        maintenanceProcedure.isDraft = false;
        when(maintenanceProcedureDao.findById(id)).thenReturn(maintenanceProcedure);
        maintenanceProcedureValidator.validateDeleteTask(id);
    }

    @Test(expected = ValidationException.class)
    public void whenValidatePromotingMaintenanceProcedure_shouldThrowExceptionIfNull() {
        maintenanceProcedureValidator.validateAbleToPromote(null, AGENCY_SITE);
    }

    @Test(expected = ValidationException.class)
    public void whenValidatePromotingMaintenanceProcedure_shouldThrowExceptionIfDraft() {
        maintenanceProcedure.isDraft = true;
        maintenanceProcedureValidator.validateAbleToPromote(maintenanceProcedure, AGENCY_SITE);
    }

    @Test(expected = ValidationException.class)
    public void whenValidatePromotingMaintenanceProcedure_shouldThrowExceptionIfNotActive() {
        maintenanceProcedure.isActive = false;
        maintenanceProcedureValidator.validateAbleToPromote(maintenanceProcedure, AGENCY_SITE);
    }

    @Test(expected = ValidationException.class)
    public void whenValidatePromotingMaintenanceProcedure_shouldThrowExceptionIfOrgsAreSame() {
        maintenanceProcedure.managedByNodeRef.id = AGENCY_SITE;
        maintenanceProcedureValidator.validateAbleToPromote(maintenanceProcedure, AGENCY_SITE);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateAttachment_shouldThrowExceptionIfIdProcedureIsNull() {
        Attachment attachment = createTestAttachment();
        maintenanceProcedureValidator.validateAttachment(null, attachment);
    }

    private Attachment createTestAttachment() {
        Attachment attachment = new Attachment();
        FileRef fileRef = new FileRef();
        fileRef.id = "testFileId";
        attachment.fileRef = fileRef;
        return attachment;
    }

    @Test(expected = ValidationException.class)
    public void whenValidateAttachment_shouldThrowExceptionIfAttachmentIsNull() {
        maintenanceProcedureValidator.validateAttachment("testId", null);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateAttachment_shouldThrowExceptionIfFileRefIsNull() {
        Attachment attachment = createTestAttachment();
        attachment.fileRef = null;
        maintenanceProcedureValidator.validateAttachment("testId", attachment);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateAttachment_shouldThrowExceptionIfFileRefIdIsNull() {
        Attachment attachment = createTestAttachment();
        attachment.fileRef.id = null;
        maintenanceProcedureValidator.validateAttachment("testId", attachment);
    }
}
