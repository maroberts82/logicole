package logicole.gateway.services.asset.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.asset.classification.VendorRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.asset.AssetService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class AssetVendorSyncProcessor implements ISyncProcessor {
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    AssetService assetService;
    @Inject
    private ILogger logger;
    
    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {
            VendorRef vendorRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), VendorRef.class);
            if (dataReferenceUpdate.getEntityDeleted().equals(true)) {
                logger.info("Removing {} {} from all Asset documents.", EReferences.ASSET.toString(), vendorRef.id);
                assetService.deleteVendorRefsInAssets(vendorRef);
                
            } else {
                logger.info("Updating {} {} in all Asset documents.", EReferences.ASSET.toString(), vendorRef.id);
                assetService.updateVendorRefsInAssets(vendorRef);
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Tag: " + e.getMessage());
        }
    }
}
