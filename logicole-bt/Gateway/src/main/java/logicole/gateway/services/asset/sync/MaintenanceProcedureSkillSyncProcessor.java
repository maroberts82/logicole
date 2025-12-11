package logicole.gateway.services.asset.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedure;
import logicole.common.datamodels.asset.businesscontact.SkillRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.asset.AssetMaintenanceProcedureService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.List;

@ApplicationScoped
public class MaintenanceProcedureSkillSyncProcessor implements ISyncProcessor {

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
            SkillRef skillRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), SkillRef.class);
            List<MaintenanceProcedure> procedures = assetMaintenanceProcedureService.getProceduresForSkill(skillRef.id);
            syncUtil.logQueryResults(
                    procedures.size(), "MaintenanceProcedure", EReferences.SKILL.toString(), skillRef.id);

            for (MaintenanceProcedure procedure : procedures) {
                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    logger.info("Removing {} {} from MaintenanceProcedure {}",
                            EReferences.SPECIALTY.toString(), skillRef.id, procedure.getId());
                    deleteSkillRef(procedure);
                } else {
                    logger.info(
                            "Updating Specialty {} from MaintenanceProcedure {}", procedure.getId(), skillRef.id);
                    updateSkillRef(procedure, skillRef);
                }
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Assembly Category: " + e.getMessage());
        }
    }

    private void deleteSkillRef(MaintenanceProcedure procedure) {
        procedure.skillRef = null;
        assetMaintenanceProcedureService.saveSkillRef(procedure.getId(), procedure.skillRef);
    }

    private void updateSkillRef(MaintenanceProcedure procedure, SkillRef skillRef) {
        SkillRef ref = procedure.skillRef;
        if (skillRef.hashCode() != ref.hashCode()) {
            procedure.skillRef = skillRef;
            assetMaintenanceProcedureService.saveSkillRef(procedure.getId(), procedure.skillRef);
        }
    }

}
