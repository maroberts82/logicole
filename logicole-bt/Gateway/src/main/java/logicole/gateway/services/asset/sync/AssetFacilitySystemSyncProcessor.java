package logicole.gateway.services.asset.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedure;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.asset.AssetClassificationService;
import logicole.gateway.services.asset.AssetMaintenanceProcedureService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.List;

@ApplicationScoped
public class AssetFacilitySystemSyncProcessor implements ISyncProcessor {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private AssetMaintenanceProcedureService assetMaintenanceProcedureService;
    @Inject
    private AssetClassificationService assetClassificationService;
    @Inject
    private ILogger logger;
    @Inject
    private SyncUtil syncUtil;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {
            FacilitySystemRef facilitySystemRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), FacilitySystemRef.class);
    
            assetClassificationService.updateFacilitySystemRefInNomenclature(facilitySystemRef);
    
            List<MaintenanceProcedure> procedures = assetMaintenanceProcedureService.getProceduresForFacilitySystem(facilitySystemRef.id);
            syncUtil.logQueryResults(
                    procedures.size(), "MaintenanceProcedure", EReferences.FACILITY_SYSTEM.toString(), facilitySystemRef.id);
            for (MaintenanceProcedure procedure : procedures) {
                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    logger.info("Removing {} {} from MaintenanceProcedure {}",
                            EReferences.FACILITY_SYSTEM.toString(), facilitySystemRef.id, procedure.getId());
                    deleteMaintenanceProcedureFacilitySystemRef(procedure);
                } else {
                    logger.info(
                            "Updating FacilitySystem {} from MaintenanceProcedure {}", procedure.getId(), facilitySystemRef.id);
                    updateMaintenanceProcedureFacilitySystemRef(procedure, facilitySystemRef);
                }
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Facility System: " + e.getMessage());
        }
    }

    private void deleteMaintenanceProcedureFacilitySystemRef(MaintenanceProcedure procedure) {
        procedure.facilitySystemRef = null;
        assetMaintenanceProcedureService.saveFacilitySystemRef(procedure.getId(), procedure.facilitySystemRef);
    }

    private void updateMaintenanceProcedureFacilitySystemRef(MaintenanceProcedure procedure, FacilitySystemRef facilitySystemRef) {
        FacilitySystemRef ref = procedure.facilitySystemRef;
        if (facilitySystemRef.hashCode() != ref.hashCode()) {
            procedure.facilitySystemRef = facilitySystemRef;
            assetMaintenanceProcedureService.saveFacilitySystemRef(procedure.getId(), procedure.facilitySystemRef);
        }
    }

}
