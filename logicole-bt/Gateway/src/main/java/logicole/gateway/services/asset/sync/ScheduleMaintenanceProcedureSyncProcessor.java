package logicole.gateway.services.asset.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedureRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.asset.AssetScheduleService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.List;

@ApplicationScoped
public class ScheduleMaintenanceProcedureSyncProcessor implements ISyncProcessor {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private AssetScheduleService assetScheduleService;
    @Inject
    private ILogger logger;
    @Inject
    private SyncUtil syncUtil;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {
            MaintenanceProcedureRef newMaintProcRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), MaintenanceProcedureRef.class);
            List<String> scheduleIds = assetScheduleService.getScheduleIdsByMaintenanceProcedureId(newMaintProcRef.id);
            syncUtil.logQueryResults(
                    scheduleIds.size(), "Schedule", EReferences.ASSET_MAINTENANCE_PROCEDURE_REF.toString(), newMaintProcRef.id);

            if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                logger.info("NOT removing {} {} from any Schedule documents.", EReferences.ASSET_MAINTENANCE_PROCEDURE_REF.toString(), newMaintProcRef.id);
            } else {
                for (String scheduleId : scheduleIds) {
                    assetScheduleService.updateMaintenanceProcedureRef(scheduleId, newMaintProcRef);
                }
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated MaintenanceProcedureRef: " + e.getMessage());
        }
    }

}
