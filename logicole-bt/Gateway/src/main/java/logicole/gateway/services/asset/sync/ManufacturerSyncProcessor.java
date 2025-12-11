package logicole.gateway.services.asset.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.asset.classification.ManufacturerRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.asset.AssetClassificationService;
import logicole.gateway.services.asset.AssetService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class ManufacturerSyncProcessor implements ISyncProcessor {
    
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    AssetClassificationService assetClassificationService;
    @Inject
    AssetService assetService;
    @Inject
    private ILogger logger;
    
    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {
            ManufacturerRef manufacturerRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), ManufacturerRef.class);
            if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                logger.info("NOT removing {} {} from any CommonModel documents.", EReferences.ASSET_MANUFACTURER.toString(), manufacturerRef.id);
            } else {
                logger.info("Updating Manufacturer {}.", manufacturerRef.id);
                assetClassificationService.updateManufacturerRefs(manufacturerRef);
                assetService.updateManufacturerRefsInAssets(manufacturerRef);
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Manufacturer: " + e.getMessage());
        }
    }
}
