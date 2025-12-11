package logicole.gateway.services.asset.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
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
public class AssetFacilitySubsystemSyncProcessor implements ISyncProcessor {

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
            FacilitySubsystemRef facilitySubsystem = jsonUtil.deserialize(dataReferenceUpdate.getObject(), FacilitySubsystemRef.class);
    
            assetClassificationService.updateFacilitySubsystemRefInNomenclatures(facilitySubsystem);
    
            List<MaintenanceProcedure> procedures = assetMaintenanceProcedureService.getProceduresForFacilitySubsystem(facilitySubsystem.id);
            syncUtil.logQueryResults(
                    procedures.size(), "MaintenanceProcedure", EReferences.FACILITY_SUBSYSTEM.toString(), facilitySubsystem.id);
            for (MaintenanceProcedure procedure : procedures) {
                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    logger.info("Removing {} {} from MaintenanceProcedure {}",
                            EReferences.FACILITY_SUBSYSTEM.toString(), facilitySubsystem.id, procedure.getId());
                    deleteFacilitySubsystemRef(procedure);
                } else {
                    logger.info(
                            "Updating FacilitySubsystem {} from MaintenanceProcedure {}", procedure.getId(), facilitySubsystem.id);
                    updateFacilitySubsystemRef(procedure, facilitySubsystem);
                }
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Facility Subsystem: " + e.getMessage());
        }
    }

    private void deleteFacilitySubsystemRef(MaintenanceProcedure procedure) {
        procedure.facilitySubsystemRef = null;
        assetMaintenanceProcedureService.saveFacilitySubsystemRef(procedure.getId(), procedure.facilitySubsystemRef);
    }

    private void updateFacilitySubsystemRef(MaintenanceProcedure procedure, FacilitySubsystemRef facilitySubsystem) {
        FacilitySubsystemRef ref = procedure.facilitySubsystemRef;
        if (facilitySubsystem.hashCode() != ref.hashCode()) {
            procedure.facilitySubsystemRef = facilitySubsystem;
            assetMaintenanceProcedureService.saveFacilitySubsystemRef(procedure.getId(), procedure.facilitySubsystemRef);
        }
    }

}
