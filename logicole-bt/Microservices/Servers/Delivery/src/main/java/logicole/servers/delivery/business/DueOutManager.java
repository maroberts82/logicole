package logicole.servers.delivery.business;

import logicole.common.datamodels.delivery.DueOut;
import logicole.common.datamodels.delivery.DueOutBusinessEvent;
import logicole.common.datamodels.inventory.ReplenishmentRecordDTO;
import logicole.common.datamodels.sale.fulfillment.Fulfillment;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.businessevent.BusinessEventProcessor;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.general.EMicroservice;
import logicole.servers.delivery.dao.BaseDeliveryDao;
import logicole.servers.delivery.dao.DueOutDao;
import logicole.common.datamodels.receipt.DueIn;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@ApplicationScoped

public class DueOutManager extends BaseManager {
    @Inject
    private DueOutDao dueOutDao;

    @Inject
    private BusinessEventProcessor businessEventProcessor;

    @PostConstruct
    public void setBaseDao () {
        baseMongoDao = dueOutDao;
        setDatabaseProperties(BaseDeliveryDao.DBNAME);
    }

    public List<DueOut> createFulfillmentDueOut(List<Fulfillment> fulfillmentList) {

        // Do not create dueout IOU transaction for Fulfillment dueouts.
        // This dueout is used only in fulfillment and delted in confirm picklist.

        List<DueOut> dueOuts = new ArrayList<>();
        //add Order validation call here
        for (Fulfillment fulfillment : fulfillmentList) {
            DueOut dueOut = new DueOut();
            dueOut.fulfillmentRef = fulfillment.getRef();
            dueOut.dueOutQuantity = fulfillment.quantity;
            dueOut.enterpriseProductIdentifier = fulfillment.enterpriseProductIdentifier;
            dueOut.sellerRef = fulfillment.sellerRef;
            dueOut.buyerRef = fulfillment.buyerRef;
            dueOut.inventorySystemId = fulfillment.inventoryOwnerId;
            dueOut.packageUnit = fulfillment.packageUnit;
            dueOut.unitPrice = fulfillment.unitPrice;
            dueOut.updatedDate = new Date();
            dueOut.updatedBy = requestData.getCurrentUserRef().fullName;
            dueOut.productDescription = fulfillment.productDescription;
            dueOut.queuedForPickQuantity = 0;
            dueOut.queuedForDeliveryQuantity = 0;
            dueOut.backOrderQuantity = 0;
            dueOut.passThroughIndicator = fulfillment.isManageFulfillment ? "N" : "Y";
            dueOut.priorityCodeRef = fulfillment.priorityCodeRef;
            dueOut.documentNumber = fulfillment.documentNumber;

            DueOut dueOut1 = dueOutDao.insert(dueOut);
            if (dueOut1 != null)
                dueOuts.add(dueOut1);
        }
        return dueOuts;
    }

    public List<DueOut> getDueOutList(String inventorySystemId, String organizationId) {
        return dueOutDao.getDueOutList(inventorySystemId, organizationId);
    }

    public DueOut updateQueuedForPickQuantity(String dueOutId, Integer quantity, Integer backQty) {
        DueOut DueOut = dueOutDao.findById(dueOutId);

        quantity = quantity < 0 ? 0 : quantity;
        Integer queuedForPickQty = DueOut.queuedForPickQuantity == null ? quantity : DueOut.queuedForPickQuantity + quantity;
        Integer dueOutQuantity = (DueOut.dueOutQuantity == null || DueOut.dueOutQuantity < 0) ? 0 - quantity : DueOut.dueOutQuantity - quantity;

        //This one is a little different because the user will be changing the backorder qty on the screen
        //We don't need to add it to itself.
        Integer backOrderQty = (DueOut.backOrderQuantity == null || DueOut.backOrderQuantity < 0) ? 0 : backQty;

        DueOut.queuedForPickQuantity = queuedForPickQty;
        DueOut.dueOutQuantity = dueOutQuantity;
        DueOut.backOrderQuantity = backOrderQty;
        dueOutDao.update(DueOut);
        DueOut  backOrderedDueout = getDueOutByDocumentNumber(DueOut.documentNumber, "Y");
        //This updates backorder dueout qty.
        if (backOrderedDueout != null && !Objects.isNull(backOrderedDueout) ) {
            backOrderedDueout.dueOutQuantity -=  quantity;
            dueOutDao.update(backOrderedDueout);
        }
        return dueOutDao.findById(dueOutId);
    }

