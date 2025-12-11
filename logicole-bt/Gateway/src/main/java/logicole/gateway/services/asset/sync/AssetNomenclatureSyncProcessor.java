package logicole.gateway.services.asset.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedure;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.asset.AssetClassificationService;
import logicole.gateway.services.asset.AssetGroupService;
import logicole.gateway.services.asset.AssetMaintenanceProcedureService;
import logicole.gateway.services.asset.AssetService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.List;

@ApplicationScoped
public class AssetNomenclatureSyncProcessor implements ISyncProcessor {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private AssetMaintenanceProcedureService assetMaintenanceProcedureService;
    @Inject
    private AssetService assetService;
    @Inject
    private AssetClassificationService assetClassificationService;
    @Inject
    private AssetGroupService assetGroupService;
    @Inject
    private ILogger logger;
    @Inject
    private SyncUtil syncUtil;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {
            NomenclatureRef nomenclatureRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), NomenclatureRef.class);
            List<MaintenanceProcedure> procedures = assetMaintenanceProcedureService.getProceduresForNomenclature(nomenclatureRef.id);
            syncUtil.logQueryResults(
                    procedures.size(), "MaintenanceProcedure", EReferences.ASSET_NOMENCLATURE.toString(), nomenclatureRef.id);

            for (MaintenanceProcedure procedure : procedures) {
                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    logger.info("Removing {} {} from MaintenanceProcedure {}",
                            EReferences.ASSET_NOMENCLATURE.toString(), nomenclatureRef.id, procedure.getId());
                    deleteNomenclatureRef(procedure);
                } else {
                    logger.info(
                            "Updating Nomenclature {} from MaintenanceProcedure {}", procedure.getId(), nomenclatureRef.id);
                    updateNomenclatureRef(procedure, nomenclatureRef);
                }
            }

            assetService.updateNomenclatureRefsInAssets(nomenclatureRef);
            assetGroupService.updateNomenclatureRefInAssetGroups(nomenclatureRef);
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Nomenclature: " + e.getMessage());
        }
    }

    private void deleteNomenclatureRef(MaintenanceProcedure procedure) {
        procedure.nomenclatureRef = null;
        assetMaintenanceProcedureService.saveNomenclatureRef(procedure.getId(), procedure.nomenclatureRef);
    }

    private void updateNomenclatureRef(MaintenanceProcedure procedure, NomenclatureRef nomenclatureRef) {
        NomenclatureRef ref = procedure.nomenclatureRef;
        if (nomenclatureRef.hashCode() != ref.hashCode()) {
            procedure.nomenclatureRef = nomenclatureRef;
            assetMaintenanceProcedureService.saveNomenclatureRef(procedure.getId(), procedure.nomenclatureRef);
        }
    }
    
}
