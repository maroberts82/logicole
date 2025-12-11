package logicole.servers.inventory.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.assemblage.AssemblageItemRef;
import logicole.common.datamodels.assemblage.AssemblageRef;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.catalog.Catalog;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.general.EMicroservice;
import logicole.common.datamodels.general.PackageUnit;
import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.general.search.*;
import logicole.common.datamodels.inventory.Audit.AuditRecord;
import logicole.common.datamodels.inventory.Audit.InventoryAuditCount;
import logicole.common.datamodels.inventory.*;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.product.Offer;
import logicole.common.datamodels.receipt.*;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.businessevent.BusinessEventProcessor;
import logicole.servers.inventory.dao.*;
import logicole.servers.inventory.util.InventoryNoteUtil;
import logicole.common.datamodels.general.Configuration;
import logicole.common.servers.business.SearchHelper;
import org.bson.Document;
import logicole.common.general.util.ListUtil;


import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;

@ApplicationScoped
public class RecordManager extends BaseManager {

    @Inject
    InventoryRecordDao inventoryRecordDao;
    @Inject
    InventorySystemDao inventorySystemDao;
    @Inject
    StratificationDao stratificationDao;
    @Inject
    StorageManager storageManager;
    @Inject
    InventoryNoteUtil inventoryNoteUtil;
    @Inject
    private StringUtil stringUtil;
    @Inject
    PickListDao pickListDao;
    @Inject
    InventoryAuditCountDao inventoryAuditCountDao;
    @Inject
    PlanningManager planningManager;
    @Inject
    ConfigurationDao configurationDao;
    @Inject
    private SearchHelper searchHelper;
    @Inject
    InventoryPlanningDao planningDao;
    @Inject
    private BusinessEventProcessor businessEventProcessor;

    // Constant defined per SonarLint, to avoid duplicate String literals
    public static final String SERVICEABLE = "Operating Serviceable";
    public static final String ASSEMBLAGE = "Assemblage";

    @Override
    protected void addInitializationRoutines() {
        this.setDatabaseProperties("inventory");
    }

