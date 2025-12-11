package logicole.servers.maintenance.business.validator;

import logicole.common.datamodels.maintenance.technician.MasterTrainingRecord;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.ValidationException;
import org.bson.types.ObjectId;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class MasterTrainingRecordValidatorTest {

    @Spy
    @InjectMocks
    private MasterTrainingRecordValidator masterTrainingRecordValidator;


    @Test(expected = ValidationException.class)
    public void whenValidatingAdd_shouldThrowExceptionIfMasterTrainingRecordNull() {
        masterTrainingRecordValidator.validateAdd(null);
    }

    @Test(expected = ValidationException.class)
    public void whenValidatingUpdate_shouldThrowExceptionIfDescriptionIdBlank() {
        String userSite = "testSite";
        MasterTrainingRecord masterTrainingRecord = createDefaultRecord(userSite);
        masterTrainingRecord._id = null;
        masterTrainingRecordValidator.validateUpdate(userSite, masterTrainingRecord);
    }

    @Test(expected = ValidationException.class)
    public void whenValidatingUpdate_shouldThrowExceptionIfSiteDoesNotMatchUserSite() {
        String userSite = "testSite";
        MasterTrainingRecord masterTrainingRecord = createDefaultRecord("otherSite");
        masterTrainingRecordValidator.validateUpdate(userSite, masterTrainingRecord);
    }

    @Test(expected = ValidationException.class)
    public void whenValidatingDelete_shouldThrowExceptionIfSiteDoesNotMatchUserSite() {
        String userSite = "testSite";
        MasterTrainingRecord masterTrainingRecord = createDefaultRecord("otherSite");
        masterTrainingRecordValidator.validateDelete(userSite, masterTrainingRecord);
    }

    private MasterTrainingRecord createDefaultRecord(String userSite) {
        MasterTrainingRecord masterTrainingRecord = new MasterTrainingRecord();
        masterTrainingRecord._id = new ObjectId();
        masterTrainingRecord.conductedBy = "test";
        masterTrainingRecord.courseTitle = "test";
        masterTrainingRecord.managedByNodeRef = new OrganizationRef();
        masterTrainingRecord.managedByNodeRef.id = userSite;
        return masterTrainingRecord;
    }
}
