package logicole.servers.maintenance.business.validator;

import logicole.common.datamodels.maintenance.procedure.GenericPart;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.ValidationException;
import logicole.servers.maintenance.dao.GenericPartDao;
import logicole.servers.maintenance.dao.MaintenanceProcedureDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class GenericPartValidatorTest {

    @Spy
    @InjectMocks
    private GenericPartValidator genericPartValidator;
    @Mock
    private MaintenanceProcedureDao maintenanceProcedureDao;
    @Mock
    private GenericPartDao genericPartDao;

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenTryingToAddDuplicate() {
        GenericPart genericPart = createDefaultGenericPart();
        when(genericPartDao.isDuplicate(genericPart)).thenReturn(true);
        genericPartValidator.validateUpdate(genericPart);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenTryingToDeleteRecordBeingReferencedInAnActiveProcedure() {
        String id = "testId";
        when(maintenanceProcedureDao.isGenericPartReferencedInActiveProcedure(id)).thenReturn(true);
        genericPartValidator.validateDelete(id);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenGenericPartyIsMissingNumber() {
        GenericPart genericPart = createDefaultGenericPart();
        genericPart.number = null;
        genericPartValidator.validateUpdate(genericPart);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenGenericPartyIsMissingManufacturer() {
        GenericPart genericPart = createDefaultGenericPart();
        genericPart.manufacturer = null;
        genericPartValidator.validateUpdate(genericPart);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenGenericPartyIsMissingDescription() {
        GenericPart genericPart = createDefaultGenericPart();
        genericPart.description = null;
        genericPartValidator.validateUpdate(genericPart);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenGenericPartyIsMissingManagedBy() {
        GenericPart genericPart = createDefaultGenericPart();
        genericPart.managedByNodeRef = null;
        genericPartValidator.validateUpdate(genericPart);
    }

    private GenericPart createDefaultGenericPart() {
        GenericPart genericPart = new GenericPart();
        genericPart.manufacturer = "manufacturer";
        genericPart.number = "number";
        genericPart.description = "description";
        genericPart.managedByNodeRef = new OrganizationRef();
        return genericPart;
    }
}
