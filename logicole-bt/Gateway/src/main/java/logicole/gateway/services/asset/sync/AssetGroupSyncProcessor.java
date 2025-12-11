package logicole.gateway.services.asset.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.asset.management.AssetGroupRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.asset.AssetScheduleService;
import logicole.gateway.services.asset.AssetService;
import logicole.gateway.services.workorder.WorkOrderService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class AssetGroupSyncProcessor implements ISyncProcessor {
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    AssetService assetService;
    @Inject
    AssetScheduleService assetScheduleService;
    @Inject
    WorkOrderService workOrderService;
    @Inject
    private ILogger logger;
    
    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {
            AssetGroupRef assetGroupRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), AssetGroupRef.class);
            if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {  // TODO: I think we can do this
                logger.info("Removing {} {} from all Asset documents.", EReferences.ASSET_GROUP_REF.toString(), assetGroupRef.id);
                assetService.deleteAssetGroupRefFromAssets(assetGroupRef);
            } else {
                logger.info("Updating assetGroupRef {}.", assetGroupRef.id);
                assetService.updateAssetGroupRefInAssets(assetGroupRef);
            }
            assetScheduleService.processAssetGroupRefUpdate(dataReferenceUpdate);
            workOrderService.processAssetGroupRefUpdate(dataReferenceUpdate);
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted AssetGroup: " + e.getMessage());
        }
    
    }
}
