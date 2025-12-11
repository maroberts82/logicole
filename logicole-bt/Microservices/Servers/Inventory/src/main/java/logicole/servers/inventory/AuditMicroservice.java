package logicole.servers.inventory;

import logicole.apis.inventory.IAuditMicroserviceApi;
import logicole.common.datamodels.inventory.Audit.AuditStatus;
import logicole.common.datamodels.inventory.Audit.AuditType;
import logicole.common.datamodels.inventory.Audit.InventoryAudit;
import logicole.common.datamodels.inventory.Audit.InventoryAuditCount;
import logicole.common.datamodels.notification.ENotificationType;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.product.Offer;
import logicole.common.servers.servers.Microservice;
import logicole.servers.inventory.business.AuditManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class AuditMicroservice extends Microservice<AuditManager> implements IAuditMicroserviceApi {

    @Inject
    private AuditManager auditManager;

    public AuditMicroservice() {
        super("Audit");
    }

    @Override
    protected void postConstruct() {
        manager = auditManager;

    }


    @Override
    public List<InventoryAudit> getInventoryAuditsByInventorySystemId(String inventorySystemId) {
        return auditManager.getInventoryAuditsByInventorySystemId(inventorySystemId);
    }

    @Override
    public List<InventoryAuditCount> getCountListByAudit(String auditId) {
        return auditManager.getCountListByAudit(auditId);
    }

    @Override
    public List<InventoryAuditCount> getResearchListByAudit(String auditId) {
        return auditManager.getResearchListByAudit(auditId);
    }

    @Override
    public InventoryAudit getInventoryAuditById(String inventoryAuditId) {
        return auditManager.getInventoryAuditById(inventoryAuditId);
    }

    @Override
    public List<InventoryAuditCount> getCountListByStorageLocation(String auditId, String storageLocationId) {
        return auditManager.getCountListByStorageLocation(auditId, storageLocationId);
    }

    @Override
    public List<InventoryAuditCount> getResearchListByStorageLocation(String auditId, String storageLocationId) {
        return auditManager.getResearchListByStorageLocation(auditId, storageLocationId);
    }

    @Override
    public List<InventoryAuditCount> getFinalizeListByAudit(String auditId) {
        return auditManager.getFinalizeListByAudit(auditId);
    }

    @Override
    public List<AuditType> getAuditTypes() {
        return auditManager.getAuditTypes();
    }

    @Override
    public List<AuditStatus> getAuditStatusList() {
        return auditManager.getAuditStatusList();
    }

    @Override
    public InventoryAudit createSchedule(InventoryAudit inventoryAudit) {
        return auditManager.createSchedule(inventoryAudit);
    }

    @Override
    public InventoryAudit cancelSchedule(InventoryAudit inventoryAudit) {
        return auditManager.cancelSchedule(inventoryAudit);
    }

    @Override
    public InventoryAudit beginInventory(InventoryAudit inventoryAudit) {
        return auditManager.beginInventory(inventoryAudit);
    }

    @Override
    public InventoryAudit beginInventoryFromLocationManagement(InventoryAudit inventoryAudit) {
        return auditManager.beginInventoryFromLocationManagement(inventoryAudit);
    }

    @Override
    public InventoryAudit completeAudit(InventoryAudit inventoryAudit) {
        return auditManager.completeAudit(inventoryAudit);
    }

    @Override
    public InventoryAudit saveAuditNotificationContacts(InventoryAudit inventoryAudit) {
        return auditManager.saveAuditNotificationContacts(inventoryAudit);
    }

    @Override
    public InventoryAudit saveAuditPOCInfo(InventoryAudit inventoryAudit) {
        return auditManager.saveAuditPOCInfo(inventoryAudit);
    }

    @Override
    public InventoryAudit saveAuditScheduleInfo(InventoryAudit inventoryAudit) {
        return auditManager.saveAuditScheduleInfo(inventoryAudit);
    }

    @Override
    public InventoryAudit saveAuditScopeInfo(InventoryAudit inventoryAudit) {
        return auditManager.saveAuditScopeInfo(inventoryAudit);
    }

    @Override
    public List<InventoryAuditCount> saveCountListByAudit(String auditId, List<InventoryAuditCount> inventoryAuditCount) {
        return auditManager.saveCountListByAudit(auditId, inventoryAuditCount);
    }

    @Override
    public List<InventoryAuditCount> saveResearchListByAudit(String auditId, List<InventoryAuditCount> inventoryAuditCount) {
        return auditManager.saveResearchListByAudit(auditId, inventoryAuditCount);
    }

    @Override
    public InventoryAudit submitResearchListByAudit(String auditId, List<InventoryAuditCount> researchList) {
        return auditManager.submitResearchListByAudit(auditId, researchList);
    }

    @Override
    public List<InventoryAuditCount> addItemToCountList(String auditId, Offer offer) {
        return auditManager.addItemToCountList(auditId, offer);
    }

    @Override
    public void deleteAuditCount(InventoryAuditCount inventoryAuditCount) {
        auditManager.deleteAuditCount(inventoryAuditCount);
    }

    @Override
    public List<InventoryAuditCount> transferAuditCount(InventoryAuditCount inventoryAuditCount) {
        return auditManager.transferAuditCount(inventoryAuditCount);
    }

    @Override
    public EmailMessage getEmailNotification(ENotificationType notificationType, InventoryAudit inventoryAudit) {
        return auditManager.getEmailNotification(notificationType, inventoryAudit);
    }






}
