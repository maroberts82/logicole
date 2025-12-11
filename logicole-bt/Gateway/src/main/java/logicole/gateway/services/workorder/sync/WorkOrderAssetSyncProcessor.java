package logicole.gateway.services.workorder.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.general.logging.ILogger;
import logicole.gateway.services.workorder.WorkOrderService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class WorkOrderAssetSyncProcessor implements ISyncProcessor {

    @Inject
    private WorkOrderService workorderService;
    @Inject
    private ILogger logger;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        processAssetRefUpdate(dataReferenceUpdate);
    }

    private void processAssetRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        try {
            workorderService.processAssetRefUpdate(dataReferenceUpdate);
        } catch(IOException e) {
            logger.error("An error occurred while processing the updated or deleted {}: {}",
                    EReferences.ASSET_REF.toString(), e.getMessage());
        }
    }

}
