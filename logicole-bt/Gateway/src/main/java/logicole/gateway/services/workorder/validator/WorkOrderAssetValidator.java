package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.exception.ValidationException;

import javax.enterprise.context.ApplicationScoped;
import javax.validation.constraints.NotNull;

@ApplicationScoped
public class WorkOrderAssetValidator {
    public void validate(@NotNull WorkOrder workOrder) {
        if (workOrder.assetRefs != null) {
            long assetCount = workOrder.assetRefs.stream().map(assetRef -> assetRef.id).distinct().count();
            if (assetCount != workOrder.assetRefs.size()) {
                throw new ValidationException("Equipment cannot contain duplicates");
            }
        }
    }
}
