package logicole.gateway.services.abi.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.abi.AbiCatalogService;
import logicole.gateway.services.abi.AbiDeltaService;
import logicole.gateway.services.abi.AbiStagingService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.Objects;

@ApplicationScoped
public class AbiCriticalItemCategorySyncProcessor implements ISyncProcessor {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private ILogger logger;
    @Inject
    private AbiCatalogService abiCatalogService;
    @Inject
    private AbiDeltaService abiDeltaService;
    @Inject
    private AbiStagingService abiStagingService;


    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        CriticalItemCategoryRef ref = null;
        try {
            ref = jsonUtil.deserialize(dataReferenceUpdate.getObject(), CriticalItemCategoryRef.class);
        } catch (IOException e) {
            logger.error("Could not deserialize CriticalItemCategoryRef in AbiCriticalItemCategorySyncProcessor", e);
            return;
        }

        ref = Objects.requireNonNull(ref, "CriticalItemCategoryRef was null");

        if (dataReferenceUpdate.getEntityDeleted()) {
            logger.info("Ignoring delete of  {} {} from Abi", EReferences.CRITICAL_ITEM_CATEGORY.toString(), ref.id);
        } else {
            logger.info("Updating Abi from CriticalItemCategory {}", ref.getId());
            abiCatalogService.updateCriticalItemCategoryRefs(ref);
            abiDeltaService.updateCriticalItemCategoryRefs(ref);
            abiStagingService.updateCriticalItemCategoryRefs(ref);
        }
    }
}
