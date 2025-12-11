package logicole.servers.workorder.business.validation;

import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;

import javax.validation.constraints.NotNull;

public class MedicalEquipmentWorkOrderGeneralValidator {

    private MedicalEquipmentWorkOrderGeneralValidator() {
        // no direct instantiation
    }

    public static void validate(@NotNull WorkOrder workOrder) {
        if (workOrder.priorityGroupRef == null || StringUtil.isBlankOrNull(workOrder.priorityGroupRef.name)) {
            throw new ValidationException("Priority Group cannot be null");
        }

        if (workOrder.workLocation == null) {
            throw new ValidationException("Work Location cannot be null");
        }
    }

}
