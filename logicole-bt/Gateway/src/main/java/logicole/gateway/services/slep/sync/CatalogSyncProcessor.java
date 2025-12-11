package logicole.gateway.services.slep.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.slep.SlepCatalogRef;
import logicole.common.datamodels.slep.SlepLotNumber;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.slep.SlepService;

import java.io.IOException;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class CatalogSyncProcessor implements ISyncProcessor {

    @Inject
    private JSONUtil jsonUtil;
    
    @Inject
    private SlepService slepService;
    
    @Inject
    private ILogger logger;
    
    @Inject
    private SyncUtil syncUtil;
    
    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        try {
            SlepCatalogRef catalogRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), SlepCatalogRef.class);
            List<SlepLotNumber> lotNumbers = slepService.getLotNumbersWithCatalog(catalogRef.id);
            
            syncUtil.logQueryResults(lotNumbers.size(), "SlepLotNumber", "SlepCatalogRef", catalogRef.id);
            
            if (dataReferenceUpdate.getEntityDeleted()) {
                logger.warn("Found entityDeleted = true for Slep Catalog id {}, stopping processing here.", catalogRef.id);
            
            } else {
                for (SlepLotNumber lot : lotNumbers) {
                    lot.slepCatalogRef = catalogRef;
                    
                    logger.info("Updating Lot Number {} with Catalog {}", lot.getId(), catalogRef.id);
                    slepService.updateLotNumberCatalogRef(lot);
                }
            }
        } catch(IOException e) {
            logger.error( "An error occurred while processing the update Catalog: " + e.getMessage() );
        }
    }
}
