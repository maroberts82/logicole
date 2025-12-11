package logicole.servers.inventory.business;

import logicole.common.datamodels.inventory.*;
import logicole.common.servers.business.BaseManager;
import logicole.servers.inventory.dao.InventoryRecordDao;
import logicole.servers.inventory.dao.PutAwayDao;

import java.util.Date;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;


@ApplicationScoped
public class PutAwayManager extends BaseManager {
    @Inject
    private InventoryRecordDao inventoryRecordDao;
    @Inject
    private RecordManager recordManager;
    @Inject
    private PutAwayDao putAwayDao;
    @Inject
    private StorageManager storageManager;

    public PutAway createPutaway(PutAway putAway) {

        String enterpriseProductIdentifier = putAway.enterpriseProductIdentifier;
        String currentNodeId = putAway.buyerRef.currentNodeRef.id;

        // TODO:
        // 1) get the Inventory Record for the currentNode and Product.
        InventoryRecord inventoryRecord = recordManager.getRecordByInvOwnerAndEnterpriseProductId(currentNodeId, enterpriseProductIdentifier);

        Integer returnQty = recordManager.updateQueuedForPutQty(inventoryRecord.getId(), putAway.queuedForPutQty);

        putAway.inventoryOwnerId = inventoryRecord.inventorySystemRef.id;
        putAway.inventoryRecordId = inventoryRecord.getId();
        putAway.createdBy = getCurrentUser().fullName;
        putAway.createdDate = new Date();

        return putAwayDao.save(putAway);
    }

    public List<PutAway> getPutAwayRequestbyInventoryOwner(String InventoryOwnerId){
        return  putAwayDao.getPutAwayRequestbyInventoryOwner(InventoryOwnerId);

    }
}
