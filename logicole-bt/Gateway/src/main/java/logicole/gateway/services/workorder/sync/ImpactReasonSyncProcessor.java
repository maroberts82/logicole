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
public class ImpactReasonSyncProcessor implements ISyncProcessor {

    @Inject
    private WorkOrderService workorderService;
    @Inject
    private ILogger logger;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        processWorkOrderImpactReasonUpdate(dataReferenceUpdate);
    }

    private void processWorkOrderImpactReasonUpdate(DataReferenceUpdate dataReferenceUpdate) {
        try {
            workorderService.processImpactReasonRefUpdate(dataReferenceUpdate);
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted {}: {}",
                EReferences.WORK_ORDER_IMPACT_REASON_REF.toString(), e.getMessage());
        }
    }
}

