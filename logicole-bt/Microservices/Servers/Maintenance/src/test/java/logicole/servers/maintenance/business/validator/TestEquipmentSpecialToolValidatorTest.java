package logicole.servers.maintenance.business.validator;

import logicole.common.datamodels.maintenance.procedure.TestEquipmentSpecialTool;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.ValidationException;
import logicole.servers.maintenance.dao.MaintenanceProcedureDao;
import logicole.servers.maintenance.dao.TestEquipmentSpecialToolDao;
import org.bson.types.ObjectId;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class TestEquipmentSpecialToolValidatorTest {

    @Spy
    @InjectMocks
    private TestEquipmentSpecialToolValidator testEquipmentSpecialToolValidator;
    @Mock
    private TestEquipmentSpecialToolDao testEquipmentSpecialToolDao;
    @Mock
    private MaintenanceProcedureDao maintenanceProcedureDao;

    @Test(expected = ValidationException.class)
    public void whenValidatingAdd_shouldThrowExceptionWhenDuplicateExists() {
        TestEquipmentSpecialTool testEquipmentSpecialTool = createDefaultRecord("testSite");
        when(testEquipmentSpecialToolDao.isDuplicate(testEquipmentSpecialTool)).thenReturn(true);
        testEquipmentSpecialToolValidator.validateAdd(testEquipmentSpecialTool);
    }

    @Test(expected = ValidationException.class)
    public void whenValidatingAdd_shouldThrowExceptionIfDescriptionIsBlank() {
        TestEquipmentSpecialTool testEquipmentSpecialTool = createDefaultRecord("testSite");
        testEquipmentSpecialTool.description = "";
        testEquipmentSpecialToolValidator.validateAdd(testEquipmentSpecialTool);
    }

    @Test(expected = ValidationException.class)
    public void whenValidatingUpdate_shouldThrowExceptionWhenDuplicateExists() {
        String userSite = "testSite";
        TestEquipmentSpecialTool testEquipmentSpecialTool = createDefaultRecord(userSite);
        when(testEquipmentSpecialToolDao.isDuplicate(testEquipmentSpecialTool)).thenReturn(true);
        testEquipmentSpecialToolValidator.validateUpdate(userSite, testEquipmentSpecialTool);
    }

    @Test(expected = ValidationException.class)
    public void whenValidatingUpdate_shouldThrowExceptionIfDescriptionIsBlank() {
        String userSite = "testSite";
        TestEquipmentSpecialTool testEquipmentSpecialTool = createDefaultRecord(userSite);
        testEquipmentSpecialTool.description = "";
        testEquipmentSpecialToolValidator.validateUpdate(userSite, testEquipmentSpecialTool);
    }

    @Test(expected = ValidationException.class)
    public void whenValidatingUpdate_shouldThrowExceptionIfSiteDoesNotMatchUserSite() {
        String userSite = "testSite";
        TestEquipmentSpecialTool testEquipmentSpecialTool = createDefaultRecord("otherSite");
        testEquipmentSpecialToolValidator.validateUpdate(userSite, testEquipmentSpecialTool);
    }

    @Test(expected = ValidationException.class)
    public void whenValidatingDelete_shouldThrowExceptionIfSiteDoesNotMatchUserSite() {
        String userSite = "testSite";
        TestEquipmentSpecialTool testEquipmentSpecialTool = createDefaultRecord("otherSite");
        testEquipmentSpecialToolValidator.validateDelete(userSite, testEquipmentSpecialTool);
    }

    @Test(expected = ValidationException.class)
    public void whenValidatingDelete_shouldThrowExceptionIfBeingReferencedInAnActiveProcedure() {
        String userSite = "testSite";
        TestEquipmentSpecialTool testEquipmentSpecialTool = createDefaultRecord(userSite);
        when(maintenanceProcedureDao.isTestEquipmentReferencedInActiveProcedure(testEquipmentSpecialTool.getId())).thenReturn(true);
        testEquipmentSpecialToolValidator.validateDelete(userSite, testEquipmentSpecialTool);
    }

    private TestEquipmentSpecialTool createDefaultRecord(String userSite) {
        TestEquipmentSpecialTool testEquipmentSpecialTool = new TestEquipmentSpecialTool();
        testEquipmentSpecialTool._id = new ObjectId();
        testEquipmentSpecialTool.description = "test";
        testEquipmentSpecialTool.managedByNodeRef = new OrganizationRef();
        testEquipmentSpecialTool.managedByNodeRef.id = userSite;
        return testEquipmentSpecialTool;
    }
}
