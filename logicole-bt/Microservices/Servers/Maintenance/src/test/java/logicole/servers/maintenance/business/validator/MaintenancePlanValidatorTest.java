package logicole.servers.maintenance.business.validator;

import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.maintenance.plan.EMaintenanceResponsibility;
import logicole.common.datamodels.maintenance.plan.MaintenancePlan;
import logicole.common.datamodels.maintenance.procedure.MedicalEquipmentMaintenanceProcedureSummary;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ValidationException;
import logicole.servers.maintenance.dao.MaintenancePlanDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MaintenancePlanValidatorTest {

    @Spy
    @InjectMocks
    private MaintenancePlanValidator maintenancePlanValidator;

    @Mock
    private MaintenancePlanIntervalsValidator maintenancePlanIntervalsValidator;

    @Mock
    private MaintenancePlanDao maintenancePlanDao;

    private MaintenancePlan maintenancePlan;
    private static final String AGENCY_NODE = "agencyNode";

    @Before
    public void setUp() {
        maintenancePlan = new MaintenancePlan();
        maintenancePlan.managedByNodeRef = new OrganizationRef();
        maintenancePlan.managedByNodeRef.id = "nodeRefId";
        maintenancePlan.managedByNodeRef.ancestry = AGENCY_NODE;
        maintenancePlan.nomenclatureRef = new NomenclatureRef();
        maintenancePlan.nomenclatureRef.id = "testId";
        maintenancePlan.maintenanceResponsibility = EMaintenanceResponsibility.CALIBRATION_LAB;
    }

    @Test
    public void validateSuccessful() {
        doNothing().when(maintenancePlanIntervalsValidator).validate(maintenancePlan);
        maintenancePlanValidator.validate(maintenancePlan);
    }

    @Test(expected = ValidationException.class)
    public void validateThrowsExceptionWhenNull() {
        maintenancePlanValidator.validate(null);
    }

    @Test(expected = ValidationException.class)
    public void validateThrowsExceptionWhenNullNomenclature() {
        maintenancePlan.nomenclatureRef = null;
        maintenancePlanValidator.validate(maintenancePlan);
    }

    @Test(expected = ValidationException.class)
    public void validateThrowsExceptionWhenNomenclatureIdBlank() {
        maintenancePlan.nomenclatureRef.id = "";
        maintenancePlanValidator.validate(maintenancePlan);
    }

    @Test(expected = ValidationException.class)
    public void validateThrowsExceptionWhenNullMaintenanceResponsibility() {
        maintenancePlan.maintenanceResponsibility = null;
        maintenancePlanValidator.validate(maintenancePlan);
    }

    @Test(expected = ValidationException.class)
    public void validateThrowsExceptionWhenIntervalsInvalid() {
        doThrow(ValidationException.class).when(maintenancePlanIntervalsValidator).validate(maintenancePlan);
        maintenancePlanValidator.validate(maintenancePlan);
    }

    @Test(expected = ValidationException.class)
    public void validateNoDuplicateThrowsExceptionWhenThereAlreadyExistsMaintenancePlan() {
        when(maintenancePlanDao.isMaintenancePlanDefined(maintenancePlan)).thenReturn(true);
        maintenancePlanValidator.validateMaintenancePlanNotDuplicate(maintenancePlan);
    }

    @Test
    public void validateNoDuplicateIsSuccessfulWhenThereDoesNotExistMaintenancePlanForAssetOrNomenclature() {
        maintenancePlan.assetRef = new AssetRef();
        maintenancePlan.assetRef.id = "testId";
        when(maintenancePlanDao.isMaintenancePlanDefined(maintenancePlan)).thenReturn(false);
        maintenancePlanValidator.validateMaintenancePlanNotDuplicate(maintenancePlan);
    }

    @Test(expected = ValidationException.class)
    public void validateCanBeDeletedThrowsExceptionWhenMaintenancePlanIsNull() {
        maintenancePlanValidator.validateCanBeDeleted(null, null);
    }

    @Test(expected = ValidationException.class)
    public void validateCanBeDeletedThrowsExceptionWhenManagedByNodeIsNull() {
        maintenancePlan.managedByNodeRef = null;
        maintenancePlanValidator.validateCanBeDeleted(maintenancePlan, null);
    }

    @Test(expected = ValidationException.class)
    public void validateCanBeDeletedThrowsExceptionWhenCurrentUserIsNull() {
        maintenancePlanValidator.validateCanBeDeleted(maintenancePlan, null);
    }

    @Test(expected = ValidationException.class)
    public void validateCanBeDeletedThrowsExceptionWhenCurrentUserOrgDoesNotMatchManagedByOrg() {
        CurrentUserBtRef currentUser = new CurrentUserBtRef();
        currentUser.currentOrgId = "otherOrgId";
        maintenancePlan.managedByNodeRef.id = "orgId";
        maintenancePlanValidator.validateCanBeDeleted(maintenancePlan, currentUser);
    }

    @Test
    public void validateCanBeDeletedIsSuccessfulWhenCurrentUserOrgMatchesManagedByOrg() {
        CurrentUserBtRef currentUser = new CurrentUserBtRef();
        currentUser.currentOrgId = "orgId";
        maintenancePlan.managedByNodeRef.id = "orgId";
        maintenancePlanValidator.validateCanBeDeleted(maintenancePlan, currentUser);
    }

    @Test(expected = ValidationException.class)
    public void validateCanBeEditedThrowsExceptionWhenCurrentUserOrgDoesNotMatchManagedByOrg() {
        CurrentUserBtRef currentUser = new CurrentUserBtRef();
        currentUser.currentOrgId = "otherOrgId";
        maintenancePlan.managedByNodeRef.id = "orgId";
        maintenancePlanValidator.validateCanBeEdited(maintenancePlan, currentUser);
    }

    @Test
    public void validateCanBeEditedIsSuccessfulWhenCurrentUserOrgMatchesManagedByOrg() {
        CurrentUserBtRef currentUser = new CurrentUserBtRef();
        currentUser.currentOrgId = "orgId";
        maintenancePlan.managedByNodeRef.id = "orgId";
        maintenancePlanValidator.validateCanBeEdited(maintenancePlan, currentUser);
    }

    @Test(expected = ValidationException.class)
    public void whenValidateProcedures_shouldThrowExceptionWhenSiteProcedureIsNotWithinPlanAncestry() {
        String ancestry = "testAncestry";
        CurrentUserBtRef currentUser = new CurrentUserBtRef();
        currentUser.currentOrgId = "orgId";
        maintenancePlan.localProcedureSummary = new MedicalEquipmentMaintenanceProcedureSummary();
        maintenancePlan.localProcedureSummary.managedByNodeId = "otherId";
        maintenancePlanValidator.validateProcedures(maintenancePlan, currentUser, ancestry);
    }
}