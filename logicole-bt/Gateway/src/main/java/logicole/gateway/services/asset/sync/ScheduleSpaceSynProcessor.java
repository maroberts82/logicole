package logicole.gateway.services.asset.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.general.logging.ILogger;
import logicole.gateway.services.asset.AssetScheduleService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class ScheduleSpaceSynProcessor implements ISyncProcessor {

    @Inject
    private AssetScheduleService scheduleService;
    @Inject
    private ILogger logger;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        processAssetRefUpdate(dataReferenceUpdate);
    }

    private void processAssetRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        try {
              scheduleService.processSpaceRefUpdate(dataReferenceUpdate);
        } catch(IOException e) {
            logger.error("An error occurred while processing the updated or deleted {}: {}",
                    EReferences.SPACE.toString(), e.getMessage());
        }
    }
}