    public DueOut updatePartialConfirmedQueuedForPickQuantity(String dueOutId, Integer quantity, Boolean discrepancy) {
        DueOut dueOut = dueOutDao.findById(dueOutId);
        dueOut.queuedForPickQuantity = discrepancy ? 0 : quantity;
        if (discrepancy) {
            dueOut.backOrderQuantity = quantity;
            dueOut.dueOutQuantity = quantity;
        }
        dueOutDao.update(dueOut);
        return dueOutDao.findById(dueOutId);
    }

    public DueOut getDueOutById(String dueOutId) {
        return dueOutDao.findById(dueOutId);
    }

    public void deleteDueOutById(String dueOutId) {
        dueOutDao.deleteById(dueOutId);
    }

    public List<DueOut> getDueOutListByProductId(String productIdentifier, String currentOrgId) {
        List<? extends DueOut> dueOutList = dueOutDao.getDueOutListByProductId(productIdentifier, currentOrgId);
        return (List<DueOut>) dueOutList;
    }

    public List<DueOut> getDueOutBackOrderListByEnterpriseProductIdentifier(String enterpriseProductIdentifier, String inventorySystemId) {
        return dueOutDao.getDueOutBackOrderListByEnterpriseProductIdentifier(enterpriseProductIdentifier, inventorySystemId);
    }

    public List<DueOut> getDueOutListByOrgId(String orgId) {
        return dueOutDao.getDueOutListByOrgId(orgId);

    }

    public Integer getSumBackOrderQuantityByProduct(String productIdentifier, String organizationId) {
        List<? extends DueOut> dueOutList = dueOutDao.getSumBackOrderQuantityByProduct(productIdentifier, organizationId);

        Integer quantitySum;
        if (dueOutList == null || !dueOutList.isEmpty()) {
            quantitySum = 0;
        } else {
            quantitySum = dueOutList.stream().mapToInt(orderItem -> (orderItem).backOrderQuantity).sum();
        }
        return quantitySum;

    }

    public List<DueOut> getPassThroughDueOutList(String organizationId) {
        return dueOutDao.getPassThroughDueOuts(organizationId);
    }

    public DueOut updateQueuedForDeliveryQuantity(String dueOutId, Integer quantity, Integer inPickQuantity) {
        DueOut dueOut = dueOutDao.findById(dueOutId);
        if (quantity <= 0)
            return dueOut;

        dueOut.queuedForDeliveryQuantity = dueOut.queuedForDeliveryQuantity == null ? quantity : dueOut.queuedForDeliveryQuantity + quantity;
        dueOut.queuedForPickQuantity -= quantity < inPickQuantity ? dueOut.queuedForPickQuantity : quantity;

        dueOut.queuedForPickQuantity = ( dueOut.queuedForPickQuantity < 0) ? 0 :  dueOut.queuedForPickQuantity;

        if (quantity < inPickQuantity) {
            dueOut.backOrderQuantity = (dueOut.backOrderQuantity == null || dueOut.backOrderQuantity < 0) ? 0 : dueOut.backOrderQuantity + inPickQuantity - quantity;
            dueOut.dueOutQuantity = dueOut.backOrderQuantity;
        } else {
            if(dueOut.dueOutQuantity > 0) {
                dueOut.dueOutQuantity -= quantity;
            }
        }
        dueOutDao.update(dueOut);
        return dueOutDao.findById(dueOutId);
    }

/*    public List<DueOut> getBackOrderedDueOutListByInventorySystem(String enterpriseProductIdentifier, String inventorySystemId) {
        return dueOutDao.getBackOrderedDueOutListByInventorySystem(enterpriseProductIdentifier, inventorySystemId);
    }*/

    public List<DueOut> getDueOutByEnterpriseProductIdentifierAndSystem(String enterpriseProductIdentifier, String inventorySystemId) {
        return dueOutDao.getDueOutByEnterpriseProductIdentifierAndSystem(enterpriseProductIdentifier, inventorySystemId);
    }

