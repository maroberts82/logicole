package logicole.gateway.services.communications.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.communications.EntityGlobalLocatorNumberService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class CommunicationsSellerSyncProcessor implements ISyncProcessor {

    @Inject
    private EntityGlobalLocatorNumberService entityGlobalLocationNumberService;

    @Inject
    private JSONUtil jsonUtil;

    @Inject
    private ILogger logger;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {
            SellerRef sellerRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), SellerRef.class);
            entityGlobalLocationNumberService.updateEntityGlobalLocationNumberSellerRef(sellerRef);
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted SellerRef: " + e.getMessage());
        }
    }
}
