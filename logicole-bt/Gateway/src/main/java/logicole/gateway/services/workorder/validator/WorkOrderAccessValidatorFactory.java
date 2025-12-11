package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.workorder.WorkOrder;


public class WorkOrderAccessValidatorFactory {

    private WorkOrderAccessValidatorFactory() {
        // private to prevent direct instantiation
    }

    public static WorkOrderAccessValidator getValidator(WorkOrder workOrder, CurrentUserBT currentUserBT) {
        if (EMaintenanceDomain.REAL_PROPERTY.equals(workOrder.workOrderDomain)) {
            return new RealPropertyWorkOrderAccessValidator(workOrder, currentUserBT);
        } else {
            return new CoreWorkOrderAccessValidator(workOrder, currentUserBT);
        }
    }
}
