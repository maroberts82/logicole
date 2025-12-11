package logicole.servers.inventory.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.assemblage.AssemblageItemRef;
import logicole.common.datamodels.inventory.*;
import logicole.common.datamodels.inventory.Audit.*;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.product.Offer;
import logicole.common.datamodels.receipt.Receipt;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.servers.business.BaseManager;
import logicole.servers.inventory.dao.InventoryRecordDao;

import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class InventoryManager extends BaseManager {

    @Inject
    private RecordManager recordManager;
    @Inject
    private InventoryRecordDao inventoryRecordDao;

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = inventoryRecordDao;
    }

    public InventoryRecord getInventoryRecordById(String inventoryRecordId) {
        return recordManager.getRecordById(inventoryRecordId);
    }

    public List<InventoryRecord> getInventoryRecordsByOrgId(String orgId) {
        return recordManager.getRecordsByOrgId(orgId);
    }

    public List<InventoryRecord> getInventoryRecordsByLocation(String locationId) {
        return recordManager.getInventoryRecordsByLocation(locationId);
    }

    public InventoryRecord getInventoryRecordByLocationAndItemAndInventorySystem(String locationId, String itemId, String inventorySystemId) {
        return recordManager.getInventoryRecordByLocationAndItemAndInventorySystem(locationId, itemId, inventorySystemId);
    }

    public List<StorageLocationRef> getInventoryLocationsByProductAndOwner(String enterpriseProductId, String organizationId) {
        return recordManager.getInventoryLocationsByProductAndOwner(enterpriseProductId, organizationId);
    }

    public InventoryRecord saveInventoryRecordInfo(InventoryRecord record) {
        return recordManager.saveInventoryRecordInfo(record);
    }

    public ProductAvailableQuantity getProductAvailableQuantityForResale(String currentNodeId, String enterpriseProductIdentifier) {
        return recordManager.getProductAvailableQuantityForResale(currentNodeId, enterpriseProductIdentifier);
    }

    public InventoryRecord uploadInventoryRecordQueuedForPickQuantity(String currentNodeId, String enterpriseProductIdentifier, Integer queuedForPickQuantity) {
        return recordManager.uploadInventoryRecordQueuedForPickQuantity(currentNodeId, enterpriseProductIdentifier, queuedForPickQuantity);
    }

    public List<ProductAvailableQuantity> getProductsAvailableQuantityForResale(String currentNodeId,
                                                                                List<String> enterpriseProductIdentifiers) {
        return recordManager.getProductsAvailableQuantityForResale(currentNodeId, enterpriseProductIdentifiers);
    }

    public List<Stratification> getStratifications() {
        return recordManager.getStrats();
    }

    public List<Stratification> getStratificationsByModule(String module) {
        return recordManager.getStratificationsByModule(module);
    }

    public InventoryRecord saveItemLocationInfo(String inventoryRecordId, ItemLocation itemLocation) {
        return recordManager.saveItemLocationInfo(inventoryRecordId, itemLocation);
    }

    public InventoryRecord setItemLocationToPrimary(String inventoryRecordId, String itemLocationId) {
        return recordManager.setItemLocationToPrimary(inventoryRecordId, itemLocationId);
    }

    public InventoryRecord addNewItemLocation(String inventoryRecordId, ItemLocation itemLocation) {
        return recordManager.addNewItemLocation(inventoryRecordId, itemLocation);
    }

    public InventoryRecord removeItemLocation(String inventoryRecordId, String itemLocationId) {
        return recordManager.removeItemLocation(inventoryRecordId, itemLocationId);
    }

    public InventoryRecord createItemStorage(String inventoryRecordId, String itemLocationId, ItemStorage itemStorage) {
        return recordManager.createItemStorage(inventoryRecordId, itemLocationId, itemStorage);
    }

    public InventoryRecord deleteItemStorage(String inventoryRecordId, String itemLocationId, String itemStorageId) {
        return recordManager.deleteItemStorage(inventoryRecordId, itemLocationId, itemStorageId);
    }

    public InventoryRecord updateItemStorage(String inventoryRecordId, String itemLocationId, ItemStorage itemStorage) {
        return recordManager.updateItemStorage(inventoryRecordId, itemLocationId, itemStorage);
    }

    public InventoryRecord createInventoryFromReceipt(Receipt receipt) {
        return recordManager.createInventoryFromReceipt(receipt);
    }

    public InventoryRecord updateInventoryRecordFromReceipt(ReceiptRecordQuantity receiptRecordQuantity) {
        return recordManager.updateInventoryRecordFromReceipt(receiptRecordQuantity.receipt,
                receiptRecordQuantity.totalManifestQuantity, receiptRecordQuantity.inventoryRecord);
    }

    public List<InventoryRecord> createInventoryFromReceipts(List<Receipt> receipts) {
        return recordManager.createInventoryFromReceipts(receipts);
    }

    public InventoryRecord createInventoryFromAudit(String currentNodeId, InventoryAuditCount auditCount) {
        return recordManager.createInventoryFromAudit(currentNodeId, auditCount);
    }

    public InventoryRecord createRecordFromCatalog(String currentNodeId, Offer offerRecord) {
        return recordManager.createRecordFromCatalog(currentNodeId, offerRecord);
    }

    public List<InventoryRecord> getRecordsByProduct(String enterpriseProductIdentifier) {
        return recordManager.getRecordsByProduct(enterpriseProductIdentifier);
    }

    public List<InventoryRecord> getAllInventoryRecords() {
        return recordManager.getAllInventoryRecords();
    }

    public InventoryRecord setInventoryRecordStatus(boolean activeStatus, InventoryRecord record) {
        return recordManager.setInventoryRecordStatus(activeStatus, record);
    }

    public Integer deleteInventoryRecord(String inventoryRecordId) {
        return recordManager.deleteInventoryRecord(inventoryRecordId);
    }

    public Integer deleteInventoryRecordForAssemblage(String inventoryRecordId) {
        return recordManager.deleteInventoryRecordForAssemblage(inventoryRecordId);
    }

    public InventoryRecord getRecordByOwnerAndProduct(String currentNodeId, String enterpriseProductIdentifier) {
        return recordManager.getRecordByOwnerAndProduct(currentNodeId, enterpriseProductIdentifier);
    }

    public InventoryRecord getInventoryRecordByAssemblageAndItem(String assemblageId, String itemId) {
        return recordManager.getInventoryRecordByAssemblageAndItem(assemblageId, itemId);
    }

    public List<InventoryRecord> getInventoryRecordsForAssemblages(List<String> assemblageIds) {
        return recordManager.getInventoryRecordsForAssemblages(assemblageIds);
    }

    public List<InventoryRecord> getInventoryRecordsForTransferableAssemblageItems(String itemId) {
        return recordManager.getInventoryRecordsForTransferableAssemblageItems(itemId);
    }

    public List<InventoryRecord> getInventoryRecordsForAssemblageByExpirationDate(String assemblageId, Date expirationDateStart, Date expirationDateEnd) {
        return recordManager.getInventoryRecordsForAssemblageByExpirationDate(assemblageId, expirationDateStart, expirationDateEnd);
    }

    public InventoryRecord saveInventoryRecordNote(String inventoryRecordId, Note note) {
        return recordManager.saveInventoryRecordNote(inventoryRecordId, note);
    }

    public InventoryRecord saveInventoryRecordNotes(String inventoryRecordId, List<Note> notes) {
        return recordManager.saveInventoryRecordNotes(inventoryRecordId, notes);
    }

    public Attachment saveInventoryRecordAttachmentInfo(String inventoryRecordId, Attachment attachment) {
        return recordManager.saveInventoryRecordAttachmentInfo(inventoryRecordId, attachment);
    }

    public InventoryRecord removeInventoryRecordNote(String inventoryRecordId, String noteId) {
        return recordManager.removeInventoryRecordNote(inventoryRecordId, noteId);
    }

    public InventoryRecord removeInventoryRecordNotes(String inventoryRecordId, List<String> noteIds) {
        return recordManager.removeInventoryRecordNotes(inventoryRecordId, noteIds);
    }

    public InventoryRecord removeInventoryRecordAttachmentInfo(String inventoryRecordId, String fileId) {
        return recordManager.removeInventoryRecordAttachmentInfo(inventoryRecordId, fileId);
    }

    public Integer getMaxInventoryRecordAttachmentSize() {
        return recordManager.getMaxInventoryRecordAttachmentSize();
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        switch (dataReferenceUpdate.getRefObjectName()) {
            case "InventorySystemRef":
                InventorySystemRef inventorySystemRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), InventorySystemRef.class);
                this.updateInventorySystemRefsInInventoryRecords(inventorySystemRef);
                break;
            case "ItemRef":
                ItemRef itemRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), ItemRef.class);
                this.updateItemRefsInInventoryRecords(itemRef);
                break;
            case "SellerRef":
                SellerRef sellerRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), SellerRef.class);
                this.updateSellerRefsInInventoryRecords(sellerRef);
                break;
            case "StorageLocationRef":
                StorageLocationRef storageLocationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), StorageLocationRef.class);
                this.updateLocationRefsInInventoryRecords(storageLocationRef);
                break;
            case "AssemblageItemRef":
                AssemblageItemRef assemblageItemRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), AssemblageItemRef.class);
                this.updateAssemblageItemRefsInInventoryRecords(assemblageItemRef);
                break;
            case "OrganizationRef":
                OrganizationRef organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                this.updateOrganizationRef(organizationRef);
                break;
            default:
                // do nothing
                break;
        }
    }

    public int updateOrganizationRef(OrganizationRef ref) {
        return recordManager.updateOrganizationRef(ref);
    }

    public int updateInventorySystemRefsInInventoryRecords(InventorySystemRef ref) {
        return recordManager.updateInventorySystemRefsInInventoryRecords(ref);
    }

    public int updateItemRefsInInventoryRecords(ItemRef ref) {
        return recordManager.updateItemRefsInInventoryRecords(ref);
    }

    public int updateSellerRefsInInventoryRecords(SellerRef ref) {
        return recordManager.updateSellerRefsInInventoryRecords(ref);
    }

    public int updateLocationRefsInInventoryRecords(StorageLocationRef ref) {
        return recordManager.updateLocationRefsInInventoryRecords(ref);
    }

    public void updateAssemblageItemRefsInInventoryRecords(AssemblageItemRef assemblageItemRef) {
        recordManager.updateAssemblageItemRefsInInventoryRecords(assemblageItemRef);
    }

    public  StorageLocationRef getPrimaryLocationByInventoryRecordId(String inventoryRecordId) {
        return recordManager.getPrimaryLocationByInventoryRecordId(inventoryRecordId);
    }

}

