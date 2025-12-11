package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.validation.constraints.NotNull;
import java.util.Objects;

@ApplicationScoped
public class WorkOrderSpaceValidator {
    public void validate(@NotNull WorkOrder workOrder) {
        if (workOrder.spaceRefs != null) {
            long roomCount = workOrder.spaceRefs.stream().filter(Objects::nonNull).map(spaceRef -> spaceRef.id).distinct().count();
            if (roomCount > workOrder.spaceRefs.size()) {
                throw new ValidationException("Rooms cannot contain duplicates");
            }
        }

        if ((workOrder.spaceRefs == null || workOrder.spaceRefs.isEmpty()) && StringUtil.isBlankOrNull(workOrder.otherLocation)) {
            throw new ValidationException("Rooms and Other Location cannot both be empty");
        }
    }
}
