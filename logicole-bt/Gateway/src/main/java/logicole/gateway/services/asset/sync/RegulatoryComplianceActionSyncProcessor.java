package logicole.gateway.services.asset.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.general.logging.ILogger;
import logicole.gateway.services.asset.AssetMaintenanceProcedureService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class RegulatoryComplianceActionSyncProcessor implements ISyncProcessor {

    @Inject
    private AssetMaintenanceProcedureService assetMaintenanceProcedureService;
    @Inject
    private ILogger logger;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        processMaintenanceProcedureUpdates(dataReferenceUpdate);
    }

    private void processMaintenanceProcedureUpdates(DataReferenceUpdate dataReferenceUpdate) {
        try {
            assetMaintenanceProcedureService.processRegulatoryComplianceActionRefUpdate(dataReferenceUpdate);
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated Regulatory Compliance Action Refs: " + e.getMessage());
        }
    }
}
