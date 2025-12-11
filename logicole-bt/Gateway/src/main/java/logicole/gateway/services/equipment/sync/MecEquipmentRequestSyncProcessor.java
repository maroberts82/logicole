package logicole.gateway.services.equipment.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.asset.minimumessentialcharacteristics.MinimumEssentialCharacteristicsRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.equipment.EquipmentRequestService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class MecEquipmentRequestSyncProcessor implements ISyncProcessor {
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private EquipmentRequestService equipmentRequestService;
    @Inject
    private ILogger logger;
    
    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {
            MinimumEssentialCharacteristicsRef mecRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), MinimumEssentialCharacteristicsRef.class);
            if (dataReferenceUpdate.getEntityDeleted().equals(true)) {
                logger.info("Removing {} {} from all EquipmentRequest documents.", EReferences.MEC.toString(), mecRef.id);
                equipmentRequestService.removeMecRefFromEquipmentRequests(mecRef);
            } else {
                logger.info("Updating {} {} in all EquipmentRequest documents.", EReferences.MEC.toString(), mecRef.id);
                equipmentRequestService.updateMecRefInEquipmentRequests(mecRef);
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted MinimumEssentialCharacteristicsRef: " + e.getMessage());
        }
    }
    
}
