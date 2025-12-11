package logicole.servers.workorder.business.validation;

import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.workorder.ClassificationTypeRef;
import logicole.common.datamodels.workorder.EWorkLocation;
import logicole.common.datamodels.workorder.MedicalEquipmentWrapper;
import logicole.common.datamodels.workorder.PriorityGroupRef;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderTypeRef;
import logicole.common.general.exception.ValidationException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Date;

@RunWith(MockitoJUnitRunner.class)
public class MedicalEquipmentWorkOrderValidatorTest {
    @Spy
    @InjectMocks
    private MedicalEquipmentWorkOrderValidator medicalEquipmentWorkOrderValidator;
    private WorkOrder workOrder;

    @Before
    public void setUp() {
        workOrder = new WorkOrder();
        workOrder.workLocation = EWorkLocation.ON_SITE;
        workOrder.priorityGroupRef = new PriorityGroupRef();
        workOrder.requestDate = new Date();
        workOrder.requesterName = "testRequesterName";
        workOrder.serviceRequested = "testServiceRequested";
        workOrder.medicalEquipmentWrapper = new MedicalEquipmentWrapper();
        workOrder.medicalEquipmentWrapper.customerRef = new OrganizationRef();
        workOrder.medicalEquipmentWrapper.customerRef.id = "testCustomerId";
        workOrder.assetRef = new AssetRef();
        workOrder.assetRef.id = "testAssetId";
        workOrder.classificationTypeRef = new ClassificationTypeRef();
        workOrder.workOrderTypeRef = new WorkOrderTypeRef();
    }

    @Test
    public void shouldBeValidWhenAllFieldsAreValid() {
        medicalEquipmentWorkOrderValidator.validate(workOrder);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenNoEquipmentAndNoCustomer() {
        workOrder.assetRef = null;
        workOrder.medicalEquipmentWrapper.customerRef = null;
        medicalEquipmentWorkOrderValidator.validate(workOrder);
    }

    @Test
    public void shouldBeValidWhenEquipmentButNoCustomer() {
        workOrder.medicalEquipmentWrapper.customerRef = null;
        medicalEquipmentWorkOrderValidator.validate(workOrder);
    }

    @Test
    public void shouldBeValidWhenCustomerButNoEquipment() {
        workOrder.assetRef = null;
        medicalEquipmentWorkOrderValidator.validate(workOrder);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionIfRequestDateIsInTheFuture() {
        workOrder.requestDate = new Date(new Date().getTime() + 10000L);
        medicalEquipmentWorkOrderValidator.validate(workOrder);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenRequiredFieldPriorityGroupIsMissing() {
        workOrder.priorityGroupRef = null;
        medicalEquipmentWorkOrderValidator.validate(workOrder);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenRequiredFieldWorkLocationIsMissing() {
        workOrder.workLocation = null;
        medicalEquipmentWorkOrderValidator.validate(workOrder);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenRequiredFieldRequestDateIsMissing() {
        workOrder.requestDate = null;
        medicalEquipmentWorkOrderValidator.validate(workOrder);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenRequiredFieldServiceRequestedIsMissing() {
        workOrder.serviceRequested = null;
        medicalEquipmentWorkOrderValidator.validate(workOrder);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenRequiredFieldCategoryIsMissing() {
        workOrder.classificationTypeRef = null;
        medicalEquipmentWorkOrderValidator.validate(workOrder);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenRequiredFieldWorkOrderTypeIsMissing() {
        workOrder.workOrderTypeRef = null;
        medicalEquipmentWorkOrderValidator.validate(workOrder);
    }
}
