package logicole.gateway.services.asset.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedure;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.asset.AssetClassificationService;
import logicole.gateway.services.asset.AssetMaintenanceProcedureService;
import logicole.gateway.services.asset.AssetService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.List;

@ApplicationScoped
public class AssetAssemblyCategorySyncProcessor implements ISyncProcessor {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private AssetService assetService;
    @Inject
    private AssetClassificationService assetClassificationService;
    @Inject
    private AssetMaintenanceProcedureService assetMaintenanceProcedureService;
    @Inject
    private ILogger logger;
    @Inject
    private SyncUtil syncUtil;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {
            AssemblyCategoryRef assemblyCategoryRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), AssemblyCategoryRef.class);
            assetClassificationService.updateAssemblyCategoryRefsInNomenclatures(assemblyCategoryRef);
            assetService.updateAssemblyCategoryRefsInAssets(assemblyCategoryRef);
            List<MaintenanceProcedure> procedures = assetMaintenanceProcedureService.getProceduresForAssemblyCategory(assemblyCategoryRef.id);
            syncUtil.logQueryResults(
                    procedures.size(), "MaintenanceProcedure", EReferences.ASSEMBLY_CATEGORY.toString(), assemblyCategoryRef.id);

            for (MaintenanceProcedure procedure : procedures) {
                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    logger.info("Removing {} {} from MaintenanceProcedure {}",
                            EReferences.ASSEMBLY_CATEGORY.toString(), assemblyCategoryRef.id, procedure.getId());
                    deleteAssemblyCategoryRef(procedure);
                } else {
                    logger.info(
                            "Updating AssemblyCategory {} in MaintenanceProcedure {}", assemblyCategoryRef.id, procedure.getId());
                    updateAssemblyCategoryRef(procedure, assemblyCategoryRef);
                }
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Assembly Category: " + e.getMessage());
        }
    }

    private void deleteAssemblyCategoryRef(MaintenanceProcedure procedure) {
        procedure.assemblyCategoryRef = null;
        assetMaintenanceProcedureService.saveAssemblyCategoryRef(procedure.getId(), procedure.assemblyCategoryRef);
    }

    private void updateAssemblyCategoryRef(MaintenanceProcedure procedure, AssemblyCategoryRef assemblyCategoryRef) {
        AssemblyCategoryRef procedureRef = procedure.assemblyCategoryRef;
        if (assemblyCategoryRef.hashCode() != procedureRef.hashCode()) {
            procedure.assemblyCategoryRef = assemblyCategoryRef;
            assetMaintenanceProcedureService.saveAssemblyCategoryRef(procedure.getId(), procedure.assemblyCategoryRef);
        }
    }

}
