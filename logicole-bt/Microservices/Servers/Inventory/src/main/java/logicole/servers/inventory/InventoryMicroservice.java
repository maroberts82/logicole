package logicole.servers.inventory;

import logicole.apis.inventory.IInventoryMicroserviceApi;
import logicole.common.datamodels.*;
import logicole.common.datamodels.delivery.DeliveryListItem;
import logicole.common.datamodels.inventory.*;
import logicole.common.datamodels.inventory.Audit.InventoryAuditCount;
import logicole.common.datamodels.product.Offer;
import logicole.common.datamodels.receipt.Receipt;
import logicole.common.servers.servers.Microservice;
import logicole.servers.inventory.business.*;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;

import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class InventoryMicroservice extends Microservice<InventoryManager> implements IInventoryMicroserviceApi {

    @Inject
    private InventoryManager inventoryManager;
    @Inject
    private RecordManager recordManager;
    @Inject
    private PickListManager pickListManager;
    @Inject
    private PutAwayManager putAwayManager;

    public InventoryMicroservice() {
        super("Inventory");
    }

    @PostConstruct
    public void postConstruct() {
        manager = inventoryManager;
    }

    @Override
    public InventoryRecord getInventoryRecordById(String inventoryRecordId) {
        return inventoryManager.getInventoryRecordById(inventoryRecordId);
    }

    @Override
    public List<InventoryRecord> getInventoryRecordsByOrgId(String orgId) {
        return inventoryManager.getInventoryRecordsByOrgId(orgId);
    }

    @Override
    public List<InventoryRecord> getInventoryRecordsByLocation(String itemLocationId) {
        return inventoryManager.getInventoryRecordsByLocation(itemLocationId);
    }

    @Override
    public InventoryRecord getInventoryRecordByLocationAndItemAndInventorySystem(String itemLocationId, String itemId, String inventorySystemId) {
        return inventoryManager.getInventoryRecordByLocationAndItemAndInventorySystem(itemLocationId, itemId, inventorySystemId);
    }

    @Override
    public List<StorageLocationRef> getInventoryLocationsByProductAndOwner(String productId,
                                                                           String organizationId) {
        return inventoryManager.getInventoryLocationsByProductAndOwner(productId, organizationId);
    }

    @Override
    public ProductAvailableQuantity getProductAvailableQuantityForResale(String currentNodeId, String enterpriseProductIdentifier) {
        return inventoryManager.getProductAvailableQuantityForResale(currentNodeId, enterpriseProductIdentifier);
    }

    @Override
    public InventoryRecord uploadInventoryRecordQueuedForPickQuantity(String currentNodeId, String enterpriseProductIdentifier, Integer queuedForPickQuantity) {
        return inventoryManager.uploadInventoryRecordQueuedForPickQuantity(currentNodeId, enterpriseProductIdentifier, queuedForPickQuantity);
    }

    @Override
    public List<ProductAvailableQuantity> getProductsAvailableQuantityForResale(String currentNodeId, List<String> enterpriseProductIdentifiers) {
        return inventoryManager.getProductsAvailableQuantityForResale(currentNodeId, enterpriseProductIdentifiers);
    }

    @Override
    public List<Stratification> getStratifications() {
        return inventoryManager.getStratifications();
    }

    @Override
    public List<Stratification> getStratificationsByModule(String module) {
        return inventoryManager.getStratificationsByModule(module);
    }

    @Override
    public List<PickRequest> getPickRequestsByInventorySystemId(String inventorySystemId) {
        return pickListManager.getPickRequestsByInventorySystemId(inventorySystemId);
    }

    @Override
    public PickList getPickListById(String pickListId) {
        return pickListManager.getPickListById(pickListId);
    }

    @Override
    public List<PickList> getPickListsByInventorySystemId(String inventorySystemId) {
        return pickListManager.getPickListsByInventorySystemId(inventorySystemId);
    }

    @Override
    public List<PickList> getConfirmedPickListsByInventorySystemId(String inventorySystemId) {
        return pickListManager.getConfirmedPickListsByInventorySystemId(inventorySystemId);
    }

    @Override
    public PickRequest updatePickRequest(PickRequest pickRequest) {
        return pickListManager.updatePickRequest(pickRequest);
    }

    @Override
    public PickList updatePickList(PickList pickList) {
        return pickListManager.updatePickList(pickList);
    }

    @Override
    public PickRequest createPickRequest(PickRequest pickRequest) {
        return pickListManager.createPickRequest(pickRequest);
    }

    @Override
    public PickList savePicklistNote(String picklistId, Note note) {
        return pickListManager.savePicklistNote(picklistId, note);
    }

    @Override
    public PickList savePicklistNotes(String picklistId, List<Note> notes) {
        return pickListManager.savePicklistNotes(picklistId, notes);
    }

    @Override
    public PickList removePicklistNote(String picklistId, String noteId) {
        return pickListManager.removePicklistNote(picklistId, noteId);
    }

    @Override
    public PickList removePicklistNotes(String picklistId, List<String> noteIds) {
        return pickListManager.removePicklistNotes(picklistId, noteIds);
    }

    @Override
    public PutAway createPutAway(PutAway putAway) {
        return putAwayManager.createPutaway(putAway);
    }

    @Override
    public List<PutAway> getPutAwayRequestbyInventoryOwner(String inventoryOwnerId) {
        return putAwayManager.getPutAwayRequestbyInventoryOwner(inventoryOwnerId);
    }

    @Override
    public InventoryRecord saveInventoryRecordInfo(InventoryRecord record) {
        return inventoryManager.saveInventoryRecordInfo(record);
    }

    @Override
    public InventoryRecord saveItemLocationInfo(String inventoryRecordId, ItemLocation itemLocation) {
        return inventoryManager.saveItemLocationInfo(
                inventoryRecordId, itemLocation);
    }

    @Override
    public InventoryRecord addNewItemLocation(String inventoryRecordId, ItemLocation itemLoc) {
        return inventoryManager.addNewItemLocation(inventoryRecordId, itemLoc);
    }

    @Override
    public InventoryRecord setItemLocationToPrimary(String inventoryRecordId, String itemLocationId) {
        return inventoryManager.setItemLocationToPrimary(inventoryRecordId, itemLocationId);
    }

    @Override
    public InventoryRecord removeItemLocation(String inventoryRecordId, String itemLocationId) {
        return inventoryManager.removeItemLocation(inventoryRecordId, itemLocationId);
    }

    @Override
    public InventoryRecord createItemStorage(String inventoryRecordId, String itemLocationId, ItemStorage itemStorage) {
        return inventoryManager.createItemStorage(inventoryRecordId, itemLocationId, itemStorage);
    }

    @Override
    public InventoryRecord deleteItemStorage(String inventoryRecordId, String itemLocationId, String itemStorageId) {
        return inventoryManager.deleteItemStorage(inventoryRecordId, itemLocationId, itemStorageId);
    }

    @Override
    public InventoryRecord updateItemStorage(String inventoryRecordId, String itemLocationId, ItemStorage itemStorage) {
        return inventoryManager.updateItemStorage(inventoryRecordId, itemLocationId, itemStorage);
    }

    @Override
    public InventoryRecord createInventoryFromAudit(String currentNodeId,
                                                    InventoryAuditCount auditCount) {
        return inventoryManager.createInventoryFromAudit(currentNodeId, auditCount);
    }

    @Override
    public InventoryRecord createInventoryFromCatalog(String currentNodeId,
                                                      Offer offerRecord) {
        return inventoryManager.createRecordFromCatalog(currentNodeId, offerRecord);
    }

    @Override
    public InventoryRecord createInventoryFromReceipt(Receipt receipt) {
        return inventoryManager.createInventoryFromReceipt(receipt);
    }

    @Override
    public InventoryRecord updateInventoryRecordFromReceipt(ReceiptRecordQuantity receiptRecordQuantity) {
        return inventoryManager.updateInventoryRecordFromReceipt(receiptRecordQuantity);
    }

    @Override
    public List<InventoryRecord> createInventoryFromReceipts(List<Receipt> receipts) {
        return inventoryManager.createInventoryFromReceipts(receipts);
    }


    @Override
    public Integer getStratificationCounts(String inventoryRecordId,
                                           String itemLocationId,
                                           String condition) {
        return recordManager.getStratificationQty(inventoryRecordId, itemLocationId, condition);
    }

    @Override
    public List<InventoryRecord> getRecordsForMultipleOrgs(List<String> orgIds) {
        return recordManager.getRecordsForMultipleOrgs(orgIds);
    }

    @Override
    public List<InventoryRecord> getAllInventoryRecords() {
        return inventoryManager.getAllInventoryRecords();
    }

    @Override
    public List<InventoryRecord> getInventoryRecordsByProduct(String enterpriseProductIdentifier) {
        return inventoryManager.getRecordsByProduct(enterpriseProductIdentifier);
    }

    @Override
    public List<PickList> generatePicklist(List<PickRequest> pickRequests) {
        return pickListManager.generatePicklist(pickRequests);
    }

    @Override
    public List<PickRequest> cancelPickRequest(List<PickRequest> pickRequests) {
        return pickListManager.cancelPickRequest(pickRequests);
    }


    @Override
    public PickList confirmPicklist(PickList pickList) {
        return pickListManager.confirmPicklist(pickList);
    }

    @Override
    public InventoryRecord setInventoryRecordStatus(boolean activeStatus, InventoryRecord record) {
        return this.inventoryManager.setInventoryRecordStatus(activeStatus, record);
    }

    @Override
    public Integer deleteInventoryRecord(String inventoryRecordId) {
        return inventoryManager.deleteInventoryRecord(inventoryRecordId);
    }

    @Override
    public InventoryRecord getRecordByOwnerAndProduct(String currentNodeId,
                                                      String enterpriseProductIdentifier) {
        return inventoryManager.getRecordByOwnerAndProduct(currentNodeId, enterpriseProductIdentifier);
    }

    @Override
    public InventoryRecord saveInventoryRecordNote(String inventoryRecordId, Note note) {
        return inventoryManager.saveInventoryRecordNote(inventoryRecordId, note);
    }

    @Override
    public InventoryRecord saveInventoryRecordNotes(String inventoryRecordId, List<Note> notes) {
        return inventoryManager.saveInventoryRecordNotes(inventoryRecordId, notes);
    }

    @Override
    public Attachment saveInventoryRecordAttachmentInfo(String inventoryRecordId, Attachment attachment) {
        return inventoryManager.saveInventoryRecordAttachmentInfo(inventoryRecordId, attachment);
    }

    @Override
    public InventoryRecord removeInventoryRecordNote(String inventoryRecordId, String noteId) {
        return inventoryManager.removeInventoryRecordNote(inventoryRecordId, noteId);
    }

    @Override
    public InventoryRecord removeInventoryRecordNotes(String inventoryRecordId, List<String> noteIds) {
        return inventoryManager.removeInventoryRecordNotes(inventoryRecordId, noteIds);
    }

    @Override
    public InventoryRecord removeInventoryRecordAttachment(String inventoryRecordId, String fileId) {
        return inventoryManager.removeInventoryRecordAttachmentInfo(inventoryRecordId, fileId);
    }

    @Override
    public Integer getMaxInventoryRecordAttachmentSize() {
        return inventoryManager.getMaxInventoryRecordAttachmentSize();
    }

    @Override
    public List<InventoryRecord> findInventoryRecords(String searchString, String inventorySystemId, String itemStatus) {
        return recordManager.findInventoryRecords(searchString, inventorySystemId, itemStatus);
    }

   @Override
   public SearchResult<InventoryRecord> getInventoryRecordsSearchResults(SearchInput searchInput) {
       return recordManager.getInventoryRecordsSearchResults(searchInput);
   }

    @Override
    public InventoryRecord createInventoryRecord(ItemSourcingSystemLocation itemSourcingSystemLocation) {
        return recordManager.createInventoryRecord(itemSourcingSystemLocation.catalog,
                itemSourcingSystemLocation.inventorySystemRef,
                itemSourcingSystemLocation.defaultLocationRef);
    }

    @Override
    public ESearchEngine getInventoryRecordSearchEngine() {
        return recordManager.getInventoryRecordSearchEngine();
    }

    @Override
    public InventoryRecord saveInventoryRecordForAssemblage(InventoryRecord inventoryRecord) {
        return recordManager.saveInventoryRecordForAssemblage(inventoryRecord);
    }

    @Override
    public Integer updateInventoryRecords(List<InventoryRecord> inventoryRecords) {
        return recordManager.updateInventoryRecords(inventoryRecords);
    }

    @Override
    public Integer deleteInventoryRecordForAssemblage(String inventoryRecordId) {
        return inventoryManager.deleteInventoryRecordForAssemblage(inventoryRecordId);
    }

    @Override
    public InventoryRecord getInventoryRecordByAssemblageAndItem(String assemblageId, String itemId) {
        return inventoryManager.getInventoryRecordByAssemblageAndItem(assemblageId, itemId);
    }

    @Override
    public List<InventoryRecord> getInventoryRecordsForAssemblages(List<String> assemblageIds) {
        return inventoryManager.getInventoryRecordsForAssemblages(assemblageIds);
    }

    @Override
    public List<InventoryRecord> getInventoryRecordsForTransferableAssemblageItems(String itemId) {
        return inventoryManager.getInventoryRecordsForTransferableAssemblageItems(itemId);
    }

    @Override
    public List<InventoryRecord> getInventoryRecordsForAssemblageByExpirationDate(String assemblageId, Date expirationDateStart, Date expirationDateEnd) {
        return inventoryManager.getInventoryRecordsForAssemblageByExpirationDate(assemblageId, expirationDateStart, expirationDateEnd);
    }

    @Override
    public String getItemStockType(String currentNodeId, String enterpriseProductIdentifier) {
        return recordManager.getItemStockType(currentNodeId, enterpriseProductIdentifier);
    }

    @Override
    public ESearchEngine getCustomerReplenishmentSearchEngine() {
        return recordManager.getCustomerReplenishmentSearchEngine();
    }

    @Override
    public SearchResult<InventoryRecord> getCustomerReplenishmentSearchResults(String nodeId, String itemType,
                                                                               SearchInput searchInput) {
        return recordManager.getCustomerReplenishmentSearchResults(nodeId, itemType, searchInput);
    }

    @Override
    public StorageLocationRef getPrimaryLocationByInventoryRecordId(String inventoryRecordId) {
        return inventoryManager.getPrimaryLocationByInventoryRecordId(inventoryRecordId);
    }

    @Override
    public InventoryRecord createHistoryEvent(String action, String documentNumber, InventoryRecord record) {
        return recordManager.createHistoryEvent(action, documentNumber, record);
    }

    @Override
    public InventoryRecord getInventoryRecordByProductAndInventorySystem(String enterpriseProductIdentifier, String inventorySystemId) {
        return recordManager.getInventoryRecordByProductAndInventorySystem(enterpriseProductIdentifier, inventorySystemId);
    }

    @Override
    public Integer deleteInventoryRecordsForAssemblages(List<String> assemblageIds) {
        return recordManager.deleteInventoryRecordsForAssemblages(assemblageIds);
    }

}
