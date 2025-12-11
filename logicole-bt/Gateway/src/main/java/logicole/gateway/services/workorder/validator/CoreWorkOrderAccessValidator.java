package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.workorder.WorkOrder;

public class CoreWorkOrderAccessValidator extends WorkOrderAccessValidator {
    public CoreWorkOrderAccessValidator(WorkOrder workOrder, CurrentUserBT currentUserBT) {
        this.workOrder = workOrder;
        this.currentUserBT = currentUserBT;
    }
}
