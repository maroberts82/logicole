package logicole.gateway.services.equipment.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.abi.ABiCatalogRecordRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.equipment.EquipmentRecordService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class EquipmentRecordAbiCatalogSyncProcessor implements ISyncProcessor {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private EquipmentRecordService equipmentRecordService;
    @Inject
    private ILogger logger;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {

        try {
            ABiCatalogRecordRef aBiCatalogRecordRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), ABiCatalogRecordRef.class);
            if (dataReferenceUpdate.getEntityDeleted()) {
                logger.info("Ignoring delete of  {} {} from Abi", EReferences.ABI_CATALOG_RECORD.toString(), aBiCatalogRecordRef.id);
            } else {
                equipmentRecordService.updateAbiCatalogRefs(aBiCatalogRecordRef);
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted AbiCatalogRecord: " + e.getMessage());
        }
    }
}
