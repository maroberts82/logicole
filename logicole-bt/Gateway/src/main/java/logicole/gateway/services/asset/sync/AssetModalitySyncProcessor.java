package logicole.gateway.services.asset.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.general.logging.ILogger;
import logicole.gateway.services.asset.AssetClassificationService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class AssetModalitySyncProcessor implements ISyncProcessor {
    @Inject
    AssetClassificationService assetClassificationService;
    @Inject
    private ILogger logger;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {
            assetClassificationService.processModalityRefUpdate(dataReferenceUpdate);
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Modality: " + e.getMessage());
        }

    }
}
