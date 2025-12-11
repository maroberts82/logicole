package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.workorder.WorkOrder;
import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class WorkOrderAccessValidatorFactoryTest {

    @Test
    public void getValidator_withDomainOfRealProperty_thenReturnRealPropertyWorkOrderAccessValidator() {
        WorkOrderAccessValidator workOrderAccessValidator = WorkOrderAccessValidatorFactory.getValidator(new WorkOrder(), null);
        assertTrue(workOrderAccessValidator instanceof RealPropertyWorkOrderAccessValidator);
    }

    @Test
    public void getValidator_withDomainOfMedicalEquipment_thenReturnCoreWorkOrderAccessValidator() {
        WorkOrder workOrder = new WorkOrder();
        workOrder.workOrderDomain = EMaintenanceDomain.MEDICAL_EQUIPMENT;
        WorkOrderAccessValidator workOrderAccessValidator = WorkOrderAccessValidatorFactory.getValidator(workOrder, null);
        assertTrue(workOrderAccessValidator instanceof CoreWorkOrderAccessValidator);
    }

}
