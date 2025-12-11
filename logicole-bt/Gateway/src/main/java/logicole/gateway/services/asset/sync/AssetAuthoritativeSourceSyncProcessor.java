package logicole.gateway.services.asset.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedure;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.system.AuthoritativeSourceRef;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.asset.AssetMaintenanceProcedureService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.List;

@ApplicationScoped
public class AssetAuthoritativeSourceSyncProcessor implements ISyncProcessor {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private AssetMaintenanceProcedureService assetMaintenanceProcedureService;
    @Inject
    private ILogger logger;
    @Inject
    private SyncUtil syncUtil;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {
            AuthoritativeSourceRef authoritativeSourceRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), AuthoritativeSourceRef.class);
            List<MaintenanceProcedure> procedures = assetMaintenanceProcedureService.getProceduresByAuthoritativeSourceId(authoritativeSourceRef.id);
            syncUtil.logQueryResults(procedures.size(), "MaintenanceProcedure",
                    EReferences.AUTHORITATIVE_SOURCE_REF.toString(), authoritativeSourceRef.id);

            for (MaintenanceProcedure procedure : procedures) {
                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    // NOTE: EXTREMELY unlikely we should ever delete an AuthoritativeSource record.
                    logger.info("Removing {} {} from MaintenanceProcedure {}, setting managedBy to null.",
                            EReferences.AUTHORITATIVE_SOURCE_REF.toString(), authoritativeSourceRef.id, procedure.getId());
                    removeAuthoritativeSourceRef(procedure);
                } else {
                    logger.info(
                            "Updating authoritativeSourceRef {} in MaintenanceProcedure {}", procedure.getId(), authoritativeSourceRef.id);
                    updateAuthoritativeSourceRef(procedure, authoritativeSourceRef);
                }
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted AuthoritativeSourceRef: " + e.getMessage());
        }
    }

    private void removeAuthoritativeSourceRef(MaintenanceProcedure procedure) {
        procedure.authoritativeSourceRef = null;
        assetMaintenanceProcedureService.saveAuthoritativeSourceRef(procedure.getId(), procedure.authoritativeSourceRef);
    }

    private void updateAuthoritativeSourceRef(MaintenanceProcedure procedure, AuthoritativeSourceRef authoritativeSourceRef) {
        AuthoritativeSourceRef existingAuthoritativeSourceRef = procedure.authoritativeSourceRef;
        if (authoritativeSourceRef.hashCode() != existingAuthoritativeSourceRef.hashCode()) {
            procedure.authoritativeSourceRef = authoritativeSourceRef;
            assetMaintenanceProcedureService.saveAuthoritativeSourceRef(procedure.getId(), procedure.authoritativeSourceRef);
        }
    }

}
