package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.exception.ValidationException;

import javax.enterprise.context.ApplicationScoped;
import javax.validation.constraints.NotNull;
import java.util.Objects;

@ApplicationScoped
public class WorkOrderSectionValidator {
    public void validate(@NotNull WorkOrder workOrder) {
        if (workOrder.sectionRefs != null) {
            long sectionCount = workOrder.sectionRefs.stream().filter(Objects::nonNull).map(sectionRef -> sectionRef.id).distinct().count();
            if (sectionCount > workOrder.sectionRefs.size()) {
                throw new ValidationException("Sections cannot contain duplicates");
            }
        }
    }
}
