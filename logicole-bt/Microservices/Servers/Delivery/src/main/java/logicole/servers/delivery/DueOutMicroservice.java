package logicole.servers.delivery;

import logicole.apis.delivery.IDueOutMicroserviceApi;
import logicole.common.datamodels.delivery.DueOut;
import logicole.common.datamodels.inventory.ReplenishmentRecordDTO;
import logicole.common.datamodels.receipt.DueIn;
import logicole.common.datamodels.sale.fulfillment.Fulfillment;
import logicole.common.servers.servers.Microservice;
import logicole.servers.delivery.business.DueOutManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class DueOutMicroservice extends Microservice implements IDueOutMicroserviceApi {

    @Inject
    private DueOutManager dueOutManager;

    public DueOutMicroservice() {
        super("Delivery DueOut");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = dueOutManager;
    }

    @Override
    public List<DueOut> createFulfillmentDueOut(List<Fulfillment> fulfillmentList) {
        return dueOutManager.createFulfillmentDueOut(fulfillmentList);
    }

    @Override
    public List<DueOut> getDueOutList(String inventorySystemId, String organizationId) {
        return dueOutManager.getDueOutList(inventorySystemId, organizationId);
    }

    @Override
    public List<DueOut> getDueOutListByProductId(String productIdentifier, String currentOrgId) {
        return dueOutManager.getDueOutListByProductId(productIdentifier, currentOrgId);
    }

    @Override
    public List<DueOut> getDueOutBackOrderListByEnterpriseProductIdentifier(String enterpriseProductIdentifier, String inventorySystemId) {
        return dueOutManager.getDueOutBackOrderListByEnterpriseProductIdentifier(enterpriseProductIdentifier, inventorySystemId);
    }

    @Override
    public DueOut updateQueuedForPickQuantity(String dueOutId, Integer quantity, Integer backOrderqty) {
        return dueOutManager.updateQueuedForPickQuantity(dueOutId, quantity, backOrderqty);
    }

    @Override
    public DueOut updatePartialConfirmedQueuedForPickQuantity(String dueOutId, Integer queuedForPickQuantity, Boolean discrepancy) {
        return dueOutManager.updatePartialConfirmedQueuedForPickQuantity(dueOutId, queuedForPickQuantity, discrepancy);
    }

    @Override
    public DueOut getDueOutById(String dueOutId) {
        return dueOutManager.getDueOutById(dueOutId);
    }

    @Override
    public void deleteDueOutById(String dueOutId) {
        dueOutManager.deleteDueOutById(dueOutId);
    }

    @Override
    public List<DueOut> getDueOutListByOrgId(String orgId) {
        return dueOutManager.getDueOutListByOrgId(orgId);
    }

    @Override
    public Integer getSumBackOrderQuantityByProduct(String productIdentifier, String organizationId) {
        return dueOutManager.getSumBackOrderQuantityByProduct(productIdentifier, organizationId);
    }

    @Override
    public DueOut updateQueuedForDeliveryQuantity(String dueOutId, Integer quantity, Integer inPickQuantity) {
        return dueOutManager.updateQueuedForDeliveryQuantity(dueOutId, quantity, inPickQuantity);
    }

    @Override
    public List<DueOut> getPassThroughDueOutList(String organizationId) {
        return dueOutManager.getPassThroughDueOutList(organizationId);
    }

    @Override
    public List<DueOut> getDueOutBackOrderListByOrgId(String organizationId) {
        return dueOutManager.getPassThroughDueOutList(organizationId);
    }

/*    @Override
    public List<DueOut> getBackOrderedDueOutListByInventorySystem(String enterpriseProductIdentifier, String inventorySystemId) {
        return dueOutManager.getBackOrderedDueOutListByInventorySystem(enterpriseProductIdentifier, inventorySystemId);
    }*/

    @Override
    public List<DueOut> getDueOutByEnterpriseProductIdentifierAndSystem(String enterpriseProductIdentifier, String inventorySystemId) {
        return dueOutManager.getDueOutByEnterpriseProductIdentifierAndSystem(enterpriseProductIdentifier, inventorySystemId);
    }

    @Override
    public List<DueOut> getDueOutByEnterpriseProductIdentifierAndSystemAndLocation(String enterpriseProductIdentifier, String inventorySystemId, String itemLocationIdentifier, String storageLocationId) {
        return dueOutManager.getDueOutByEnterpriseProductIdentifierAndSystemAndLocation(enterpriseProductIdentifier, inventorySystemId, itemLocationIdentifier, storageLocationId);
    }

    @Override
    public DueOut createDueOut(ReplenishmentRecordDTO replenishmentRecordDTO) {
        return dueOutManager.createDueOut(replenishmentRecordDTO);
    }

    @Override
    public DueOut getDueOutByDocumentNumber(String documentNumber, String backOrderInd) {
        return dueOutManager.getDueOutByDocumentNumber(documentNumber, backOrderInd);
    }

    @Override
    public DueOut updateDueoutQuantity(String dueOutId, Integer quantity) {
        return dueOutManager.updateDueoutQuantity(dueOutId, quantity);
    }

    @Override
    public List<DueOut> getDueOutListByDueInId(String id) {
        return dueOutManager.getDueOutListByDueInId(id);
    }

    @Override
    public Integer getSumDueOutQtyByDueinId(String id) {
        return dueOutManager.getSumDueOutQtyByDueinId(id);
    }

    public DueOut updateDueInRefByDueOutId(String dueOutId, DueIn dueIn) {
        return dueOutManager.updateDueInRefByDueOutId(dueOutId, dueIn);
    }

}