    public List<DueOut> getDueOutByEnterpriseProductIdentifierAndSystemAndLocation(String enterpriseProductIdentifier, String inventorySystemId,
                                                                                   String itemLocationIdentifier, String storageLocationId) {
        return dueOutDao.getDueOutByEnterpriseProductIdentifierAndSystemAndLocation(enterpriseProductIdentifier, inventorySystemId, itemLocationIdentifier, storageLocationId);
    }

    public DueOut createDueOut(ReplenishmentRecordDTO replenishmentRecordDTO) {
        return businessEventProcessor.handleEvent(this, businessEventHistory -> {
            businessEventHistory.microservice = EMicroservice.Delivery;
            businessEventHistory.businessEventType = EBusinessEventType.NEW_DUEOUT;

            DueOut dueOut = new DueOut();
            dueOut.buyerRef = replenishmentRecordDTO.buyerRef;
            dueOut.sellerRef = replenishmentRecordDTO.sellerRef;
            dueOut.enterpriseProductIdentifier = replenishmentRecordDTO.enterpriseProductIdentifier;
            dueOut.inventorySystemId = replenishmentRecordDTO.inventorySystemRef.getId();
            dueOut.packageUnit = replenishmentRecordDTO.packaging;
            dueOut.unitOfPackaging = replenishmentRecordDTO.unitOfPackaging;
            dueOut.unitPrice = replenishmentRecordDTO.unitPrice;
            dueOut.dueOutQuantity = replenishmentRecordDTO.replenishmentQuantity;
            dueOut.locationRef = replenishmentRecordDTO.locationRef;
            dueOut.itemLocationIdentifier = replenishmentRecordDTO.itemLocationIdentifier;
            dueOut.productDescription = replenishmentRecordDTO.itemDescription;
            dueOut.backOrderQuantity = 0;
            dueOut.queuedForDeliveryQuantity = 0;
            dueOut.queuedForPickQuantity = 0;
            dueOut.updatedDate = new Date();
            dueOut.updatedBy = requestData.getCurrentUserRef().fullName;
            dueOut.documentNumber = replenishmentRecordDTO.documentNumber;
            dueOut.backOrderIndicator = replenishmentRecordDTO.backOrderIndicator;
            dueOut.customerDueinRef = replenishmentRecordDTO.customerDueinRef;

            DueOut relatedDueOut = getDueOutByDocumentNumber(replenishmentRecordDTO.documentNumber, "NO");
            if (null != relatedDueOut) {
                dueOut.priorityCodeRef = relatedDueOut.priorityCodeRef;
            }

            DueOut dueOutEvent = updateBusinessEvent(dueOut, businessEventHistory, "DueOut Created");
            return dueOutDao.insert(dueOutEvent);
        });
    }

    private DueOut updateBusinessEvent(DueOut dueOut, BusinessEventHistory businessEvent, String action) {
        DueOutBusinessEvent dueOutBusinessEvent = new DueOutBusinessEvent();
        dueOutBusinessEvent.dueOut = dueOut;
        dueOutBusinessEvent.action = action;
        businessEvent.dueOutBusinessEvent = dueOutBusinessEvent;

        return dueOut;
    }

    public DueOut getDueOutByDocumentNumber(String documentNumber, String backOrderInd) {
        return dueOutDao.getDueOutByDocumentNumber(documentNumber, backOrderInd);
    }

    public DueOut updateDueoutQuantity(String dueOutId, Integer quantity) {
        DueOut dueOut = dueOutDao.findById(dueOutId);
        dueOut.dueOutQuantity += quantity;
        dueOutDao.update(dueOut);
        return dueOut;
    }

    public List<DueOut> getDueOutListByDueInId( String id)  {
        return dueOutDao.getDueOutListByDueInId(id);
    }

    public Integer getSumDueOutQtyByDueinId(String id) {
        List<? extends DueOut> dueOutList = dueOutDao.getDueOutListByDueInId(id);

        Integer quantitySum;
        if (dueOutList == null || dueOutList.isEmpty()) {
            quantitySum = 0;
        } else {
            quantitySum = dueOutList.stream().mapToInt(orderItem -> (orderItem).dueOutQuantity).sum();
        }
        return quantitySum;
    }

    public DueOut updateDueInRefByDueOutId(String dueOutId, DueIn dueIn) {
        DueOut dueOut = dueOutDao.findById(dueOutId);
        dueOut.dueinRef = dueIn.getRef();
        dueOutDao.update(dueOut);
        return dueOut;
    }
}
