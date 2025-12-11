package logicole.servers.maintenance.business.validator;

import logicole.common.datamodels.maintenance.procedure.MiscellaneousSupply;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.ValidationException;
import logicole.servers.maintenance.dao.MaintenanceProcedureDao;
import logicole.servers.maintenance.dao.MiscellaneousSupplyDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MiscellaneousSupplyValidatorTest {

    @Spy
    @InjectMocks
    private MiscellaneousSupplyValidator miscellaneousSupplyValidator;
    @Mock
    private MaintenanceProcedureDao maintenanceProcedureDao;
    @Mock
    private MiscellaneousSupplyDao miscellaneousSupplyDao;

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenTryingToDeleteRecordBeingReferencedInAnActiveProcedure() {
        String id = "testId";
        when(maintenanceProcedureDao.isMiscSupplyReferencedInActiveProcedure(id)).thenReturn(true);
        miscellaneousSupplyValidator.validateDelete(id);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenSupplyIsMissingDescription() {
        MiscellaneousSupply miscellaneousSupply = createDefaultMiscellaneousSupply();
        miscellaneousSupply.description = null;
        miscellaneousSupplyValidator.validateUpdate(miscellaneousSupply);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenSupplyIsMissingManagedBy() {
        MiscellaneousSupply miscellaneousSupply = createDefaultMiscellaneousSupply();
        miscellaneousSupply.managedByNodeRef = null;
        miscellaneousSupplyValidator.validateUpdate(miscellaneousSupply);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenSupplyIsDuplicate() {
        MiscellaneousSupply miscellaneousSupply = createDefaultMiscellaneousSupply();
        when(miscellaneousSupplyDao.isDuplicate(miscellaneousSupply)).thenReturn(true);
        miscellaneousSupplyValidator.validateUpdate(miscellaneousSupply);
    }

    private MiscellaneousSupply createDefaultMiscellaneousSupply() {
        MiscellaneousSupply miscellaneousSupply = new MiscellaneousSupply();
        miscellaneousSupply.description = "description";
        miscellaneousSupply.managedByNodeRef = new OrganizationRef();
        return miscellaneousSupply;
    }

}
