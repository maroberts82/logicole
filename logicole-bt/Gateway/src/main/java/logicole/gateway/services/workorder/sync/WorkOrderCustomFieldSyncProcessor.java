package logicole.gateway.services.workorder.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.general.customfield.CustomFieldRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.workorder.WorkOrderService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class WorkOrderCustomFieldSyncProcessor implements ISyncProcessor {
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private WorkOrderService workOrderService;
    @Inject
    private ILogger logger;
    
    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {
            CustomFieldRef customFieldRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), CustomFieldRef.class);
            if (dataReferenceUpdate.getEntityDeleted().equals(true)) {
                logger.info("Removing {} {} from all WorkOrder documents.", EReferences.CUSTOM_FIELD.toString(), customFieldRef.id);
                workOrderService.removeCustomFieldRefFromWorkOrders(customFieldRef);
            } else {
                logger.info("Updating {} {} in all WorkOrder documents.", EReferences.CUSTOM_FIELD.toString(), customFieldRef.id);
                workOrderService.updateCustomFieldRefInWorkOrders(customFieldRef);
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted CustomFieldRef: " + e.getMessage());
        }
    }
    
}