    public InventoryRecord getRecordById(String inventoryRecordId) {
        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);
        inventoryRecordDao.setTotalInventoryRecordOnHandQuantity(inventoryRecord);
        return inventoryRecord;
    }

    public List<InventoryRecord> getRecordsByOrgId(String orgId) {
        List<InventoryRecord> recordList = inventoryRecordDao.getRecordsByOrgId(orgId);
        recordList.forEach(record -> {
            inventoryRecordDao.setTotalInventoryRecordOnHandQuantity(record);
        });
        return recordList;
    }

    public List<Stratification> getStrats() {
        List<Stratification> oprStratifications = new ArrayList<>();
        List<? extends Stratification> stratifications = stratificationDao.findAll();
        for (Stratification stratification : stratifications) {
            if (!stratification.name.contains(ASSEMBLAGE)) {
                oprStratifications.add(stratification);
            }
        }
        return oprStratifications;
    }

    public List<Stratification> getStratificationsByModule(String module) {
        return stratificationDao.getStratificationsByModule(module);
    }

    public List<InventoryRecord> getInventoryRecordsByLocation(String locationId) {
        List<InventoryRecord> recordList = inventoryRecordDao.getInventoryRecordsByLocation(locationId);
        recordList.forEach(record -> {
            inventoryRecordDao.setTotalInventoryRecordOnHandQuantity(record);
        });
        return recordList;
    }

    public InventoryRecord getInventoryRecordByLocationAndItemAndInventorySystem(String locationId, String itemId, String inventorySystemId) {
        InventoryRecord records = inventoryRecordDao.getInventoryRecordByLocationAndItemAndInventorySystem(locationId, itemId, inventorySystemId);
        return records;
    }

    public List<StorageLocationRef> getInventoryLocationsByProductAndOwner(String enterpriseProductId, String organizationId) {
        List<StorageLocationRef> inventoryLocationRefs = new ArrayList<>();
        InventorySystem inventorySystem = inventorySystemDao.getSystemByCurrentNodeId(organizationId);
        if (inventorySystem == null) {
            throw new ApplicationException("Unable to find inventory owner for organization Id = " + organizationId);
        } else {
            inventorySystem = storageManager.getInventorySystemParent(inventorySystem.getId()); // this will get the 'site' system
            // TODO use dbquery
            List<InventoryRecord> inventoryRecords = inventoryRecordDao.getRecordsByProductIdAndOrg(enterpriseProductId, inventorySystem.getId());
            for (InventoryRecord inventoryRecord : inventoryRecords) {
                for (ItemLocation location : inventoryRecord.itemLocations) {
                    for (ItemStorage storage : location.itemStorage) {
                        if (storage.stratificationRef.name.equals(SERVICEABLE)) {
                            StorageLocationRef inventoryLocationRef = location.locationRef;
                            inventoryLocationRefs.add(inventoryLocationRef);
                            break;
                        }
                    }
                }
            }
        }
        return inventoryLocationRefs;
    }

    public Integer checkInventoryQty(String inventoryRecordId,
                                     String locationId,
                                     String itemStorageId) {
        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);
        Integer returnValue = 0;
        for (ItemLocation location : inventoryRecord.itemLocations) {
            if (location.locationRef.id.equals(locationId)) {
                for (ItemStorage storage : location.itemStorage) {
                    if (storage.itemStorageIdentifier.equals(itemStorageId) && storage.stratificationRef.name.equals(SERVICEABLE)) {
                        returnValue = storage.onHandQty;
                        break;
                    }
                }
                break;
            }
        }
        return returnValue;
    }

    Integer calculateAvailableQuantity(InventoryRecord inventoryRecord, ProductAvailableQuantity paq) {

        Integer totalAvailQty = 0;
        paq.onHandQuantity = 0;

        for (ItemLocation itemLocation : inventoryRecord.itemLocations) {

            if (itemLocation.isLocked.equals(Boolean.FALSE) && itemLocation.itemStorage != null && !itemLocation.itemStorage.isEmpty()) {

                for (ItemStorage iStorage : itemLocation.itemStorage) {
                    if (iStorage.stratificationRef.name!= null && iStorage.stratificationRef.name.equals(SERVICEABLE)) {
                        Integer availQty = (iStorage.onHandQty - iStorage.inPickQty );
                        totalAvailQty += availQty;
                        paq.onHandQuantity += iStorage.onHandQty;
                        paq.onHandQuantity = paq.onHandQuantity < 0 ? 0 : paq.onHandQuantity;
                    }
                }
            }
        }
        totalAvailQty -= inventoryRecord.getQueuedForPickQty();
        totalAvailQty += inventoryRecord.getQueuedForPutQty();
        totalAvailQty = totalAvailQty < 0 ? 0 : totalAvailQty;
        return totalAvailQty;
    }

    boolean areAnyItemLocationsLocked(@NotNull InventoryRecord inventoryRecord) {
        return inventoryRecord.itemLocations.stream().anyMatch(i -> i.isLocked);
    }

    public ProductAvailableQuantity getProductAvailableQuantityForResale(String currentNodeId,
                                                                         String enterpriseProductIdentifier) {
        ProductAvailableQuantity paq = new ProductAvailableQuantity();
        // TODO is this the node id or the inv system id?
        paq.inventoryOwnerId = currentNodeId;
        paq.enterpriseProductIdentifier = enterpriseProductIdentifier;
        paq.productExistsInInventory = false;
        paq.availableQuantity = 0;
        paq.onHandQuantity = 0;
        InventoryRecord inventoryRecord = getRecordByInvOwnerAndEnterpriseProductId(currentNodeId, enterpriseProductIdentifier);

        if (inventoryRecord != null) {
            paq.productExistsInInventory = true;
            if (inventoryRecord.itemLocations != null && !inventoryRecord.itemLocations.isEmpty()) {
                paq.availableQuantity = calculateAvailableQuantity(inventoryRecord, paq);
                paq.isItemLocked= areAnyItemLocationsLocked(inventoryRecord);
            }
        }
        return paq;
    }

    public InventoryRecord uploadInventoryRecordQueuedForPickQuantity(String currentNodeId, String enterpriseProductIdentifier, Integer queuedForPickQuantity) {
        InventoryRecord inventoryRecord = getRecordByInvOwnerAndEnterpriseProductId(currentNodeId, enterpriseProductIdentifier);
        if (inventoryRecord == null)
            return null;
        Integer newQuantity = queuedForPickQuantity;
        newQuantity += inventoryRecord.getQueuedForPickQty();
        inventoryRecord.setQueuedForPickQty(newQuantity);
        return inventoryRecordDao.update(inventoryRecord);
    }

    public List<ProductAvailableQuantity> getProductsAvailableQuantityForResale(String currentNodeId,
                                                                                List<String> enterpriseProductIdentifiers) {
        List<ProductAvailableQuantity> resultList = new ArrayList<>();

        for (String enterpriseProductId : enterpriseProductIdentifiers) {
            ProductAvailableQuantity paq = getProductAvailableQuantityForResale(currentNodeId, enterpriseProductId);
            resultList.add(paq);
        }
        return resultList;
    }

    public Integer updateQueuedForPickQty(String inventoryRecordId, Integer quantity) {
        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);

        Integer newQuantity = quantity;

        newQuantity += inventoryRecord.getQueuedForPickQty();
        inventoryRecord.setQueuedForPickQty(newQuantity);

        inventoryRecordDao.update(inventoryRecord);

        return newQuantity;
    }

    public Integer updateQueuedForPutQty(String inventoryRecordId, Integer quantity) {
        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);

        if (inventoryRecord.getQueuedForPutQty() != null) {
            int putQty = inventoryRecord.getQueuedForPutQty();
            inventoryRecord.setQueuedForPutQty(putQty + quantity);
        } else {
            inventoryRecord.setQueuedForPutQty(quantity);
        }
        inventoryRecordDao.update(inventoryRecord);

        return inventoryRecord.getQueuedForPutQty();
    }

    public InventoryRecord saveInventoryRecordInfo(InventoryRecord record) {
        InventoryRecord inventoryRecord = inventoryRecordDao.findById(record.getId());

        inventoryRecord.itemRef = record.itemRef;
        inventoryRecord.unitOfInventory = record.unitOfInventory;
        inventoryRecord.movingAverageCost = record.movingAverageCost;
        inventoryRecord = inventoryRecordDao.update(inventoryRecord);
        inventoryRecordDao.setTotalInventoryRecordOnHandQuantity(inventoryRecord);
        return inventoryRecord;
    }

    boolean itemStorageHasQuantity(ItemStorage s) {
        boolean retval = false;
        if (s != null && (s.onHandQty > 0 || s.inPickQty > 0 )) {
            retval = true;
        }
        return retval;
    }

    boolean thisIsTheOnlyServiceableItemStorage(List<ItemStorage> storages, ItemStorage s) {

        boolean retval = false;
        if (storages == null) {
            return retval;
        }

        List<ItemStorage> serviceableStorages = new ArrayList<>();

        for (ItemStorage storage : storages) {
            if (storage.stratificationRef.name.equals(SERVICEABLE)) {
                serviceableStorages.add(storage);
                if (serviceableStorages.size() > 1) {
                    break;
                }
            }
        }

        if (serviceableStorages.size() == 1 && serviceableStorages.get(0).equals(s)) {
            retval = true;
        }
        return retval;
    }

    boolean okToDeleteItemStorage(List<ItemStorage> storages, ItemStorage s) {

        boolean okToDelete = true;

        if (itemStorageHasQuantity(s)) {
            okToDelete = false;
        } else {
            if (s.stratificationRef.name.equals(SERVICEABLE) && thisIsTheOnlyServiceableItemStorage(storages, s)) {
                okToDelete = false;
            }
        }
        return okToDelete;
    }

    boolean okToCreateItemStorage(List<ItemStorage> itemStorages, ItemStorage newItemStorage) {

        boolean okToCreate = true;

        if (itemStorages != null && !itemStorages.isEmpty()) {

            for (ItemStorage i : itemStorages) {
                // if itemStorageIds match, NOT ok to create
                if (newItemStorage.itemStorageIdentifier != null && newItemStorage.itemStorageIdentifier.equals(i.itemStorageIdentifier)) {
                    okToCreate = false;
                }
                // if stratState and optional lotNumber match, NOT ok to create
                if (newItemStorage.stratificationRef.id.equals(i.stratificationRef.id) &&
                        stringUtil.equalsNullSafe(newItemStorage.lotNumber, i.lotNumber)) {
                    okToCreate = false;
                }

                if (!okToCreate) {
                    break;
                }
            }
        }
        return okToCreate;
    }

    void clearLotSpecificFieldsInItemStorage(ItemStorage s) {
        s.lotNumber = null;
        s.manufacturerDate = null;
        s.expirationDate = null;
        s.revisedExpirationDate = null;
    }

    // todo update -primary in InventoryRecord
    ItemLocation getPrimaryItemLocation(InventoryRecord inventoryRecord) {
        // Will return null if no primary, active itemLocation is found
        ItemLocation retval = null;
        if (inventoryRecord.itemLocations != null) {
            for (ItemLocation i : inventoryRecord.itemLocations) {
                if (i.isActive) {
                    retval = i;
                    break;
                }
            }
        }
        return retval;
    }

    boolean itemLocationExists(InventoryRecord inventoryRecord, String itemLocId) {
        boolean retval = false;
        List<ItemLocation> itemLocations = inventoryRecord.itemLocations;

        if (itemLocations != null && !itemLocations.isEmpty()) {
            for (ItemLocation loc : itemLocations) {
                if (itemLocId.equals(loc.itemLocationIdentifier)) {
                    retval = true;
                    break;
                }
            }
        }
        return retval;
    }

    boolean itemLocationHasQuantity(ItemLocation itemLocation) {
        boolean hasQuantity = false;

        if (itemLocation.itemStorage != null && !itemLocation.itemStorage.isEmpty()) {
            for (ItemStorage iStorage : itemLocation.itemStorage) {
                if (itemStorageHasQuantity(iStorage)) {
                    hasQuantity = true;
                    break;
                }
            }
        }
        return hasQuantity;
    }

    boolean inventoryRecordHasQuantity(InventoryRecord inventoryRecord) {
        boolean hasQuantity = false;

        List<ItemLocation> itemLocations = inventoryRecord.itemLocations;
        if (itemLocations != null) {
            for (ItemLocation itemLocation : itemLocations) {
                if (itemLocationHasQuantity(itemLocation)) {
                    hasQuantity = true;
                    break;
                }
            }
        }
        return hasQuantity;
    }

    boolean itemLocationIsTheOnlyActiveOne(List<ItemLocation> itemLocations, String itemLocId) {
        boolean retval = false;
        List<String> activeItemLocationIDs = new ArrayList<>();

        for (ItemLocation itemLocation : itemLocations) {
            if (itemLocation.isActive) {
                activeItemLocationIDs.add(itemLocation.itemLocationIdentifier);
                if (activeItemLocationIDs.size() > 1) {
                    break;
                }
            }
        }
        if (activeItemLocationIDs.size() == 1 && activeItemLocationIDs.get(0).equals(itemLocId)) {
            retval = true;
        }
        return retval;
    }

    boolean okToDeleteItemLocation(InventoryRecord inventoryRecord, String itemLocId) {

        boolean okToDelete = false;

        if (inventoryRecord.itemLocations == null) {
            // no itemLocations, obviously not OK to delete!
        } else if (inventoryRecord.itemLocations.size() == 1) {
            ItemLocation itemLocation = inventoryRecord.itemLocations.get(0);
            if (itemLocId.equals(itemLocation.itemLocationIdentifier) &&
                    !itemLocation.isActive && !itemLocationHasQuantity(itemLocation)) {
                okToDelete = true;
            }
        } else if (inventoryRecord.itemLocations.size() > 1) {

            boolean primaryOrQuantityCheckOK = false;

            for (ItemLocation itemLoc : inventoryRecord.itemLocations) {
                if (itemLocId.equals(itemLoc.itemLocationIdentifier) && !itemLoc.isPrimaryLocation && !itemLocationHasQuantity(itemLoc)) {
                    primaryOrQuantityCheckOK = true;
                    break;
                }
            }

            if (primaryOrQuantityCheckOK && !itemLocationIsTheOnlyActiveOne(inventoryRecord.itemLocations, itemLocId)) {
                okToDelete = true;
            }
        }
        return okToDelete;
    }

    StratificationRef getStratificationRefFromName(String name) {
        StratificationRef ref = new StratificationRef();
        Stratification stratification = stratificationDao.getStratificationByName(name);
        if (stratification != null) {
            ref.id = stratification.getId();
            ref.name = stratification.name;
        }
        return ref;
    }

    // Helper to find zero-quantity item storage of an itemLocation during receipt processing in order to avoid duplicating
    // This can occur when a location is made but never assigned to an item
    private ItemStorage findItemStorageByLocationRefNameAndStratificationName(InventoryRecord inventoryRecord, ManifestDetail manifestDetail) {
        ItemStorage retval = null;
        List<ItemLocation> matchedLocation = inventoryRecord.itemLocations.stream().filter(loc -> loc.locationRef.name.equalsIgnoreCase(manifestDetail.inventoryLocationRef.name)).collect(Collectors.toList());
        if (matchedLocation != null && matchedLocation.size() == 1) {
            ItemLocation foundLoc = matchedLocation.get(0);
            List<ItemStorage> foundStorage = foundLoc.itemStorage.stream().filter(itStor -> itStor.lotNumber == null && itStor.onHandQty == 0 && // empty records are created with null lot and zero quantity
                    itStor.stratificationRef.name.equalsIgnoreCase(manifestDetail.stratification.name)).collect(Collectors.toList());
            if (foundStorage != null && foundStorage.size() >0) {
                retval = foundStorage.get(0);
            }
        }
        return retval;
    }

    ItemStorage findItemStorageByLotNumber(InventoryRecord inventoryRecord, String lotNumber) {

        //This method returns the FIRST itemStorage that it finds, within an InventoryRecord, with
        //a lotNumber that matches the one passed in. Will NOT match on null lotNumber!
        ItemStorage retval = null;

        for (ItemLocation itemLocation : inventoryRecord.itemLocations) {
            if (itemLocation.isActive && itemLocation.itemStorage != null) {
                for (ItemStorage s : itemLocation.itemStorage) {
                    if (s.lotNumber != null && s.lotNumber.equals(lotNumber)) {
                        retval = s;
                        break;
                    }
                }
            }
            if (retval != null) {
                break;
            }
        }
        return retval;
    }

    ItemStorage getItemStorageById(InventoryRecord inventoryRecord, String itemStorageId) {

        ItemStorage retval = null;
        // TODO use dbquery
        if (inventoryRecord.itemLocations != null) {
            for (ItemLocation itemLocation : inventoryRecord.itemLocations) {
                if (itemLocation.itemStorage != null) {
                    for (ItemStorage itemStorage : itemLocation.itemStorage) {
                        if (itemStorage.itemStorageIdentifier.equals(itemStorageId)) {
                            retval = itemStorage;
                            break;
                        }
                    }
                }
                if (retval != null) {
                    break;
                }
            }
        }
        return retval;
    }

    ItemStorage getItemStorageByLocationStratificationLotNum(InventoryRecord inventoryRecord,
                                                             String itemLocationId,
                                                             StratificationRef stratificationRef,
                                                             String lotNumber) {
        ItemStorage retval = null;
        // TODO use dbquery
        if (inventoryRecord.itemLocations != null) {
            for (ItemLocation itemLocation : inventoryRecord.itemLocations) {
                if (itemLocation.itemLocationIdentifier.equals(itemLocationId)) {
                    if (itemLocation.itemStorage != null) {
                        for (ItemStorage itemStorage : itemLocation.itemStorage) {
                            if (itemStorage.stratificationRef.id.equals(stratificationRef.id)
                                    && stringUtil.equalsNullSafe(itemStorage.lotNumber, lotNumber)) {
                                retval = itemStorage;
                                break;
                            }
                        }
                    }
                }
                if (retval != null) {
                    break;
                }
            }
        }
        return retval;
    }

    ItemStorage generateNewItemStorage(StratificationRef stratificationRef,
                                       String lotNumber, Date expirationDate, Date manufacturerDate,
                                       InventoryRecord inventoryRecord,
                                       boolean createNewStorageIfLotNumberNotFound) {

        ItemStorage newItemStorage = new ItemStorage();
        newItemStorage.itemStorageIdentifier = stringUtil.getUUID();
        newItemStorage.stratificationRef = stratificationRef;
        newItemStorage.onHandQty = 0;
        newItemStorage.inPickQty = 0;
        newItemStorage.countInProgress = false;
        newItemStorage.lastAuditDate = null;

        if (lotNumber != null && expirationDate != null && manufacturerDate != null) {

            newItemStorage.lotNumber = lotNumber;
            newItemStorage.expirationDate = expirationDate;
            newItemStorage.manufacturerDate = manufacturerDate;

        } else if (lotNumber != null && inventoryRecord != null) {

            ItemStorage itemStorageWithSameLotNum = findItemStorageByLotNumber(inventoryRecord, lotNumber);

            if (itemStorageWithSameLotNum != null) {

                newItemStorage.lotNumber = lotNumber;

                if (itemStorageWithSameLotNum.manufacturerDate != null) {
                    newItemStorage.manufacturerDate = itemStorageWithSameLotNum.manufacturerDate;
                }
                if (itemStorageWithSameLotNum.expirationDate != null) {
                    newItemStorage.expirationDate = itemStorageWithSameLotNum.expirationDate;
                }
                if (itemStorageWithSameLotNum.revisedExpirationDate != null) {
                    newItemStorage.revisedExpirationDate = itemStorageWithSameLotNum.revisedExpirationDate;
                }
            } else if (createNewStorageIfLotNumberNotFound) {
                newItemStorage.lotNumber = lotNumber;
            } else {
                throw new ApplicationException(
                        String.format(
                                "Unable to generate new itemStorage. LotNumber %s not found within existing locations of InventoryRecord %s.",
                                lotNumber, inventoryRecord.getId()));
            }
        }
        return newItemStorage;
    }

    ItemStorage generateNewItemStorage(StratificationRef stratificationRef) {
        return generateNewItemStorage(stratificationRef, null, null, null, null, false);
    }


    ItemLocation createNewItemLocation(StorageLocationRef locationRef,
                                       StratificationRef stratificationRef,
                                       boolean isResellable,
                                       boolean isActive,
                                       String lotNumber,
                                       InventoryRecord inventoryRecord,
                                       boolean createNewStorageIfLotNumberNotFound,
                                       boolean addStorage,
                                       boolean isPrimary) {

        ItemLocation itemLocation = new ItemLocation();
        itemLocation.itemLocationIdentifier = stringUtil.getUUID();
        itemLocation.locationRef = locationRef;
        itemLocation.isResaleLocation = isResellable;
        itemLocation.isPrimaryLocation = isPrimary;
        itemLocation.isLocked = false;
        itemLocation.isActive = isActive;
        itemLocation.itemStorage = new ArrayList<>();
        // TODO what, if anything should be included here?

        if (addStorage) {
            ItemStorage newItemStorage;
            if (lotNumber != null && inventoryRecord != null) {
                newItemStorage = generateNewItemStorage(stratificationRef, lotNumber, null, null, inventoryRecord, createNewStorageIfLotNumberNotFound);
            } else {
                newItemStorage = generateNewItemStorage(stratificationRef);
            }
            itemLocation.itemStorage.add(newItemStorage);
        }

        return itemLocation;
    }

    ItemLocation createNewItemLocation(StorageLocationRef locationRef,
                                       StratificationRef stratificationRef,
                                       boolean isResellable,
                                       boolean isActive,
                                       boolean isPrimary) {
        return createNewItemLocation(
                locationRef, stratificationRef, isResellable, isActive, null, null,
                false, true, isPrimary);
    }


    ItemLocation createNewItemLocation(StorageLocationRef locationRef,
                                       String stratificationRefName,
                                       boolean isResellable,
                                       boolean isActive,
                                       boolean isPrimary) {
        StratificationRef stratificationRef = getStratificationRefFromName(stratificationRefName);
        return createNewItemLocation(locationRef, stratificationRef, isResellable, isActive, isPrimary);
    }

    ItemLocation createNewItemLocation(StorageLocationRef locationRef, boolean isPrimary) {
        return createNewItemLocation(locationRef, SERVICEABLE, true, true, isPrimary);
    }

    ItemLocation createNewPrimaryItemLocation(StorageLocationRef locationRef) {
        // Use when creating a new InventoryRecord, creates your initial Primary itemLocation
        return createNewItemLocation(locationRef, true);
    }

    void updateItemLocation(List<ItemLocation> itemLocations, ItemLocation itemLocation) {
        for (ItemLocation loc : itemLocations) {
            if (itemLocation.itemLocationIdentifier.equals(loc.itemLocationIdentifier)) {
                loc.itemLocationIdentifier = itemLocation.itemLocationIdentifier;
                loc.unitOfInventory = itemLocation.unitOfInventory;
                loc.maximumQty = itemLocation.maximumQty;
                loc.isResaleLocation = itemLocation.isResaleLocation;
                loc.isActive = itemLocation.isActive;
                loc.locationRef = itemLocation.locationRef;
                loc.isLocked = itemLocation.isLocked;
                loc.itemStorage = itemLocation.itemStorage;
                loc.isPrimaryLocation = itemLocation.isPrimaryLocation;
                break;
            }
        }
    }

    // todo primary ItemLocation ref saved in record
    void setItemLocationToPrimary(List<ItemLocation> itemLocations, String itemLocationId) {
        for (ItemLocation loc : itemLocations) {
            if (itemLocationId.equals(loc.itemLocationIdentifier) && !loc.isPrimaryLocation) {
                loc.isPrimaryLocation = true;
            } else if (itemLocationId.equals(loc.itemLocationIdentifier) && loc.isPrimaryLocation) {
                loc.isPrimaryLocation = false;
            }
        }
    }

    public InventoryRecord saveItemLocationInfo(String inventoryRecordId, ItemLocation itemLocation) {
        InventoryRecord retval;
        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);

        if (inventoryRecord != null) {
            if (itemLocationExists(inventoryRecord, itemLocation.itemLocationIdentifier)) {
                if (itemLocation.isPrimaryLocation) {
                    inventoryRecord.itemLocations.forEach(item -> {
                        if (item.isPrimaryLocation) {
                            item.isPrimaryLocation = false;
                            updateItemLocation(inventoryRecord.itemLocations, item);
                        }
                    });
                    itemLocation.isPrimaryLocation = true;
                    itemLocation.isResaleLocation = true;
                }
                updateItemLocation(inventoryRecord.itemLocations, itemLocation);
                inventoryRecordDao.setTotalInventoryRecordOnHandQuantity(inventoryRecord);
                retval = inventoryRecordDao.update(inventoryRecord);
            } else {
                throw new ApplicationException(
                        String.format("Unable to update itemLocationId %s within InventoryRecord %s...itemLocation not found.",
                                itemLocation.itemLocationIdentifier, inventoryRecord));
            }
        } else {
            throw new ApplicationException(
                    String.format("Unable to update itemLocationId %s within InventoryRecord %s...InventoryRecord not found.",
                            itemLocation.itemLocationIdentifier, inventoryRecord));
        }
        return retval;
    }

    public InventoryRecord setItemLocationToPrimary(String inventoryRecordId, String itemLocationId) {

        InventoryRecord retval;
        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);

        if (inventoryRecord != null) {
            if (itemLocationExists(inventoryRecord, itemLocationId)) {
                setItemLocationToPrimary(inventoryRecord.itemLocations, itemLocationId);
                inventoryRecordDao.setTotalInventoryRecordOnHandQuantity(inventoryRecord);
                retval = inventoryRecordDao.update(inventoryRecord);
            } else {
                throw new ApplicationException(
                        String.format("Unable to set itemLocationId %s as primaryLocation for InventoryRecord %s...itemLocation not found.",
                                itemLocationId, inventoryRecordId));
            }
        } else {
            throw new ApplicationException(
                    String.format("Unable to set itemLocationId %s as primaryLocation for InventoryRecord %s...InventoryRecord not found.",
                            itemLocationId, inventoryRecordId));
        }
        return retval;
    }

    public InventoryRecord addNewItemLocation(String inventoryRecordId, ItemLocation itemLoc) {
        InventoryRecord retval;
        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);

        if (inventoryRecord != null) {
            if (inventoryRecord.itemLocations == null) {
                inventoryRecord.itemLocations = new ArrayList<>();
            }
            boolean isPrimary = inventoryRecord.itemLocations.isEmpty();
            ItemLocation itemLocation = createNewItemLocation(itemLoc.locationRef, SERVICEABLE,
                    itemLoc.isResaleLocation, itemLoc.isActive, isPrimary);
            if (itemLoc.inventoryTransferDirection != null) {
                itemLocation.inventoryTransferDirection = itemLoc.inventoryTransferDirection;
            }
            inventoryRecord.itemLocations.add(itemLocation);
            inventoryRecordDao.setTotalInventoryRecordOnHandQuantity(inventoryRecord);
            retval = inventoryRecordDao.update(inventoryRecord);
        } else {
            throw new ApplicationException(
                    String.format("Unable to add new itemLocation to InventoryRecord _id of %s. InventoryRecord not found.", inventoryRecordId));
        }
        return retval;
    }

    public InventoryRecord createItemStorage(String inventoryRecordId, String itemLocationId, ItemStorage itemStorage) {


        InventoryRecord retval = null;
        boolean itemLocationFound = false;
        boolean itemStorageCreated = false;

        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);
        if (inventoryRecord == null) {
            throw new ApplicationException(
                    String.format("Unable to create new itemStorage. InventoryRecord _id of %s not found.",
                            inventoryRecordId));
        }

        if (inventoryRecord.itemLocations != null && !inventoryRecord.itemLocations.isEmpty()) {
            for (ItemLocation loc : inventoryRecord.itemLocations) {

                // find the item location within the Inventory Record associated with itemLocationId
                if (itemLocationId.equals(loc.itemLocationIdentifier)) {

                    itemLocationFound = true;

                    // If OK, create a new item storage element within the item location within the Inventory Record
                    if (okToCreateItemStorage(loc.itemStorage, itemStorage)) {

                        if (loc.itemStorage == null) {
                            loc.itemStorage = new ArrayList<>();
                        }

                        if (itemStorage.itemStorageIdentifier == null) {
                            itemStorage.itemStorageIdentifier = stringUtil.getUUID();
                        }

                        loc.itemStorage.add(itemStorage);
                        itemStorageCreated = true;
                    }
                    break;
                }
            }
        }

        if (!itemLocationFound) {
            throw new ApplicationException(
                    String.format(
                            "Unable to add new itemStorage to InventoryRecord. ItemLocation %s not found.",
                            itemLocationId));
        } else if (!itemStorageCreated) {
            throw new ApplicationException("Unable to add new itemStorage. This itemStorage may already exist.");
        }

        // All good! Write DB update
        retval = inventoryRecordDao.update(inventoryRecord);
        return retval;
    }

    public InventoryRecord deleteItemStorage(String inventoryRecordId, String itemLocationId, String itemStorageId) {

        InventoryRecord retval = null;
        boolean itemLocationFound = false;
        ItemStorage itemStorageToRemove = null;
        boolean itemStorageRemoved = false;

        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);
        if (inventoryRecord == null) {
            throw new ApplicationException(
                    String.format("Unable to remove itemStorage. InventoryRecord %s not found.",
                            inventoryRecordId));
        }

        if (inventoryRecord.itemLocations != null && !inventoryRecord.itemLocations.isEmpty()) {
            for (ItemLocation loc : inventoryRecord.itemLocations) {

                // find the item location within the Inventory Record associated with itemLocationId
                if (itemLocationId.equals(loc.itemLocationIdentifier)) {

                    itemLocationFound = true;
                    if (loc.itemStorage != null && !loc.itemStorage.isEmpty()) {
                        for (ItemStorage i : loc.itemStorage) {
                            if (i.itemStorageIdentifier.equals(itemStorageId)) {
                                itemStorageToRemove = i;
                                break;
                            }
                        }
                    }

                    if (itemStorageToRemove != null && okToDeleteItemStorage(loc.itemStorage, itemStorageToRemove)) {
                        loc.itemStorage.remove(itemStorageToRemove);
                        itemStorageRemoved = true;
                    }
                    break;
                }
            }
        }

        // Deal with any failures by throwing ApplicationException
        if (!itemLocationFound) {
            throw new ApplicationException(
                    String.format("Unable to remove itemStorage. Specified itemLocation %s not found.", itemLocationId));
        } else if (itemStorageToRemove == null) {
            throw new ApplicationException(
                    String.format("Unable to remove itemStorage. Specified itemStorage %s not found.", itemStorageId));
        } else if (!itemStorageRemoved) {
            throw new ApplicationException(
                    String.format("Unable to remove itemStorage. Specified itemStorage %s may contain quantity or may be the last %s itemStorage in this itemLocation.",
                            itemStorageId, SERVICEABLE));
        }
        // All good! Write to DB
        retval = inventoryRecordDao.update(inventoryRecord);
        return retval;
    }

    public InventoryRecord updateItemStorage(String inventoryRecordId, String itemLocationId, ItemStorage itemStorage) {

        InventoryRecord retval = null;
        boolean itemLocationFound = false;
        boolean itemStorageFound = false;

        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);
        if (inventoryRecord == null) {
            throw new ApplicationException(
                    String.format("Unable to update itemStorage. InventoryRecord %s not found.", inventoryRecordId));
        }

        if (inventoryRecord.itemLocations != null && !inventoryRecord.itemLocations.isEmpty()) {
            for (ItemLocation loc : inventoryRecord.itemLocations) {

                if (itemLocationId.equals(loc.itemLocationIdentifier)) {

                    itemLocationFound = true;

                    if (loc.itemStorage != null || !loc.itemStorage.isEmpty()) {

                        for (ItemStorage i : loc.itemStorage) {

                            if (i.itemStorageIdentifier.equals(itemStorage.itemStorageIdentifier)) {
                                itemStorageFound = true;
                                i.manufacturerDate = itemStorage.manufacturerDate;
                                i.expirationDate = itemStorage.expirationDate;
                                i.revisedExpirationDate = itemStorage.revisedExpirationDate;
                                i.onHandQty = itemStorage.onHandQty;
                                i.inPickQty = itemStorage.inPickQty;
                                i.lastAuditDate = itemStorage.lastAuditDate;
                                i.stratificationRef = itemStorage.stratificationRef;
                                i.lotNumber = itemStorage.lotNumber;
                                i.updatedDate = new Date();
                                i.updatedBy = getCurrentUser().fullName;
                                break;
                            }
                        }
                    }
                    break;
                }
            }
        }
        // Deal with any failures by throwing ApplicationException
        if (!itemLocationFound) {
            throw new ApplicationException(
                    String.format(
                            "Unable to update itemStorage. Specified itemLocation %s not found.", itemLocationId));
        } else if (!itemStorageFound) {
            throw new ApplicationException(
                    String.format(
                            "Unable to update itemStorage. Specified itemStorage %s not found.", itemStorage.itemStorageIdentifier));
        }
        // All good! Write to DB
        retval = inventoryRecordDao.update(inventoryRecord);
        return retval;
    }

    public InventoryRecord setInventoryRecordStatus(boolean activeStatus, InventoryRecord record) {
        InventoryRecord persistedRecord = this.inventoryRecordDao.findById(record.getId());
        if (!Objects.isNull(persistedRecord)) {
            persistedRecord.recordStatus = activeStatus ? EInventoryRecordStatus.ACTIVE : EInventoryRecordStatus.INACTIVE;
            this.inventoryRecordDao.update(persistedRecord);
        } else {
            throw new ApplicationException("Inventory Record not found");
        }

        return persistedRecord;
    }


    public Integer deleteInventoryRecord(String inventoryRecordId) {

        Integer ret = 0;
        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);

        if (inventoryRecord != null) {
            if (!this.inventoryRecordHasQuantity(inventoryRecord)) {
                inventoryRecordDao.delete(inventoryRecord);
            } else {
                throw new ApplicationException(
                        String.format(
                                "Unable to delete InventoryRecord with _id of %s. This record has quantity greater than 0 (onHandQty, inPickQty, or inPutQty).", inventoryRecordId)
                );
            }
        } else {
            throw new ApplicationException(
                    String.format("Unable to delete InventoryRecord with _id of %s. InventoryRecord not found.", inventoryRecordId));
        }
        return ret;
    }

    public Integer deleteInventoryRecordForAssemblage(String inventoryRecordId) {
        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);
        if (inventoryRecord != null) {
            inventoryRecordDao.delete(inventoryRecord);
        } else {
            throw new ApplicationException(
                    String.format("Unable to delete InventoryRecord with _id of %s. InventoryRecord not found.", inventoryRecordId));
        }
        return 0;
    }

    public InventoryRecord removeItemLocation(String inventoryRecordId, String itemLocationId) {

        InventoryRecord retval;
        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);

        if (inventoryRecord != null) {

            if (okToDeleteItemLocation(inventoryRecord, itemLocationId)) {

                ItemLocation itemLocationToDelete = new ItemLocation();

                for (ItemLocation loc : inventoryRecord.itemLocations) {
                    if (loc.itemLocationIdentifier.equals(itemLocationId)) {
                        itemLocationToDelete = loc;
                    }
                }
                inventoryRecord.itemLocations.remove(itemLocationToDelete);
                inventoryRecordDao.setTotalInventoryRecordOnHandQuantity(inventoryRecord);
                retval = inventoryRecordDao.update(inventoryRecord);
            } else {
                throw new ApplicationException(
                        String.format("Unable to delete itemLocationId %s from InventoryRecord _id of %s. This itemLocation cannot be deleted.", itemLocationId, inventoryRecordId));
            }
        } else {
            throw new ApplicationException(
                    String.format("Unable to delete itemLocationId %s from InventoryRecord _id of %s. InventoryRecord not found.", itemLocationId, inventoryRecordId));
        }

        return retval;
    }

    InventorySystem deriveInventoryOwnerFromDueIn(DueIn dueIn) {
        InventorySystem retval = null;
        BuyerRef buyerRef = dueIn.buyerRef;

        if (buyerRef != null) {
            String currentNodeId = buyerRef.currentNodeRef.id;
            if (currentNodeId != null) {
                retval = storageManager.getInventorySystemByCurrentNodeId(currentNodeId);
            }
        }
        if (retval == null) {
            throw new ApplicationException(
                    String.format(
                            "Unable to derive buyer InventoryOwner from DueIn %s. Either the DueIn.buyerRef is invalid, or corresponding InventoryOwner could not be found.",
                            dueIn.getId()));
        }
        return retval;
    }

    InventoryRecord generateRecordFromAudit(InventorySystem inventorySystem, InventoryAuditCount auditCount) {
        InventoryRecord inventoryRecord = new InventoryRecord();

        // Populate inventoryOwnerRef

        inventoryRecord.inventorySystemRef = inventorySystem.getRef();

        // Populate defaultSupplierRef
        SellerRef defaultSellerRef = new SellerRef();
        defaultSellerRef.id = "58dea102a1e774d7a40504ef";           // TODO: Get the information from seller?
        defaultSellerRef.sellerName = "AMERISOURCEBERGEN";
        inventoryRecord.sellerRef = defaultSellerRef;

        // Populate other fields
        // TODO replace with item
        inventoryRecord.itemRef.enterpriseProductIdentifier = auditCount.product.enterpriseProductIdentifier;
        inventoryRecord.movingAverageCost = auditCount.unitOfInventoryPrice;
        inventoryRecord.unitOfInventory = auditCount.unitOfInventory;

        InventoryPlanning inventoryPlanning = new InventoryPlanning();

        inventoryPlanning.currentLevelType = inventorySystem.defaultLevelingType;
        inventoryPlanning.levelingMethod = inventorySystem.defaultLevelingMethod;


        inventoryRecord.setQueuedForPickQty(0);
        inventoryRecord.setQueuedForPutQty(0);

        // Populate itemLocations using location ref from audit count
        List<ItemLocation> itemLocations = new ArrayList<>();
        itemLocations.add(createNewPrimaryItemLocation(auditCount.locationRef));
        inventoryRecord.itemLocations = itemLocations;

        return inventoryRecord;
    }

    InventoryRecord generateRecordFromOffer(InventorySystem inventorySystem, Offer offer) {
        InventoryRecord inventoryRecord = new InventoryRecord();

        // Populate inventoryOwnerRef
        inventoryRecord.inventorySystemRef = inventorySystem.getRef();

        // Populate defaultSupplierRef
        SellerRef defaultSellerRef = new SellerRef();
        defaultSellerRef.id = "58dea102a1e774d7a40504ef";           // TODO: Get the information from seller?
        defaultSellerRef.sellerName = "AMERISOURCEBERGEN";
        inventoryRecord.sellerRef = defaultSellerRef;

        // Populate other fields
        // TODO replace product use Item?
        inventoryRecord.itemRef.enterpriseProductIdentifier = offer.product.enterpriseProductIdentifier;
        inventoryRecord.movingAverageCost = offer.price;   //TODO: Update this when Offer.price is switched to MonetaryValue
        // inventoryRecord.unitOfInventory = offer.packageUnitData;

        inventoryRecord.setQueuedForPickQty(0);
        inventoryRecord.setQueuedForPutQty(0);

        InventoryPlanning inventoryPlanning = new InventoryPlanning();

        inventoryPlanning.currentLevelType = inventorySystem.defaultLevelingType;
        inventoryPlanning.levelingMethod = inventorySystem.defaultLevelingMethod;


        // Populate itemLocations, including initial default itemLocation with storageArea
        List<ItemLocation> itemLocations = new ArrayList<>();
        itemLocations.add(createNewPrimaryItemLocation(inventorySystem.defaultLocationRef));
        inventoryRecord.itemLocations = itemLocations;

        return inventoryRecord;
    }

    public InventoryRecord createInventoryFromAudit(String currentNodeId, InventoryAuditCount auditCount) {

        InventoryRecord retval;
        InventorySystem inventorySystem = storageManager.getStorageInventorySystemByCurrentNodeId(currentNodeId);
        InventoryAuditCount inventoryAuditCount = inventoryAuditCountDao.findById(auditCount.getId());

        if (inventorySystem != null) {
            String enterpriseProductIdentifier = auditCount.itemId;

            // Check if the Product exists for the inventory owner.
            // If exists, then return the InventoryRecord.  If not, create/persist new InventoryRecord and return it.
            InventoryRecord inventoryRecord = this.getRecordByInvOwnerAndEnterpriseProductId(currentNodeId, enterpriseProductIdentifier);

            if (inventoryRecord == null) {
                inventoryRecord = generateRecordFromAudit(inventorySystem, inventoryAuditCount);
                retval = inventoryRecordDao.insert(inventoryRecord);

                // Update audit count with inventory record storage information
                inventoryAuditCount.inventoryRecordId = inventoryRecord.getId();
                inventoryAuditCount.itemLocationId = inventoryRecord.itemLocations.get(0).itemLocationIdentifier;
                inventoryAuditCount.itemStorageId = inventoryRecord.itemLocations.get(0).itemStorage.get(0).itemStorageIdentifier;
                inventoryAuditCountDao.update(inventoryAuditCount);
            } else {
                // Check if record contains same location as in audit. Add new itme location if location does not exist
                Boolean found = false;
                for (ItemLocation itemLocation : inventoryRecord.itemLocations) {
                    if (itemLocation.locationRef.id.equals(inventoryAuditCount.locationRef.id)) {
                        inventoryAuditCount.inventoryRecordId = inventoryRecord.getId();
                        inventoryAuditCount.itemLocationId = inventoryRecord.itemLocations.get(0).itemLocationIdentifier;
                        inventoryAuditCount.itemStorageId = inventoryRecord.itemLocations.get(0).itemStorage.get(0).itemStorageIdentifier;
                        inventoryAuditCountDao.update(inventoryAuditCount);
                        found = true;
                        break;
                    }
                }

                if (!found) {
                    ItemLocation newItemLocation = createNewItemLocation(inventoryAuditCount.locationRef, true);
                    inventoryRecord.itemLocations.add(newItemLocation);
                    retval = inventoryRecordDao.update(inventoryRecord);

                    inventoryAuditCount.inventoryRecordId = inventoryRecord.getId();
                    inventoryAuditCount.itemLocationId = newItemLocation.itemLocationIdentifier;
                    inventoryAuditCount.itemStorageId = newItemLocation.itemStorage.get(0).itemStorageIdentifier;
                    inventoryAuditCountDao.update(inventoryAuditCount);
                } else {
                    retval = inventoryRecord;
                }
            }
        } else {
            throw new ApplicationException(
                    String.format("Unable to find InventoryOwner corresponding to currentOrgId %s specified in call.", currentNodeId));
        }

        return retval;
    }

    public InventoryRecord createRecordFromCatalog(String currentNodeId, Offer offerRecord) {

        InventoryRecord retval;
        InventorySystem inventorySystem = storageManager.getStorageInventorySystemByCurrentNodeId(currentNodeId);

        if (inventorySystem != null) {
            String enterpriseProductIdentifier = offerRecord.enterpriseProductIdentifier;

            // Check if the Product exists for the inventory owner.
            // If exists, then return the InventoryRecord.  If not, create/persist new InventoryRecord and return it.
            InventoryRecord inventoryRecord = getRecordByInvOwnerAndEnterpriseProductId(currentNodeId, enterpriseProductIdentifier);

            if (inventoryRecord == null) {
                inventoryRecord = generateRecordFromOffer(inventorySystem, offerRecord);
                retval = inventoryRecordDao.insert(inventoryRecord);
            } else {
                retval = inventoryRecord;
            }
        } else {
            throw new ApplicationException(
                    String.format("Unable to find InventoryOwner corresponding to currentOrgId %s specified in call.", currentNodeId));
        }

        return retval;
    }

    boolean processReceiptManifest(ManifestDetail manifest, InventoryRecord inventoryRecord) {

        boolean manifestItemProcessed = false;

        if (Objects.isNull(inventoryRecord.itemLocations)) {
            inventoryRecord.itemLocations = new ArrayList<>();
        }
        if (inventoryRecord.itemLocations.isEmpty()) {
            inventoryRecord.itemLocations.add(createNewItemLocation(manifest.inventoryLocationRef,
                    manifest.stratification.getRef(), true, true,
                    manifest.lotNumber, inventoryRecord, false, false, true));
            inventoryRecord = inventoryRecordDao.update(inventoryRecord);
        }

        if (!this.recordHasManifestItemLocation(manifest, inventoryRecord)) {
            inventoryRecord = this.addNewItemLocation(inventoryRecord, manifest);
        }


        for (ItemLocation itemLocation : inventoryRecord.itemLocations) {

            if (itemLocation.locationRef.id.equals(manifest.inventoryLocationRef.id)) {

                if (itemLocation.itemStorage != null && !itemLocation.itemStorage.isEmpty()) {
                    for (ItemStorage storage : itemLocation.itemStorage) {
                        if (manifest.lotNumber != null) {
                            if (storage.stratificationRef.id.equals(manifest.stratification.getId())
                                    && storage.lotNumber != null && storage.lotNumber.equals(manifest.lotNumber)) {
                                storage.onHandQty += manifest.quantity;
                                storage.updatedDate = new Date();
                                storage.updatedBy = getCurrentUser().fullName;
                                storage.manufacturerDate = manifest.manufacturerDate;
                                storage.lotNumber = manifest.lotNumber;
                                storage.expirationDate = manifest.expirationDate;
                                inventoryRecordDao.update(inventoryRecord);
                                manifestItemProcessed = true;
                                break;
                            }
                        } else {
                            if ((storage.stratificationRef.id.equals(manifest.stratification.getId())) && storage.lotNumber == null) {
                                storage.onHandQty += manifest.quantity;
                                storage.updatedDate = new Date();
                                storage.updatedBy = getCurrentUser().fullName;
                                inventoryRecordDao.update(inventoryRecord);
                                manifestItemProcessed = true;
                                break;
                            }
                        }
                    }

                    if (!manifestItemProcessed) {
                        ItemStorage storage;
                        // This check identifies cases where an unallocated ItemLocation was created in the UI, but
                        // not assigend to an inventory item.  This is done in order to avoid the creation of an
                        // empty (zero quantity) itemStorage record
                        storage = this.findItemStorageByLocationRefNameAndStratificationName(inventoryRecord, manifest);

                        if (storage != null) {
                            storage.lotNumber = manifest.lotNumber;
                            storage.manufacturerDate = manifest.manufacturerDate;
                            storage.onHandQty = manifest.quantity;
                            storage.expirationDate = manifest.expirationDate;
                            inventoryRecordDao.update(inventoryRecord);
                            manifestItemProcessed = true;

                        } else {
                            StratificationRef stratificationRef = getStratificationRefFromName(manifest.stratification.name);
                            storage = generateNewItemStorage(stratificationRef);
                            storage.onHandQty += manifest.quantity;
                            storage.manufacturerDate = manifest.manufacturerDate;
                            storage.lotNumber = manifest.lotNumber;
                            storage.expirationDate = manifest.expirationDate;
                            itemLocation.itemStorage.add(storage);
                            inventoryRecordDao.update(inventoryRecord);
                            manifestItemProcessed = true;
                        }
                    }
                } else {
                    ItemStorage storage = generateNewItemStorage(manifest.stratification.getRef());
                    storage.onHandQty += manifest.quantity;
                    storage.manufacturerDate = manifest.manufacturerDate;
                    storage.lotNumber = manifest.lotNumber;
                    storage.expirationDate = manifest.expirationDate;
                    itemLocation.itemStorage.add(storage);
                    inventoryRecordDao.update(inventoryRecord);
                    manifestItemProcessed = true;
                }
                break;
            }
        }
        return manifestItemProcessed;
    }

    public InventoryRecord createInventoryFromReceipt(Receipt receipt) {

        InventoryRecord updatedRecord = null;  // Will return null if InventoryRecord not found
        Integer totalManifestQuantity = 0;
        InventorySystem inventorySystem = deriveInventoryOwnerFromDueIn(receipt.dueIn);
        String enterpriseProductIdentifier = receipt.dueIn.catalog.itemRef.enterpriseProductIdentifier;

        // Check if the Product exists for the inventory owner.
        InventoryRecord inventoryRecord = getRecordByInvOwnerAndEnterpriseProductId(inventorySystem.nodeRef.id, enterpriseProductIdentifier);
        if (inventoryRecord != null) {
            updatedRecord = updateInventoryRecordFromReceipt(receipt, totalManifestQuantity, inventoryRecord);
            return updatedRecord;
        } else {
            receipt.userRef = requestData.getCurrentUserRef();
            receipt.createdDate = new Date();

            InventoryRecord createdRecord = null;  // Will return null if InventoryRecord not found
            createdRecord = addInventoryRecordFromReceipt(receipt, totalManifestQuantity, inventorySystem);

            return createdRecord;
        }

    }
            /*{
            return businessEventProcessor.handleEvent(this, businessEvent -> {
                businessEvent.microservice = EMicroservice.Inventory;
                businessEvent.businessEventType = EBusinessEventType.INVENTORY_RECORD_UPDATE;
                receipt.userRef = requestData.getCurrentUserRef();
                receipt.createdDate = new Date();

                InventoryRecord createdRecord = null;  // Will return null if InventoryRecord not found
                createdRecord = addInventoryRecordFromReceipt(receipt, totalManifestQuantity, inventorySystem);

                createdRecord = updateBusinessEvent(createdRecord, receipt, "Inventory Recorded created from Receipt", businessEvent);
                return createdRecord;
            });
        }
    }*/

    public InventoryRecord updateInventoryRecordFromReceipt(Receipt receipt, Integer totalManifestQuantity, InventoryRecord inventoryRecord) {
            InventoryRecord updatedRecord = this.processReceiptInventoryRecord(receipt, totalManifestQuantity, inventoryRecord);
            receipt.userRef = requestData.getCurrentUserRef();
            receipt.createdDate = new Date();
            return inventoryRecordDao.update(updatedRecord);
        }

      /*  return businessEventProcessor.handleEvent(this, businessEvent -> {
            InventoryRecord updatedRecord = this.processReceiptInventoryRecord(receipt, totalManifestQuantity, inventoryRecord);
            businessEvent.microservice = EMicroservice.Inventory;
            businessEvent.businessEventType = EBusinessEventType.INVENTORY_RECORD_UPDATE;
            receipt.userRef = requestData.getCurrentUserRef();
            receipt.createdDate = new Date();

            updatedRecord = updateBusinessEvent(updatedRecord, receipt, "Inventory Recorded updated from Receipt", businessEvent);
            return inventoryRecordDao.update(updatedRecord);
        });
    }*/

    private InventoryRecord addNewItemLocation(InventoryRecord inventoryRecord, ManifestDetail manifest) {

        ItemLocation newItemLocation = getPrimaryItemLocation(inventoryRecord);
        if (Objects.isNull(newItemLocation)) {
            newItemLocation = createNewPrimaryItemLocation(manifest.inventoryLocationRef);
        } else {
            newItemLocation = createNewItemLocation(manifest.inventoryLocationRef, false);
        }
        inventoryRecord.itemLocations.add(newItemLocation);
        return this.inventoryRecordDao.update(inventoryRecord);
    }

    private InventoryRecord addInventoryRecordFromReceipt(Receipt receipt, Integer totalManifestQuantity, InventorySystem inventorySystem) {
        InventoryRecord inventoryRecord = this.createEmptyInventoryRecord(receipt.dueIn.catalog, inventorySystem.getRef());

        return processReceiptInventoryRecord(receipt, totalManifestQuantity, inventoryRecord);
    }

    private InventoryRecord processReceiptInventoryRecord(Receipt receipt, Integer totalManifestQuantity, InventoryRecord inventoryRecord) {
        String unableToProcessManifestItemMessage = "Unable to process Manifest item Lot Number %s Location %s";
        List<String> processingErrors = new ArrayList<>();
        List<String> locationNames = new ArrayList<>();
        Integer manifestSum = 0;
        if (receipt.manifestItems != null && !receipt.manifestItems.isEmpty()) {

            for (ManifestDetail manifest : receipt.manifestItems) {
                if (!processReceiptManifest(manifest, inventoryRecord)) {
                    processingErrors.add(String.format(unableToProcessManifestItemMessage, manifest.lotNumber, manifest.inventoryLocationRef.name));
                }
                locationNames.add(manifest.inventoryLocationRef.name);
                manifestSum += manifest.quantity;
            }
        } else {
            throw new ApplicationException(
                    "Cannot create Inventory from Receipt. Receipt.manifestItems not provided.");
        }

        if (!processingErrors.isEmpty()) {
            // should we do something about this...?
            StringBuilder sb = new StringBuilder();
            processingErrors.forEach(error -> {
                sb.append(error);
            });
            throw new ApplicationException(sb.toString());
        }

        // Update leadtime, if it is a complete receipt.
        if ((!totalManifestQuantity.equals(0) && totalManifestQuantity.equals(receipt.dueIn.quantity)) ||
                (totalManifestQuantity.equals(0) && !manifestSum.equals(0) && manifestSum.equals(receipt.dueIn.quantity))) {
            for (String name: locationNames) {
                String locationId = getLocationIdToUpdate(name, inventoryRecord);
                planningManager.updateLeadTime(inventoryRecord.getId(), locationId, receipt.dueIn.createdDate);
            }
        }
        return inventoryRecord;
    }

    private String getLocationIdToUpdate(String locationName, InventoryRecord record) {
        String locationId = "";
        for (ItemLocation itemLocation : record.itemLocations) {
            if (itemLocation.locationRef.name.equalsIgnoreCase(locationName)) {
                locationId = itemLocation.itemLocationIdentifier;
                break;
            }
        }
        return locationId;
    }


    private boolean recordHasManifestItemLocation(ManifestDetail manifestDetail, InventoryRecord inventoryRecord) {
        Predicate<ItemLocation> locationFilter = itemLocation -> manifestDetail.inventoryLocationRef.id.equals(itemLocation.locationRef.id);
        return inventoryRecord.itemLocations.stream().anyMatch(locationFilter);
    }


    public List<InventoryRecord> createInventoryFromReceipts(List<Receipt> receipts) {

        List<InventoryRecord> inventoryRecords = new ArrayList<>();
        Integer totalReceiptsProcessed = 0;
        Integer inventoryRecordsUpdated = 0;

        try {
            for (Receipt receipt : receipts) {
                InventoryRecord inventoryRecord = createInventoryFromReceipt(receipt);
                if (inventoryRecord != null) {
                    inventoryRecords.add(inventoryRecord);
                    inventoryRecordsUpdated++;
                }
                totalReceiptsProcessed++;
            }
        } catch (ApplicationException e) {
            throw new ApplicationException(
                    e.getMessage() +
                            String.format(
                                    " Prior to Exception, %d Receipts were processed, out of which %d InventoryRecords were updated.",
                                    totalReceiptsProcessed, inventoryRecordsUpdated));
        }
        return inventoryRecords;
    }

    public Integer getStratificationQty(String inventoryRecordId,
                                        String locationId,
                                        String stratificationName) {

        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);

        Integer returnValue = 0;

        for (ItemLocation location : inventoryRecord.itemLocations) {
            if (location.itemLocationIdentifier.equals(locationId)) {
                for (ItemStorage storage : location.itemStorage) {
                    if (storage.stratificationRef.name.equals(stratificationName)) {
                        returnValue = returnValue + storage.onHandQty;
                    }
                }
            }
        }

        return returnValue;
    }

    public List<InventoryRecord> getRecordsForMultipleOrgs(List<String> orgIds) {

        List<InventoryRecord> items = null;

        items = inventoryRecordDao.getRecordsByOrgIds(orgIds);
        for (InventoryRecord item : items) {
            this.inventoryRecordDao.setTotalInventoryRecordOnHandQuantity(item);

        }
        return items;
    }

    public List<InventoryRecord> getAllInventoryRecords() {

        List<InventoryRecord> inventoryRecords = new ArrayList<>();

        List<InventorySystem> owners = inventorySystemDao.findAll();


        for (InventorySystem owner : owners) {
            List<InventoryRecord> items = new ArrayList<>();
            items = inventoryRecordDao.getRecordsByOrgId(owner.nodeRef.id);
            if (!Objects.isNull(items)) {
                for (InventoryRecord item : items) {
                    this.inventoryRecordDao.setTotalInventoryRecordOnHandQuantity(item);
                    inventoryRecords.add(item);
                }
            }
        }

        return inventoryRecords;
    }

    // TODO review - primary is now an itemLocation Ref in record - logic changed to accomodate
    public List<PickDetails> updateInPickQty(String inventoryRecordId, Integer inPickQty
            , String fulfillmentRefId, String dueoutId, Boolean isBackOrderRelease, String buyerName, String documentNumber) {
        // Get the inventory record..
        InventoryRecord invRecord = inventoryRecordDao.findById(inventoryRecordId);

        // Get the list of locations in the inventory record.
        List<ItemLocation> itemLocations = invRecord.itemLocations;
        List<PickDetails> pickDetailsList = new ArrayList<>();

        // Set total to track as we go through itemLocations
        int inPickRemainingQty = inPickQty < 0 ? 0 : inPickQty;
        boolean primaryLocationUsed = false;
        int iteration = 0;
        while (inPickRemainingQty > 0 && iteration < itemLocations.size()) {
            // Pick from primaryLocation Serviceable itemStorage first
            for (ItemLocation itemLoc1 : itemLocations) {
                iteration++;
                if (itemLoc1.isLocked || inPickRemainingQty < 1)
                    continue;
                boolean isPrimaryItemLocation = itemLoc1.isPrimaryLocation;
                if ((isPrimaryItemLocation && itemLoc1.isActive && !primaryLocationUsed) || (!isPrimaryItemLocation
                        && itemLoc1.isActive && primaryLocationUsed)) {
                    if (!isPrimaryItemLocation && !itemLoc1.isResaleLocation)
                        continue;
                    List<ItemStorage> primaryStorages = itemLoc1.itemStorage;
                    if (isPrimaryItemLocation) {
                        iteration = 1;
                        primaryLocationUsed = true;
                    }
                    if (primaryStorages != null) {
                        for (ItemStorage ps : primaryStorages) {
                            if (ps.stratificationRef.name.equals(SERVICEABLE)) {

                                int primaryLocationAvailableQty = ps.onHandQty - ps.inPickQty;

                                if (primaryLocationAvailableQty > 0) {
                                    Date updatedDate = new Date();
                                    int primaryQtyToPick = Math.min(primaryLocationAvailableQty, inPickQty);
                                    ps.inPickQty += primaryQtyToPick;
                                    if (ps.inPickQty < 0) {
                                        ps.inPickQty = 0;
                                    }
                                    ps.updatedDate = updatedDate;
                                    ps.updatedBy = getCurrentUser().fullName;
                                    int queuedForPick = invRecord.getQueuedForPickQty();
                                    queuedForPick -= primaryQtyToPick;
                                    invRecord.setQueuedForPickQty(queuedForPick);

                                    inPickRemainingQty -= primaryQtyToPick;

                                    PickDetails newPickDetails = new PickDetails();
                                    newPickDetails.pickDetailId = stringUtil.getUUID();
                                    newPickDetails.enterpriseProductIdentifier = invRecord.itemRef.enterpriseProductIdentifier;
                                    newPickDetails.inventoryRecordId = inventoryRecordId;
                                    newPickDetails.itemId = invRecord.itemRef.getId();
                                    newPickDetails.itemDescription = invRecord.itemRef.shortItemDescription;
                                    newPickDetails.locationName = itemLoc1.locationRef != null ? itemLoc1.locationRef.hierarchy : "";
                                    newPickDetails.itemLocationId = itemLoc1.itemLocationIdentifier;
                                    newPickDetails.fulfillmentRefId = fulfillmentRefId;
                                    newPickDetails.inPickQty = inPickQty;
                                    newPickDetails.quantityPicked = primaryQtyToPick;
                                    newPickDetails.discrepancyQty = 0;
                                    newPickDetails.dueoutId = dueoutId;
                                    newPickDetails.fulfillmentPrice = invRecord.movingAverageCost;
                                    newPickDetails.unitOfFulfillment = invRecord.unitOfInventory.name;
                                    newPickDetails.unitOfFulfillmentQty = invRecord.unitOfInventory.packageBase.qty;
                                    newPickDetails.itemStorageId = ps.itemStorageIdentifier;
                                    newPickDetails.lotNumber = ps.lotNumber;
                                    newPickDetails.manufacturerDate = ps.manufacturerDate;
                                    newPickDetails.expirationDate = ps.expirationDate;
                                    newPickDetails.revisedExpirationDate = ps.revisedExpirationDate;
                                    newPickDetails.locationRef = itemLoc1.locationRef;
                                    newPickDetails.buyerName = buyerName;
                                    newPickDetails.documentNumber = documentNumber;
                                    newPickDetails.isBackOrderRelease = isBackOrderRelease != null ? isBackOrderRelease : Boolean.FALSE;
                                    pickDetailsList.add(newPickDetails);
                                }
                                break;
                            }
                        }
                    }
                }
            }
        }
        // Next, if more needed, pick from non-primary itemLocation(s) -- To be coded.
        // Removed the duplicate code same loop can be used
        //create new picklist with the new locaiton and decrement the balance qty everytime in the loop.

        if (inPickRemainingQty > 0) {
            throw new ApplicationException(
                    String.format("Unable to update inPickQty by %d for InventoryRecord id of %s. Insufficient onHandQty.", inPickQty, invRecord.getId()));
        }

        // All good, no exceptions, update InventoryRecord and return the pickList
        inventoryRecordDao.update(invRecord);


        return pickDetailsList;
    }


    public List<InventoryRecord> getRecordsByProduct(String enterpriseProductIdentifier) {

        List<InventoryRecord> inventoryRecords = inventoryRecordDao.getRecordsByProduct(enterpriseProductIdentifier);
        return inventoryRecords;
    }

    public Integer updateBalanceQty(String inventoryRecordId, String itemLocationId, Integer inPickQty,
                                    Integer quantityPicked) {
        Integer ret = 0;
        ItemLocation loc = null;
        List<ItemStorage> storages = null;

        InventoryRecord invRecord = inventoryRecordDao.findById(inventoryRecordId);
        List<ItemLocation> itemLocations = invRecord.itemLocations;
        for (int i = 0; i < itemLocations.size(); i++) {
            loc = itemLocations.get(i);

            if (loc.itemLocationIdentifier.equals(itemLocationId)) {
                storages = loc.itemStorage;
                for (int j = 0; j < storages.size(); j++) {
                    ItemStorage storagerecord = storages.get(j);
                    if (storagerecord.stratificationRef.name.equals(SERVICEABLE)) {
                        // Set inPickqty to 0 in the inventoryRecord and create BO dueouts.
                        storagerecord.inPickQty = 0;
                        storagerecord.onHandQty -= quantityPicked;
                    }
                }
                ItemLocation newLocation = itemLocations.get(i);
                newLocation.itemStorage = storages;
                newLocation.isLocked = quantityPicked < inPickQty;
                itemLocations.remove(i);

                itemLocations.add(newLocation);
            }

            invRecord.itemLocations = itemLocations;
            inventoryRecordDao.update(invRecord);

        }
        return ret;
    }

    public Integer lockAllStorageRecordsForLocation(String inventoryLocationId) {
        return updateIsLockedForAllStorageRecordsForLocation(inventoryLocationId, true);
    }

    public Integer unlockAllStorageRecordsForLocation(String inventoryLocationId) {
        return updateIsLockedForAllStorageRecordsForLocation(inventoryLocationId, false);
    }

    Integer updateIsLockedForAllStorageRecordsForLocation(String inventoryLocationId, Boolean isLocked) {
        Integer ret = 0;

        List<InventoryRecord> inventoryRecords = inventoryRecordDao.getInventoryRecordsByLocation(inventoryLocationId);

        for (InventoryRecord inventoryRecord : inventoryRecords) {
            List<ItemLocation> itemLocations = inventoryRecord.itemLocations;
            for (ItemLocation itemLocation : itemLocations) {
                if (itemLocation.locationRef.id.equals(inventoryLocationId)) {
                    itemLocation.isLocked = isLocked;
                    break;
                }
            }
            inventoryRecord.itemLocations = itemLocations;
            inventoryRecordDao.update(inventoryRecord);
        }

        return ret;
    }

    public Integer lockAllStorageRecordsForAudit(AuditRecord auditRecord) {
        Integer ret = 0;

        List<ItemStorage> storages = null;

        // Get the Inventory record information by passing the InventoryRecordId...
        InventoryRecord invRecord = inventoryRecordDao.findById(auditRecord.inventoryRecordId);
        // Get the list of Locations in the inventory record...
        List<ItemLocation> itemLocations = invRecord.itemLocations;

        for (int i = 0; i < itemLocations.size(); i++) {
            if (itemLocations.get(i).itemLocationIdentifier.equals(auditRecord.itemLocationId)) {
                storages = itemLocations.get(i).itemStorage;

                for (int j = 0; j < storages.size(); j++) {
                    ItemStorage storagerecord = storages.get(j);
                    if (storagerecord.itemStorageIdentifier.equals(auditRecord.itemStorageId)) {

                        ItemStorage newStorage = storagerecord;

                        newStorage.countInProgress = true;
                        newStorage.updatedDate = new Date();
                        newStorage.updatedBy = getCurrentUser().fullName;
                        // remove the old item from the list and add new item...
                        storages.remove(j);

                        storages.add(newStorage);
                    }
                }
                ItemLocation newLocation = itemLocations.get(i);

                newLocation.itemStorage = storages;
                newLocation.isLocked = isItemLocationLocked(newLocation);

                itemLocations.remove(i);

                itemLocations.add(newLocation);
            }
        }

        invRecord.itemLocations = itemLocations;
        inventoryRecordDao.update(invRecord);

        return ret;
    }

    public Integer unlockStorageRecord(String inventoryRecordId, String itemLocationId, String itemStorageId, Boolean isCountDone) {
        Integer ret = 0;

        List<ItemStorage> storages = null;

        // Get the Inventory record information by passing the InventoryRecordId...
        InventoryRecord invRecord = inventoryRecordDao.findById(inventoryRecordId);
        // Get the list of Locations in the inventory record...
        List<ItemLocation> itemLocations = invRecord.itemLocations;

        for (int i = 0; i < itemLocations.size(); i++) {
            if (itemLocations.get(i).itemLocationIdentifier.equals(itemLocationId)) {
                storages = itemLocations.get(i).itemStorage;

                for (int j = 0; j < storages.size(); j++) {
                    ItemStorage storagerecord = storages.get(j);
                    if (storagerecord.itemStorageIdentifier.equals(itemStorageId)) {

                        ItemStorage newStorage = storagerecord;

                        newStorage.countInProgress = false;
                        newStorage.updatedDate = new Date();
                        newStorage.updatedBy = getCurrentUser().fullName;

                        // If count is done, update last audit date
                        if (isCountDone) {
                            newStorage.lastAuditDate = new Date();
                        }

                        // remove the old item from the list and add new item...
                        storages.remove(j);

                        storages.add(newStorage);
                    }
                }
                ItemLocation newLocation = itemLocations.get(i);

                newLocation.itemStorage = storages;
                newLocation.isLocked = isItemLocationLocked(newLocation);

                itemLocations.remove(i);

                itemLocations.add(newLocation);
            }
        }

        invRecord.itemLocations = itemLocations;
        inventoryRecordDao.update(invRecord);

        return ret;
    }

    private Boolean isItemLocationLocked(ItemLocation newLocation) {
        // Item location is locked if at least 1 item storage is in count
        List<ItemStorage> itemStorages = newLocation.itemStorage;
        Boolean isLocked = false;

        for (ItemStorage itemStorage : itemStorages) {
            if (itemStorage.countInProgress) {
                isLocked = true;
            }
        }

        return isLocked;
    }

    public InventoryRecord getRecordByOwnerAndProduct(String currentNodeId, String enterpriseProductIdentifier) {
        InventoryRecord retval = null;
        InventorySystem inventorySystem = storageManager.getStorageInventorySystemByCurrentNodeId(currentNodeId);

        if (inventorySystem != null) {
            // Check if the Product exists for the inventory owner.
            // If exists, then return the InventoryRecord.  If not, create/persist new InventoryRecord and return it.
            InventoryRecord inventoryRecord = getRecordByInvOwnerAndEnterpriseProductId(currentNodeId, enterpriseProductIdentifier);

            if (inventoryRecord != null) {
                retval = inventoryRecord;
            }
        }

        return retval;
    }

    public InventoryRecord getInventoryRecordByAssemblageAndItem(String assemblageId, String itemId) {
        return inventoryRecordDao.getInventoryRecordByAssemblageAndItem(assemblageId, itemId);
    }

    public List<InventoryRecord> getInventoryRecordsForAssemblages(List<String> assemblageIds) {
        return inventoryRecordDao.getInventoryRecordsForAssemblages(assemblageIds);
    }

    public List<InventoryRecord> getInventoryRecordsForTransferableAssemblageItems(String itemId) {
        return inventoryRecordDao.getInventoryRecordsForTransferableAssemblageItems(itemId);
    }

    public List<InventoryRecord> getInventoryRecordsForAssemblageByExpirationDate(String assemblageId, Date expirationDateStart, Date expirationDateEnd) {
        return inventoryRecordDao.getInventoryRecordsForAssemblageByExpirationDate(assemblageId, expirationDateStart, expirationDateEnd);
    }

    public InventoryRecord saveInventoryRecordNote(String inventoryRecordId, Note note) {

        InventoryRecord retval;

        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);
        if (inventoryRecord == null) {
            throw new ApplicationException("Unable to save InventoryRecord note. InventoryRecord not found.");
        }

        // Add the new Note
        if (inventoryRecord.notes == null) {
            inventoryRecord.notes = new ArrayList<>();
        }
        inventoryNoteUtil.addNewNoteToExistingList(inventoryRecord.notes, note);

        // Write DB update
        retval = inventoryRecordDao.update(inventoryRecord);

        return retval;
    }

    public InventoryRecord saveInventoryRecordNotes(String inventoryRecordId, List<Note> notes) {

        InventoryRecord retval;

        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);
        if (inventoryRecord == null) {
            throw new ApplicationException("Unable to save InventoryRecord notes. InventoryRecord not found.");
        }

        // Add the new Notes
        if (inventoryRecord.notes == null) {
            inventoryRecord.notes = new ArrayList<>();
        }
        inventoryNoteUtil.addMultipleNotesToExistingList(inventoryRecord.notes, notes);

        // Write DB update
        retval = inventoryRecordDao.update(inventoryRecord);

        return retval;
    }

    public Attachment saveInventoryRecordAttachmentInfo(String inventoryRecordId, Attachment attachmentToSave) {

        InventoryRecord retval;

        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);
        if (inventoryRecord == null) {
            throw new ApplicationException("Unable to save InventoryRecord attachment info. InventoryRecord not found.");
        }

        boolean attachmentFound = false;
        for (int i = 0; i < inventoryRecord.attachments.size(); i++) {
            if (attachmentToSave.fileRef.fileId.equals(inventoryRecord.attachments.get(i).fileRef.fileId)) {
                inventoryRecord.attachments.set(i, attachmentToSave);
                attachmentFound = true;
                break;
            }
        }
        if (!attachmentFound) {
            inventoryRecord.attachments.add(attachmentToSave);
        }

        // Write DB update
        inventoryRecordDao.update(inventoryRecord);

        return attachmentToSave;
    }

    public InventoryRecord removeInventoryRecordNote(String inventoryRecordId, String noteId) {

        InventoryRecord retval;

        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);
        if (inventoryRecord == null) {
            throw new ApplicationException("Unable to remove InventoryRecord note. InventoryRecord not found.");
        }

        if (inventoryRecord.notes != null) {
            inventoryNoteUtil.removeNoteFromList(inventoryRecord.notes, noteId);
            retval = inventoryRecordDao.update(inventoryRecord);
        } else {
            retval = inventoryRecord;
        }

        return retval;
    }

    public InventoryRecord removeInventoryRecordNotes(String inventoryRecordId, List<String> noteIds) {

        InventoryRecord retval;

        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);
        if (inventoryRecord == null) {
            throw new ApplicationException("Unable to remove InventoryRecord note. InventoryRecord not found.");
        }

        if (inventoryRecord.notes != null) {
            inventoryNoteUtil.removeMultipleNotesFromList(inventoryRecord.notes, noteIds);
            retval = inventoryRecordDao.update(inventoryRecord);
        } else {
            retval = inventoryRecord;
        }

        return retval;
    }

    public InventoryRecord removeInventoryRecordAttachmentInfo(String inventoryRecordId, String fileId) {

        Attachment attachmentToRemove = null;

        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);
        if (inventoryRecord == null) {
            throw new ApplicationException(
                    "Unable to remove InventoryRecord attachment info.; InventoryRecord not found.");
        }

        // Remove attachment from InventoryRecord
        if (inventoryRecord.attachments != null) {
            for (Attachment a : inventoryRecord.attachments) {
                if (a.fileRef != null && a.fileRef.fileId != null &&
                        a.fileRef.fileId.equals(fileId)) {
                    attachmentToRemove = a;
                    break;
                }
            }
        }

        // If fileId not found, throw ApplicationException (rather than a 500 error downstream from the FileManageR)
        if (attachmentToRemove == null) {
            throw new ApplicationException(
                    String.format("Unable to remove InventoryRecord attachment FileId %s not found.", fileId));
        }

        inventoryRecord.attachments.remove(attachmentToRemove);

        // Write DB update and return object
        return inventoryRecordDao.update(inventoryRecord);
    }

    public Integer getMaxInventoryRecordAttachmentSize() {
        Configuration config = configurationDao.getMaxInventoryRecordAttachmentSize();
        return Integer.valueOf(config.value);
    }

    public List<InventoryRecord> findInventoryRecords(String searchString, String inventorySystemId, String itemStatus) {
        List<InventoryRecord> records = inventoryRecordDao.findInventoryRecordItems(searchString, inventorySystemId, itemStatus);
        records.forEach(record -> {
            inventoryRecordDao.setTotalInventoryRecordOnHandQuantity(record);
        });
        return records;
    }

    public SearchResult<InventoryRecord> getInventoryRecordsSearchResults(SearchInput searchInput) {
        SearchResult<InventoryRecord> searchResult = new SearchResult<>();

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("inventoryRecordTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("inventoryRecordTextSearchFacetCategories"));
        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("inventoryRecordTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("inventoryRecordTextSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("inventoryRecordTextSearchSortFields"));
        searchResult.limit = searchHelper.getSearchResultLimit((getConfigValue("searchResultLimit")));
        List<Document> returnDocuments = inventoryRecordDao.aggregateSearch(searchInput, textSearchFields,
                criteriaMap, facetCategoryMap, projection, searchResult.limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, InventoryRecord.class, searchResult);

        SearchResult<InventoryRecord> convertedResult = searchResult;

        if (!ListUtil.isEmpty(convertedResult.results)) {
            List<InventoryRecord> records = convertedResult.results;
            records.forEach(record -> {
                inventoryRecordDao.setTotalInventoryRecordOnHandQuantity(record);
            });
            convertedResult.results = records;
        }
        return convertedResult;

    }

    public InventoryRecord createInventoryRecord(Catalog itemSourcing,
                                                 InventorySystemRef inventorySystemRef,
                                                 StorageLocationRef storageLocationRef) {
        InventoryRecord inventoryRecord = new InventoryRecord();
        inventoryRecord.itemRef = itemSourcing.itemRef;
        inventoryRecord.catalogRef = itemSourcing.getRef();
        inventoryRecord.unitOfInventory = new PackageUnit(itemSourcing.itemPackaging.packageUnitDescription, itemSourcing.itemPackaging.packageQuantity, itemSourcing.itemPackaging.packageUnit);
        inventoryRecord.inventorySystemRef = inventorySystemRef;
        inventoryRecord.sellerRef = itemSourcing.sellerRef;
        inventoryRecord.movingAverageCost = itemSourcing.price;
        inventoryRecord.recordStatus = EInventoryRecordStatus.ACTIVE;
        inventoryRecord.itemLocations = new ArrayList<>();
        ItemLocation defaultLocation = this.createNewItemLocation(storageLocationRef, true);
        inventoryRecord.itemLocations.add(defaultLocation);
        inventoryRecord.setQueuedForPickQty(0);
        inventoryRecord.setQueuedForPutQty(0);

        return inventoryRecordDao.insert(inventoryRecord);
    }

    private InventoryRecord createEmptyInventoryRecord(Catalog itemSourcing,
                                                       InventorySystemRef inventorySystemRef) {
        InventoryRecord inventoryRecord = new InventoryRecord();
        inventoryRecord.itemRef = itemSourcing.itemRef;
        inventoryRecord.catalogRef = itemSourcing.getRef();
        inventoryRecord.unitOfInventory = new PackageUnit(itemSourcing.itemPackaging.packageUnitDescription, itemSourcing.itemPackaging.packageQuantity, itemSourcing.itemPackaging.packageUnit);
        inventoryRecord.inventorySystemRef = inventorySystemRef;
        inventoryRecord.sellerRef = itemSourcing.sellerRef;
        inventoryRecord.movingAverageCost = itemSourcing.price;
        inventoryRecord.recordStatus = EInventoryRecordStatus.ACTIVE;
        inventoryRecord.itemLocations = new ArrayList<>();
        return inventoryRecordDao.insert(inventoryRecord);
    }

    public InventoryRecord getRecordByInvOwnerAndEnterpriseProductId(String nodeId, String enterpriseProductIdentifier) {
        InventorySystem inventorySystem = storageManager.getInventorySystemByCurrentNodeId(nodeId);
        if (!Objects.isNull(inventorySystem)) {
            return inventoryRecordDao.getRecordByInvOwnerAndEnterpriseProductId(inventorySystem.getId(), enterpriseProductIdentifier);
        } else {
            return null;
        }

    }

    public int updateInventorySystemRefsInInventoryRecords(InventorySystemRef ref) {
        return inventoryRecordDao.updateRecordSystemRefs(ref);
    }

    public int updateItemRefsInInventoryRecords(ItemRef ref) {
        return inventoryRecordDao.updateRecordItemRefs(ref);
    }

    public int updateSellerRefsInInventoryRecords(SellerRef ref) {
        return inventoryRecordDao.updateRecordSellerRefs(ref);
    }

    public int updateLocationRefsInInventoryRecords(StorageLocationRef ref) {
        return inventoryRecordDao.updateRecordLocationRefs(ref);
    }

    public void updateAssemblageItemRefsInInventoryRecords(AssemblageItemRef ref) {
        inventoryRecordDao.updateAssemblageItemRefs(ref);
    }

    public int updateOrganizationRef(OrganizationRef ref) {
        return inventoryRecordDao.updateOrganizationRefs(ref);
    }

    private String getConfigValue(String name) {
        Configuration config = configurationDao.getConfigProperty(name);
        if(config != null)
            return config.value;
        else
            return null;
    }

    public ESearchEngine getInventoryRecordSearchEngine() {
        return searchHelper.getSearchEngine(Objects.requireNonNull(getConfigValue("inventoryRecordSearchEngine")));
    }

    public List<InventoryRecord> setTotalOnHandQty(List<InventoryRecord> records) {
        records.forEach(record -> {
            inventoryRecordDao.setTotalInventoryRecordOnHandQuantity(record);
        });

        return records;
    }

    private InventoryRecord updateBusinessEvent(InventoryRecord inventoryRecord, Receipt receipt, String eventAction, BusinessEventHistory businessEvent) {
        businessEvent.documentId = receipt.dueIn.documentNumber;
        businessEvent.itemRef = inventoryRecord.itemRef;
        InventoryRecordBusinessEvent inventoryRecordBusinessEvent = new InventoryRecordBusinessEvent();
        inventoryRecordBusinessEvent.inventoryRecord = inventoryRecord;
        inventoryRecordBusinessEvent.receipt = receipt;
        inventoryRecordBusinessEvent.action = eventAction;
        businessEvent.inventoryRecordBusinessEvent = inventoryRecordBusinessEvent;
        return inventoryRecord;
    }

    public InventoryRecord saveInventoryRecordForAssemblage(InventoryRecord inventoryRecord) {
        inventoryRecord.recordStatus = EInventoryRecordStatus.ACTIVE;
        if (inventoryRecord.getId() != null) {
            return inventoryRecordDao.update(inventoryRecord);
        }
        return inventoryRecordDao.insert(inventoryRecord);
    }

    public Integer updateInventoryRecords(List<InventoryRecord> inventoryRecords) {
        return inventoryRecordDao.updateInventoryRecords(inventoryRecords);
    }

    public String getItemStockType(String currentNodeId, String enterpriseProductIdentifier) {
        InventoryRecord inventoryRecord = getRecordByInvOwnerAndEnterpriseProductId(currentNodeId, enterpriseProductIdentifier);
        String itemStockType = "Non-Stocked";
        if (inventoryRecord != null) {
            List<InventoryPlanning> inventoryPlanning =   planningManager.getInventoryPlanningByRecordId(inventoryRecord.getId());
            for (InventoryPlanning invPlanning : inventoryPlanning) {
                if (invPlanning.currentLevel > 0) {
                    return "Stocked";
                }
            }
        }
        return itemStockType;
    }

    public ESearchEngine getCustomerReplenishmentSearchEngine() {
        return searchHelper.getSearchEngine(Objects.requireNonNull(getConfigValue("customerReplenishmentSearchEngine")));
    }

    public SearchResult<InventoryRecord> getCustomerReplenishmentSearchResults(String nodeId, String itemType, SearchInput searchInput) {

       SearchResult<InventoryRecord> searchResult = new SearchResult<>();
       Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("customerReplenishmentTextSearchCriteriaFields"));
       Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("customerReplenishmentTextSearchFacetCategories"));
       List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("customerReplenishmentTextSearchFields"));
       List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("customerReplenishmentTextSearchProjectFields"));
       List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("customerReplenishmentTextSearchSortFields"));
       searchResult.limit = searchHelper.getSearchResultLimit((getConfigValue("searchResultLimit")));

       List<Document> returnDocuments = inventoryRecordDao.aggregateSearch(searchInput, textSearchFields, criteriaMap,
               facetCategoryMap, projection, searchResult.limit, sort);
       searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, InventoryRecord.class, searchResult);
       SearchResult<InventoryRecord> convertedResult = searchResult;
       if (!convertedResult.results.isEmpty()) {
           convertedResult.results = filterOutRecords(convertedResult.results, nodeId, itemType, searchInput);
       }
       return convertedResult;
    }

    private List<InventoryRecord> filterOutRecords(List<InventoryRecord> recordList, String nodeId, String itemType,
                                                   SearchInput searchInput) {
        List<InventoryRecord> newResultList = new ArrayList<>();
        for (InventoryRecord rec: recordList) {
            List<ItemLocation> filteredOutLocations;

            boolean isLocationIncludedInSearch = doesInputContainLocationName(nodeId, searchInput.searchText);

            filteredOutLocations = filterLocations(rec.getId(), rec.itemLocations, itemType, searchInput, isLocationIncludedInSearch);

            if (!filteredOutLocations.isEmpty()) {
                rec.itemLocations = filteredOutLocations;
                newResultList.add(rec);
            }
        }
        return newResultList;
    }

    private List<ItemLocation> filterLocations(String inventoryRecordId, List<ItemLocation> itemLocations,
                                                                 String itemType, SearchInput searchInput,
                                                                 boolean searchForLocation) {
        List<ItemLocation> filteredLocations = new ArrayList<>();
        List<String> locationNames = criterionSelectedLocationName(searchInput.searchCriteria);
        for (ItemLocation location: itemLocations) {
            if (searchForLocation) {
                if ((searchInput.searchText.equalsIgnoreCase(location.locationRef.name) ||
                        StringUtil.doesStringContain(location.locationRef.name, searchInput.searchText, true))
                    && canLocationBeIncluded(inventoryRecordId, location.itemLocationIdentifier, itemType)) {
                    if (!locationNames.isEmpty()) {
                        locationNames.forEach(name -> {
                            if (location.locationRef.name.equalsIgnoreCase(name)) {
                                filteredLocations.add(location);
                            }
                        });
                    } else {
                        filteredLocations.add(location);
                    }
                }
            } else {
                if (itemType.equalsIgnoreCase("All")) {
                    if (!locationNames.isEmpty()) {
                        locationNames.forEach(name -> {
                            if (location.locationRef.name.equalsIgnoreCase(name)) {
                                filteredLocations.add(location);
                            }
                        });
                    } else {
                        filteredLocations.add(location);
                    }
                }
            }
        }
        return filteredLocations;
    }

    private boolean doesInputContainLocationName(String nodeId, String input) {
        boolean doesContainLocationInfo = false;
        List<StorageLocation> storageLocationList;
        storageLocationList = storageManager.getStorageLocationsByNodeId(nodeId);

        if (!storageLocationList.isEmpty()) {
            for (StorageLocation location: storageLocationList) {
                if (location.name.equalsIgnoreCase(input) ||
                        StringUtil.doesStringContain(location.name, input, true)) {
                    doesContainLocationInfo = true;
                    break;
                }
            }
        }
        return doesContainLocationInfo;
    }

    private List<String> criterionSelectedLocationName(List<SearchCriterion> criterionList) {
        List<String> locationNames = new ArrayList<>();
        for (SearchCriterion criterion : criterionList) {
            if (criterion.propName.equalsIgnoreCase("locations")) {
                for (int i = 0; i < criterion.propValues.length; i++) {
                    if (!criterion.propValues[i].toString().isBlank()) {
                        locationNames.add(criterion.propValues[i].toString());
                    }
                }
            }
        }

        return locationNames;
    }

    private boolean canLocationBeIncluded(String inventoryRecordId, String itemLocationIdentifier, String itemType) {
        boolean canInclude = false;
        InventoryPlanning planning = planningManager.getInventoryPlanningByRecordIdAndItemLocId(inventoryRecordId, itemLocationIdentifier);

        if (!Objects.isNull(planning) && !Objects.isNull(planning.currentLevelType) &&
              !itemType.equalsIgnoreCase("All")) {
             if ((itemType.equalsIgnoreCase("Stocked") &&
                    (planning.currentLevelType.getDisplayText().equalsIgnoreCase("Manual")
                       || planning.currentLevelType.getDisplayText().equalsIgnoreCase("System")))
                     || itemType.equalsIgnoreCase(planning.currentLevelType.getDisplayText())) {
                canInclude = true;
             }
        } else if (itemType.equalsIgnoreCase("All")) {
            canInclude = true;
        }
        return canInclude;
    }

    public StorageLocationRef getPrimaryLocationByInventoryRecordId(String inventoryRecordId) {
        StorageLocationRef primaryLocationRef = new StorageLocationRef();
                InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);
        for (ItemLocation itemLocation : inventoryRecord.itemLocations) {
            if (itemLocation.isPrimaryLocation == true) {
                primaryLocationRef = itemLocation.locationRef;
            }
        }
        return primaryLocationRef;
    }

    public InventoryRecord createHistoryEvent(String action, String documentNumber, InventoryRecord record) {
        return businessEventProcessor.handleEvent(this, businessEventHistory ->  {
            businessEventHistory.microservice = EMicroservice.Inventory;
            businessEventHistory.businessEventType = EBusinessEventType.BACKORDER_RELEASE_ISSUE_SALE;
            InventoryRecordBusinessEvent inventoryRecordBusinessEvent = new InventoryRecordBusinessEvent();
            inventoryRecordBusinessEvent.action = action;
            inventoryRecordBusinessEvent.inventoryRecord = record;
            businessEventHistory.inventoryRecordBusinessEvent = inventoryRecordBusinessEvent;
            businessEventHistory.documentId = documentNumber;
            return inventoryRecordDao.update(record);
        });
    }

    public InventoryRecord getInventoryRecordByProductAndInventorySystem( String enterpriseProductIdentifier, String inventorySystemId) {
        InventoryRecord records = inventoryRecordDao.getInventoryRecordByProductAndInventorySystem(enterpriseProductIdentifier, inventorySystemId);
        return records;
    }

    public Integer deleteInventoryRecordsForAssemblages(List<String> assemblageIds) {
        return inventoryRecordDao.deleteInventoryRecordsForAssemblages(assemblageIds);
    }

}
