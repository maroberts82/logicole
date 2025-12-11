package logicole.gateway.services.asset.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.system.TagRef;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.asset.AssetService;
import logicole.gateway.services.workorder.WorkOrderService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class TagSyncProcessor implements ISyncProcessor {
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    AssetService assetService;
    @Inject
    private WorkOrderService workorderService;
    @Inject
    private ILogger logger;
    
    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {
            TagRef tagRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), TagRef.class);
            if (dataReferenceUpdate.getEntityDeleted().equals(false)) {
                logger.info("Updating {} {} in all Asset documents.", EReferences.TAG.toString(), tagRef.id);
                assetService.updateTagRefInAssets(tagRef);
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Tag: " + e.getMessage());
        }

        try {
            workorderService.processTagRefUpdate(dataReferenceUpdate);
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted {}: {}",
                    EReferences.TAG.toString(), e.getMessage());
        }
    }
}
