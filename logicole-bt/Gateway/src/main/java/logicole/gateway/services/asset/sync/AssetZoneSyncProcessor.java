package logicole.gateway.services.asset.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.asset.AssetService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class AssetZoneSyncProcessor implements ISyncProcessor {
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    AssetService assetService;
    @Inject
    private ILogger logger;
    
    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {
            ZoneRef zoneRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), ZoneRef.class);
            if (dataReferenceUpdate.getEntityDeleted().equals(true)) {
                logger.info("Removing {} {} from all Asset documents.", EReferences.ASSET.toString(), zoneRef.id);
                assetService.deleteZoneRefsInAssets(zoneRef);
                
            } else {
                logger.info("Updating {} {} in all Asset documents.", EReferences.ASSET.toString(), zoneRef.id);
                assetService.updateZoneRefsInAssets(zoneRef);
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Tag: " + e.getMessage());
        }
    }
}
