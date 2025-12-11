package logicole.gateway.services.asset.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.asset.AssetService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class AssetRoomSyncProcessor implements ISyncProcessor {
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    AssetService assetService;
    @Inject
    private ILogger logger;
    
    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {
            SpaceRef spaceRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), SpaceRef.class);
            if (dataReferenceUpdate.getEntityDeleted().equals(Boolean.TRUE)) {
                logger.info("NOT removing {} {} from any Asset documents.", EReferences.FACILITY.toString(), spaceRef.id);
            } else {
                logger.info("Updating Space {}.", spaceRef.id);
                assetService.updateSpaceRefsInAssets(spaceRef);
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Facility: " + e.getMessage());
        }
    }
}
