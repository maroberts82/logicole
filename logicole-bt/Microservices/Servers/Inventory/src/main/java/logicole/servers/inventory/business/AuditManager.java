package logicole.servers.inventory.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.general.Contact;
import logicole.common.datamodels.inventory.*;
import logicole.common.datamodels.inventory.Audit.*;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.notification.ENotificationType;
import logicole.common.datamodels.product.Offer;
import logicole.common.datamodels.user.PhoneNumber;
import logicole.common.datamodels.user.EPhoneNumberType;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.FileUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.common.servers.business.BaseManager;
import logicole.servers.inventory.dao.*;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;


@ApplicationScoped
public class AuditManager extends BaseManager {

    private static final String DATE_PATTERN = "yyyyMMdd";

    @Inject
    private ObjectMapper objectMapper;
    @Inject
    private InventoryAuditDao inventoryAuditDao;
    @Inject
    private InventoryAuditCountDao inventoryAuditCountDao;
    @Inject
    private AuditTypeDao auditTypeDao;
    @Inject
    private AuditStatusDao auditStatusDao;
    @Inject
    private RecordManager recordManager;
    @Inject
    private StorageManager storageManager;
    @Inject
    private AccountabilityManager accountabilityManager;
    @Inject
    private StratificationDao stratificationDao;
    @Inject
    private InventorySystemDao inventorySystemDao;
    @Inject
    private FileUtil fileUtil;

    public List<InventoryAudit> getInventoryAuditsByInventorySystemId(String inventorySystemId) {
        return inventoryAuditDao.getAuditsByInventorySystemId(inventorySystemId);
    }

    public List<InventoryAuditCount> getCountListByAudit(String auditId) {
        return inventoryAuditCountDao.getCountListByAudit(auditId);
    }

    public List<InventoryAuditCount> getCountListByStorageLocation(String auditId, String storageLocationRefId) {
        return inventoryAuditCountDao.getCountListByStorageLocation(auditId, storageLocationRefId);
    }

    public List<InventoryAuditCount> getResearchListByAudit(String auditId) {
        return inventoryAuditCountDao.getResearchListByAudit(auditId);
    }

    public List<InventoryAuditCount> getResearchListByStorageLocation(String auditId, String storageLocationRefId) {
        return inventoryAuditCountDao.getResearchListByStorageLocation(auditId, storageLocationRefId);
    }

    public InventoryAudit getInventoryAuditById(String inventoryAuditId) {
        return inventoryAuditDao.findById(inventoryAuditId);
    }

    public List<InventoryAuditCount> getFinalizeListByAudit(String auditId) {
        return inventoryAuditCountDao.getFinalizeListByAudit(auditId);
    }

    public List<AuditType> getAuditTypes() {
        return auditTypeDao.findAll();
    }

    public List<AuditStatus> getAuditStatusList() {
        return auditStatusDao.findAll();
    }

    public InventoryAudit saveAuditNotificationContacts(InventoryAudit inventoryAudit) {
        InventoryAudit inventoryAuditFromDb = this.inventoryAuditDao.findById(inventoryAudit.getId());

        inventoryAuditFromDb.notificationContacts = inventoryAudit.notificationContacts;

        return this.inventoryAuditDao.update(inventoryAuditFromDb);
    }

    public InventoryAudit saveAuditPOCInfo(InventoryAudit inventoryAudit) {
        InventoryAudit inventoryAuditFromDb = this.inventoryAuditDao.findById(inventoryAudit.getId());

        inventoryAuditFromDb.supervisorPoc = inventoryAudit.supervisorPoc;
        inventoryAuditFromDb.researchSupervisorPoc = inventoryAudit.researchSupervisorPoc;

        return this.inventoryAuditDao.update(inventoryAuditFromDb);
    }

    public InventoryAudit saveAuditScopeInfo(InventoryAudit inventoryAudit) {
        InventoryAudit inventoryAuditFromDb = this.inventoryAuditDao.findById(inventoryAudit.getId());

        // inventoryAuditFromDb.storageArea = inventoryAudit.storageArea;
        inventoryAuditFromDb.location = inventoryAudit.location;

        return this.inventoryAuditDao.update(inventoryAuditFromDb);
    }

    public InventoryAudit saveAuditScheduleInfo(InventoryAudit inventoryAudit) {
        InventoryAudit inventoryAuditFromDb = this.inventoryAuditDao.findById(inventoryAudit.getId());

        inventoryAuditFromDb.auditTypeRef = inventoryAudit.auditTypeRef;
        inventoryAuditFromDb.scheduledStartDate = inventoryAudit.scheduledStartDate;
        inventoryAuditFromDb.countMethod = inventoryAudit.countMethod;
        inventoryAuditFromDb.isOfficial = inventoryAudit.isOfficial;
        inventoryAuditFromDb.samplePercentage = inventoryAudit.samplePercentage;
        inventoryAuditFromDb.endDate = inventoryAudit.endDate;

        return this.inventoryAuditDao.update(inventoryAuditFromDb);
    }

    public List<InventoryAuditCount> saveCountListByAudit(String auditId, List<InventoryAuditCount> countList) {
        List<InventoryAuditCount> recordList = new ArrayList<>();
        InventoryAudit inventoryAudit = inventoryAuditDao.findById(auditId);

        for (InventoryAuditCount auditCount : countList) {
            InventoryAuditCount auditCountFromDb = inventoryAuditCountDao.findById(auditCount.getId());

            // Check if count was entered for item
            if (null != auditCount.countQuantity) {
                auditCountFromDb.countQuantity = auditCount.countQuantity;
                auditCountFromDb.countEnteredBy = getCurrentUser().fullName;
                auditCountFromDb.countEnteredDate = new Date();

                // If count matches.. mark as complete. otherwise, it needs research
                if (auditCount.countQuantity == auditCount.onHandQty) {
                    auditCountFromDb.countComplete = true;
                    auditCountFromDb.adjustedQuantity = 0;
                    auditCountFromDb.adjustedValue = new MonetaryValue();

                } else {
                    auditCountFromDb.reasearchRequired = true;
                }

                inventoryAuditCountDao.update(auditCountFromDb);
            } else {
                recordList.add(auditCountFromDb);
            }
        }

        // If no more items to count, update audit status to research
        if (recordList.isEmpty()) {
            List<InventoryAuditCount> researchList = inventoryAuditCountDao.getResearchListByAudit(auditId);
            AuditStatus auditStatus;
            AuditStatusRef auditStatusRef = new AuditStatusRef();
            // If there are no research items, skip research step and go to finalize
            if (researchList.isEmpty()) {
                auditStatus = auditStatusDao.getStatusByName("Finalize");
            } else {
                auditStatus = auditStatusDao.getStatusByName("Research");
            }
            auditStatusRef.id = auditStatus.getId();
            auditStatusRef.name = auditStatus.name;
            inventoryAudit.auditStatusRef = auditStatusRef;
            inventoryAuditDao.update(inventoryAudit);
        }

        return recordList;
    }

    public List<InventoryAuditCount> saveResearchListByAudit(String auditId, List<InventoryAuditCount> researchList) {
        List<InventoryAuditCount> resultList = new ArrayList<>();

        for (InventoryAuditCount auditCount : researchList) {
            InventoryAuditCount auditCountFromDb = inventoryAuditCountDao.findById(auditCount.getId());

            auditCountFromDb.researchQuantity = auditCount.researchQuantity;
            auditCountFromDb.researchComments = auditCount.researchComments;
            auditCountFromDb.supervisorConcur = auditCount.supervisorConcur;
            auditCountFromDb.researchEnteredBy = getCurrentUser().fullName;
            auditCountFromDb.researchEnteredDate = new Date();

            InventoryAuditCount auditCountRecord = inventoryAuditCountDao.update(auditCountFromDb);
            resultList.add(auditCountRecord);
        }

        return resultList;
    }

    // Create a schdule...
    public InventoryAudit createSchedule(InventoryAudit inventoryAudit) throws ApplicationException {
        InventoryAudit newInventoryAudit = new InventoryAudit();
//        EmailMessageBuilder emailMessageBuilder = new EmailMessageBuilder();

        // Generate a new call number.
        String controlNumber = this.generateControlNumber();

        // TODO: if the inventory type = Bi-Annual, create 2 schedules for the year.
        // TODO: Loop until the end date.

        // TODO: if the inventory type = Monthly, create 1 schedule per month.
        // TODO: Loop until the end date.

        // TODO: if the inventory type = Statistical sample, create 1 schedule per month.
        // TODO: Loop until the end date.

        newInventoryAudit.inventorySystemRef = inventoryAudit.inventorySystemRef;
        newInventoryAudit.controlNumber = controlNumber;
        newInventoryAudit.createdFromIssueException = false;
        newInventoryAudit.isOfficial = inventoryAudit.isOfficial;
        newInventoryAudit.auditTypeRef = inventoryAudit.auditTypeRef;
        newInventoryAudit.samplePercentage = inventoryAudit.samplePercentage;
        newInventoryAudit.scheduledStartDate = inventoryAudit.scheduledStartDate;
        newInventoryAudit.startDate = null;
        newInventoryAudit.countMethod = inventoryAudit.countMethod;
        newInventoryAudit.supervisorPoc = inventoryAudit.supervisorPoc;
        newInventoryAudit.researchSupervisorPoc = inventoryAudit.researchSupervisorPoc;
        newInventoryAudit.scheduledEndDate = null;
        newInventoryAudit.endDate = null;
        newInventoryAudit.accuracyPercentage = inventoryAudit.accuracyPercentage;
        newInventoryAudit.valueGained = new MonetaryValue();
        newInventoryAudit.valueLost = new MonetaryValue();
        newInventoryAudit.auditPassed = false;
        newInventoryAudit.isCanceled = false;
        newInventoryAudit.cancelledReason = null;
        newInventoryAudit.cancelledBy = "";
        newInventoryAudit.cancelledDate = null;

        // Set the status to Scheduled...
        AuditStatusRef auditStatusRef = new AuditStatusRef();
        AuditStatus auditStatus = auditStatusDao.getStatusByName("Scheduled");
        auditStatusRef.id = auditStatus.getId();
        auditStatusRef.name = auditStatus.name;

        newInventoryAudit.auditStatusRef = auditStatusRef;

        newInventoryAudit.notificationContacts = inventoryAudit.notificationContacts;
        newInventoryAudit.location = inventoryAudit.location;
        newInventoryAudit.createdBy = getCurrentUser().fullName;
        newInventoryAudit.createdDate = new Date();
        newInventoryAudit.isActive = true;

        InventoryAudit auditRecord = inventoryAuditDao.insert(newInventoryAudit);

        return auditRecord;
    }

    public InventoryAudit completeAudit(InventoryAudit inventoryAudit) throws ApplicationException {

        InventoryAudit oldInventoryAudit = inventoryAuditDao.findById(inventoryAudit.getId());

        // Loop through all counts and release locks
        List<InventoryAuditCount> countList = inventoryAuditCountDao.getCountsByAudit(oldInventoryAudit.getId());

        for (InventoryAuditCount count : countList) {
            recordManager.unlockStorageRecord(count.inventoryRecordId, count.itemLocationId, count.itemStorageId, true);
        }

        // Update count in progress for storage area/location based on initial scope selection
        updateAuditScopeCountInProgress(oldInventoryAudit, false);

        oldInventoryAudit.endDate = new Date();
        // oldInventoryAudit.auditPassed = true; TODO: how to determine pass or fail

        // Set the status to Scheduled...
        AuditStatusRef auditStatusRef = new AuditStatusRef();
        AuditStatus auditStatus = auditStatusDao.getStatusByName("Complete");
        auditStatusRef.id = auditStatus.getId();
        auditStatusRef.name = auditStatus.name;

        oldInventoryAudit.auditStatusRef = auditStatusRef;

        InventoryAudit auditRecord = inventoryAuditDao.update(oldInventoryAudit);

        return auditRecord;
    }

    public InventoryAudit cancelSchedule(InventoryAudit inventoryAudit) {

        InventoryAudit oldInventoryAudit = inventoryAuditDao.findById(inventoryAudit.getId());

        // TODO: Loop through and cancel the child schedule.
        oldInventoryAudit.cancelledBy = getCurrentUser().fullName;
        oldInventoryAudit.cancelledReason = inventoryAudit.cancelledReason;
        oldInventoryAudit.cancelledDate = new Date();
        oldInventoryAudit.isCanceled = true;

        // If count is in progress, set all counts to inactive and release locks from storage records
        List<InventoryAuditCount> countList = inventoryAuditCountDao.getCountsByAudit(oldInventoryAudit.getId());

        for (InventoryAuditCount count : countList) {
            if (!count.createdDuringAudit) {
                this.recordManager.unlockStorageRecord(count.inventoryRecordId, count.itemLocationId, count.itemStorageId, false);
            }
            count.isActive = false;
            inventoryAuditCountDao.update(count);
        }

        // Update count in progress for storage area/location based on initial scope selection
        updateAuditScopeCountInProgress(oldInventoryAudit, false);

        // Set the status to Scheduled...
        AuditStatusRef auditStatusRef = new AuditStatusRef();
        AuditStatus auditStatus = auditStatusDao.getStatusByName("Canceled");
        auditStatusRef.id = auditStatus.getId();
        auditStatusRef.name = auditStatus.name;

        oldInventoryAudit.auditStatusRef = auditStatusRef;

        InventoryAudit auditRecord = inventoryAuditDao.update(oldInventoryAudit);
        return auditRecord;
    }

    private String generateControlNumber() {
        InventoryAudit latestAudit = inventoryAuditDao.getLatestAuditByControlNumber();
        SimpleDateFormat formatter = new SimpleDateFormat(DATE_PATTERN);
        String dateString = formatter.format(new Date());
        Integer sequenceNumber;

        if (null != latestAudit && latestAudit.controlNumber.contains(dateString)) {
            sequenceNumber = Integer.parseInt(latestAudit.controlNumber.substring(DATE_PATTERN.length())) + 1;
        } else {
            sequenceNumber = 1;
        }

        return dateString + String.format("%04d", sequenceNumber);
    }

    public InventoryAudit beginInventory(InventoryAudit inventoryAudit) {

        List<ItemStorage> storages = null;
        ItemLocation loc = null;
        List<InventoryAuditCount> countList = new ArrayList<>();
        List<AuditRecord> auditRecords = new ArrayList<>();

        // 1. Get the Audit record...
        InventoryAudit oldInventoryAudit = inventoryAuditDao.findById(inventoryAudit.getId());

        // 2. Find the scope / Locations or Storage area.
        // Logic: Get the locations selected.
        // if no location is selected, select all locations in the storage area.
        // List<StorageAreaRef> storageAreaRefs = new ArrayList<>();
        List<StorageLocationRef> locationRefs = new ArrayList<>();

        // storageAreaRefs = oldInventoryAudit.storageArea;
        locationRefs = oldInventoryAudit.location;

        // if no location selected in PT, assume all locations in the storage area.
        // TODO need to revist for sub storage locations - get by ancestry = is parent included in child ancestry
        if (null == locationRefs || locationRefs.isEmpty()) {
            locationRefs = new ArrayList<>();

        } else {
            for (StorageLocationRef storageAreaRef : locationRefs) {
                List<StorageLocationRef> inventoryLocationRefs = this.buildLocationRefs(storageAreaRef.getId());
                locationRefs.addAll(inventoryLocationRefs);
            }
        }

        // 3. Find the Inventory records for the locations and if O/H quantity
        // is greater than 0, add it to the InventoryAuditCount.
        for (StorageLocationRef locationRef : locationRefs) {

            List<InventoryRecord> recordList = recordManager.getInventoryRecordsByLocation(locationRef.getId());

            for (int i = 0; i < recordList.size(); i++) {

                InventoryRecord invRecord = recordList.get(i);

                List<ItemLocation> itemLocations = invRecord.itemLocations;

                for (int j = 0; j < itemLocations.size(); j++) {
                    loc = itemLocations.get(j);
                    storages = loc.itemStorage;

                    if (loc.locationRef.getId().equals(locationRef.getId())) {
                        for (int k = 0; k < storages.size(); k++) {
                            ItemStorage storagerecord = storages.get(k);
                            if (storagerecord.onHandQty > 0) {
                                // add it to inventory audit count collection... all condition records.
                                InventoryAuditCount auditCount = new InventoryAuditCount();

                                InventoryAuditRef auditRef = new InventoryAuditRef();
                                auditRef.id = oldInventoryAudit.getId();
                                auditRef.name = oldInventoryAudit.controlNumber;

                                auditCount.invAuditRef = auditRef;
                                auditCount.inventoryRecordId = invRecord.getId();
                                auditCount.itemLocationId = loc.itemLocationIdentifier;
                                auditCount.locationRef = loc.locationRef;
                                auditCount.itemStorageId = storagerecord.itemStorageIdentifier;
                                auditCount.itemDescription = invRecord.itemRef.shortItemDescription;
                                // TODO use item
                                // auditCount.product = invRecord.product;
                                auditCount.itemId = invRecord.itemRef.getId();
                                //auditCount.controlledInventoryCode = invRecord.controlledInventoryCode;
                                auditCount.createdDuringAudit = false;
                                auditCount.stratificationRef = storagerecord.stratificationRef;
                                auditCount.lotNumber = storagerecord.lotNumber;
                                auditCount.expirationDate = storagerecord.expirationDate;
                                auditCount.onHandQty = storagerecord.onHandQty;
                                auditCount.unitOfInventoryPrice = invRecord.movingAverageCost;
                                // auditCount.unitOfInventoryQty = invRecord.unitOfInventoryQty;
                                auditCount.unitOfInventory = invRecord.unitOfInventory;
                                auditCount.reasearchRequired = false;
                                auditCount.countComplete = false;
                                auditCount.countQuantity = null;
                                auditCount.countEnteredBy = null;
                                auditCount.countEnteredDate = null;
                                auditCount.researchQuantity = null;
                                auditCount.researchEnteredBy = null;
                                auditCount.researchEnteredDate = null;
                                auditCount.adjustedQuantity = null;
                                auditCount.adjustedValue = null;
                                auditCount.supervisorConcur = null;
                                auditCount.isActive = true;

                                countList.add(auditCount);

                                inventoryAuditCountDao.update(auditCount);

                                // 4. If successfully added, put a lock on the InventoryRecord.
                                AuditRecord auditRecord = new AuditRecord();
                                auditRecord.id = oldInventoryAudit.getId();
                                auditRecord.invAuditRef = auditRef;
                                auditRecord.inventoryRecordId = invRecord.getId();
                                auditRecord.itemLocationId = loc.itemLocationIdentifier;
                                auditRecord.itemStorageId = storagerecord.itemStorageIdentifier;

                                auditRecords.add(auditRecord);

                            }
                        }
                    }
                }
            }
        }

        // 5. Update the begin date on the inventoryaudit and change the status...
        AuditStatus auditStatus = auditStatusDao.getStatusByName("In Progress");

        AuditStatusRef auditStatusRef = new AuditStatusRef();
        auditStatusRef.id = auditStatus.getId();
        auditStatusRef.name = auditStatus.name;

        oldInventoryAudit.auditStatusRef = auditStatusRef;
        oldInventoryAudit.startDate = new Date();

        inventoryAuditDao.update(oldInventoryAudit);

        // 6. Lock the Inventory Record...
        for (int i = 0; i < auditRecords.size(); i++) {
            AuditRecord auditRecord = auditRecords.get(i);
            recordManager.lockAllStorageRecordsForAudit(auditRecord);
        }

        // 7. Lock the storage area if starting audit from storage area.
        updateAuditScopeCountInProgress(oldInventoryAudit, true);

        return oldInventoryAudit;
    }

    public InventoryAudit beginInventoryFromLocationManagement(InventoryAudit inventoryAudit) throws ApplicationException {
        // 1. Populate audit type
        AuditType auditType = auditTypeDao.getTypeByName("Routine");
        AuditTypeRef auditTypeRef = new AuditTypeRef();
        auditTypeRef.id = auditType.getId();
        auditTypeRef.name = auditType.name;

        inventoryAudit.auditTypeRef = auditTypeRef;
        inventoryAudit.scheduledStartDate = new Date();

        // 2. Save audit record
        InventoryAudit newInventoryAudit = this.createSchedule(inventoryAudit);
        inventoryAudit.setId(newInventoryAudit.getId());

        return newInventoryAudit;
    }

    private List<StorageLocationRef> buildLocationRefs(String parentId) {
        List<StorageLocationRef> locationRefs = new ArrayList<>();
        List<StorageLocation> inventoryLocations = storageManager.getStorageLocationsByParentId(parentId);

        for (StorageLocation inventoryLocation : inventoryLocations) {
            StorageLocationRef locationRef = inventoryLocation.getRef();

            locationRefs.add(locationRef);
        }

        return locationRefs;
    }

    private void updateAuditScopeCountInProgress(InventoryAudit inventoryAudit, Boolean countInProgress) {
        // Update count in progress for storage area/location based on initial scope selection
//        // TODO update for sub StorageLocations - get by ancestry = is parent included in child ancestry. only need one update
//
//        if (Objects.isNull(inventoryAudit.location) || inventoryAudit.location.isEmpty()) {
//            List<StorageLocationRef> storageAreaRefs = inventoryAudit.location;
//            for (StorageLocationRef storageAreaRef : storageAreaRefs) {
//                storageManager.updateStorageAreaCountInProgress(storageAreaRef.getId(), countInProgress);
//            }
//        } else {
            List<StorageLocationRef> locationRefs = inventoryAudit.location;
            for (StorageLocationRef location : locationRefs) {
                storageManager.updateLocationCountInProgress(location.getId(), countInProgress);
            }
//        }
    }

    public InventoryAudit submitResearchListByAudit(String auditId, List<InventoryAuditCount> researchList)
            throws ApplicationException {

        MonetaryValue totalValueGained = new MonetaryValue();
        MonetaryValue totalValueLoss = new MonetaryValue();
        MonetaryValue adjustedValue = new MonetaryValue();

        InventoryAudit inventoryAudit = inventoryAuditDao.findById(auditId);
        // 1. Get the Reference data...
        GainType gainType = accountabilityManager.getGainType("INVENTORY ADJUSTMENT GAIN");
        LossType lossType = accountabilityManager.getLossType("INVENTORY ADJUSTMENT LOSS");

        for (InventoryAuditCount auditCount : researchList) {
            InventoryAuditCount oldAuditCount = inventoryAuditCountDao.findById(auditCount.getId());

            Integer adjustedQuantity = oldAuditCount.researchQuantity - oldAuditCount.onHandQty;
            adjustedValue = oldAuditCount.unitOfInventoryPrice.multiply(adjustedQuantity);

            if (adjustedQuantity == 0) {
                // No change
            } else {
                if (adjustedQuantity > 0) {
                    // Create inventory record if count was added during audit.
                    if (auditCount.createdDuringAudit && !auditCount.transferredDuringAudit) {
                        recordManager.createInventoryFromAudit(inventoryAudit.inventorySystemRef.getId(), oldAuditCount);
                        oldAuditCount = inventoryAuditCountDao.findById(oldAuditCount.getId());
                    }
                    // post a gain transaction for the quantiy increased.
                    AccountabilityRecord gainRecord = new AccountabilityRecord();

                    gainRecord.inventoryRecordId = oldAuditCount.inventoryRecordId;
                    gainRecord.storageRecordId = oldAuditCount.itemStorageId;
                    gainRecord.inventoryRecordId = oldAuditCount.inventoryRecordId;
                    gainRecord.fromItemLocationId = oldAuditCount.itemLocationId;
                    gainRecord.storageRecordId = oldAuditCount.itemStorageId;
                    gainRecord.fromStratificationRef = oldAuditCount.stratificationRef;
                    gainRecord.lotNumber = oldAuditCount.lotNumber;
                    gainRecord.expirationDate = oldAuditCount.expirationDate;
                    gainRecord.manufacturerDate = oldAuditCount.manufacturerDate;
                    gainRecord.gainTypeId = gainType.getId();
                    gainRecord.lossTypeId = null;
                    gainRecord.quantity = adjustedQuantity;
                    gainRecord.comments = "Gain during Physical Inventory Process";
                    gainRecord.externalDocument = inventoryAudit.controlNumber;
                    gainRecord.transportRequired = false;

                    accountabilityManager.gainInventory(gainRecord);

                    adjustedValue = oldAuditCount.unitOfInventoryPrice.multiply(adjustedQuantity);
                    totalValueGained = totalValueGained.add(adjustedValue);

                } else {
                    // post a loss transaction for the quantiy increased.
                    AccountabilityRecord lossRecord = new AccountabilityRecord();

                    lossRecord.inventoryRecordId = oldAuditCount.inventoryRecordId;
                    lossRecord.storageRecordId = oldAuditCount.itemStorageId;
                    lossRecord.inventoryRecordId = oldAuditCount.inventoryRecordId;
                    lossRecord.fromItemLocationId = oldAuditCount.itemLocationId;
                    lossRecord.storageRecordId = oldAuditCount.itemStorageId;
                    lossRecord.fromStratificationRef = oldAuditCount.stratificationRef;
                    lossRecord.lotNumber = oldAuditCount.lotNumber;
                    lossRecord.expirationDate = oldAuditCount.expirationDate;
                    lossRecord.manufacturerDate = oldAuditCount.manufacturerDate;
                    lossRecord.gainTypeId = null;
                    lossRecord.lossTypeId = lossType.getId();
                    lossRecord.quantity = adjustedQuantity * -1;
                    lossRecord.comments = "Loss during Physical Inventory Process";
                    lossRecord.externalDocument = inventoryAudit.controlNumber;
                    lossRecord.transportRequired = false;

                    accountabilityManager.lossInventory(lossRecord);


                    adjustedValue = oldAuditCount.unitOfInventoryPrice.multiply(adjustedQuantity);
                    totalValueLoss = totalValueLoss.add(adjustedValue);
                }
            }

            oldAuditCount.adjustedQuantity = adjustedQuantity;
            oldAuditCount.adjustedValue = adjustedValue;
            oldAuditCount.countComplete = true;

            inventoryAuditCountDao.update(oldAuditCount);
        }

        // Move the status to Finalize...
        AuditStatus auditStatus = auditStatusDao.getStatusByName("Finalize");

        AuditStatusRef auditStatusRef = new AuditStatusRef();
        auditStatusRef.id = auditStatus.getId();
        auditStatusRef.name = auditStatus.name;
        inventoryAudit.auditStatusRef = auditStatusRef;

        inventoryAudit.endDate = new Date();

        inventoryAudit.accuracyPercentage = 100;                                  // TODO: Compute this %
        inventoryAudit.valueGained = totalValueGained;
        inventoryAudit.valueLost = totalValueLoss;
        inventoryAudit.netValueChanged = totalValueGained.add(totalValueLoss);
        inventoryAudit.auditPassed = true;                                        // TODO: How to determine this?

        InventoryAudit auditUpdated = inventoryAuditDao.update(inventoryAudit);

        return auditUpdated;
    }

    public List<InventoryAuditCount> addItemToCountList(String auditId, Offer offer) {
        InventoryAudit inventoryAudit = inventoryAuditDao.findById(auditId);
        InventorySystem inventorySystem = inventorySystemDao.findById(inventoryAudit.inventorySystemRef.getId());

        // add it to inventory audit count collection
        InventoryAuditCount auditCount = new InventoryAuditCount();

        InventoryAuditRef auditRef = new InventoryAuditRef();
        auditRef.id = inventoryAudit.getId();
        auditRef.name = inventoryAudit.controlNumber;

        auditCount.invAuditRef = auditRef;
        auditCount.inventoryRecordId = ""; // No record yet, will create in finalize
        auditCount.itemLocationId = ""; // Populate in finalize
        // Set location ref to default location if default location is audited. Otherwise, use another one
        if (null == inventoryAudit.location || inventoryAudit.location.isEmpty()) {
            auditCount.locationRef = inventorySystem.defaultLocationRef;
        } else {
            Boolean found = false;
            for (StorageLocationRef locationRef : inventoryAudit.location) {
                if (locationRef.getId().equals(inventorySystem.defaultLocationRef.getId())) {
                    auditCount.locationRef = inventorySystem.defaultLocationRef;
                    found = true;
                    break;
                }
            }

            if (!found) {
                auditCount.locationRef = inventoryAudit.location.get(0);
            }
        }
        auditCount.itemStorageId = ""; // Populate in finalize, set to serviceable storage id
        auditCount.itemDescription = offer.product.shortItemDescription;
        auditCount.itemId = offer.enterpriseProductIdentifier;
        auditCount.product = offer.product;
        //auditCount.controlledInventoryCode = invRecord.controlledInventoryCode;
        auditCount.transferredDuringAudit = false;
        auditCount.createdDuringAudit = true;
        auditCount.createdBy = getCurrentUser().fullName;
        auditCount.createdDate = new Date();

        // Default to serviceable
        Stratification stratification = stratificationDao.getStratificationByName("Serviceable");
        StratificationRef stratificationRef = new StratificationRef();
        stratificationRef.id = stratification.getId();
        stratificationRef.name = stratification.name;

        auditCount.stratificationRef = stratificationRef;
        auditCount.lotNumber = ""; // Leave lot number, product number, expiration date empty
        auditCount.expirationDate = null;
        auditCount.manufacturerDate = null;
        auditCount.onHandQty = 0;
        auditCount.unitOfInventoryPrice = offer.price;
        // auditCount.unitOfInventory = offer.packageUnit;
        auditCount.reasearchRequired = false;
        auditCount.countComplete = false;
        auditCount.countQuantity = null;
        auditCount.countEnteredBy = null;
        auditCount.countEnteredDate = null;
        auditCount.researchQuantity = null;
        auditCount.researchEnteredBy = null;
        auditCount.researchEnteredDate = null;
        auditCount.adjustedQuantity = null;
        auditCount.adjustedValue = null;
        auditCount.supervisorConcur = null;
        auditCount.isActive = true;

        inventoryAuditCountDao.update(auditCount);

        return inventoryAuditCountDao.getCountListByAudit(auditId);
    }

    public EmailMessage getEmailNotification(ENotificationType notificationType, InventoryAudit inventoryAudit) throws ApplicationException {

        EmailMessage message = new EmailMessage();
        String emailBodyString;
        DateFormat dateFormat = new SimpleDateFormat("MMM dd YYYY");

        try {
            emailBodyString = fileUtil.getClasspathFileString(notificationType.fileName);
            if (ENotificationType.AUDIT_SCHEDULED == notificationType) {
                emailBodyString = emailBodyString.replaceAll("@STARTDATE", dateFormat.format(inventoryAudit.scheduledStartDate));
            } else {
                emailBodyString = emailBodyString.replaceAll("@ENDDATE", dateFormat.format(inventoryAudit.endDate));
            }

            // Fill in body
            if (getCurrentUser() == null) {
                emailBodyString = emailBodyString.replaceAll("@NAME", "Logicole User");
            } else {
                String[] names = getCurrentUser().fullName.split(",");
                emailBodyString = emailBodyString.replaceAll("@NAME", names[1] + " " + names[0]);
            }

            String officialString = inventoryAudit.isOfficial ? "official" : "unofficial";
            emailBodyString = emailBodyString.replaceAll("@OFFICIAL", officialString);
            emailBodyString = emailBodyString.replaceAll("@CONTROLNUMBER", inventoryAudit.controlNumber);
            emailBodyString = emailBodyString.replaceAll("@INVENTORYTYPE", inventoryAudit.auditTypeRef.name);
            emailBodyString = emailBodyString.replaceAll("@COUNTMETHOD", inventoryAudit.countMethod);
            // TODO get inventoryAudit.location(s) by ancestry = is parent included in child ancestry.
            String storageAreasString = "";
//            for (StorageLocationRef storageAreaRef : inventoryAudit.location) {
//                storageAreasString += "<li>" + storageAreaRef.name + "</li>";
//            }
        //     emailBodyString = emailBodyString.replaceAll("@STORAGEAREAS", storageAreasString);

            String locationsString = "";
            if (inventoryAudit.location != null) {
                for (StorageLocationRef locationRef : inventoryAudit.location) {
                    locationsString += "<li>" + locationRef.name + "</li>";
                }
            }

            if (locationsString.length() == 0) {
                locationsString = "All Locations";
            }
            emailBodyString = emailBodyString.replaceAll("@LOCATIONS", locationsString);

            String supervisorName = inventoryAudit.supervisorPoc.firstName + " " + inventoryAudit.supervisorPoc.lastName;
            emailBodyString = emailBodyString.replaceAll("@SUPERVISORNAME", supervisorName);
            emailBodyString = emailBodyString.replaceAll("@SUPERVISORPHONE", getPhoneNumberByType(inventoryAudit.supervisorPoc, EPhoneNumberType.WORK));

            // Loop in the Notification contacts
            for (Contact contact : inventoryAudit.notificationContacts) {
                message.to.add(contact.email);
            }
                message.body = emailBodyString;

        } catch (Exception e) {
            throw new ApplicationException("Could not load " + notificationType.fileName + " from class path", e);
        }
        return message;
    }

    public void deleteAuditCount(InventoryAuditCount inventoryAuditCount) throws ApplicationException {
        InventoryAuditCount inventoryAuditCountFromDb = inventoryAuditCountDao.findById(inventoryAuditCount.getId());

        // Only allow removal of counts added during audit
        if (!inventoryAuditCountFromDb.createdDuringAudit) {
            throw new ApplicationException("Only counts added during Physical Inventory can be removed");
        }

        inventoryAuditCountFromDb.isActive = false;

        inventoryAuditCountDao.update(inventoryAuditCountFromDb);
    }

    public List<InventoryAuditCount> transferAuditCount(InventoryAuditCount inventoryAuditCount) throws ApplicationException {
        // Check if it already exists
        List<InventoryAuditCount> countList = inventoryAuditCountDao.getCountsByAudit(inventoryAuditCount.invAuditRef.getId());

        for (InventoryAuditCount auditCount : countList) {
            if (inventoryAuditCount.locationRef.getId().equals(auditCount.locationRef.getId())
                    && inventoryAuditCount.locationRef.getId().equals(auditCount.locationRef.getId())
                    && inventoryAuditCount.lotNumber.equals(auditCount.lotNumber)
                    && inventoryAuditCount.stratificationRef.name.equals(auditCount.stratificationRef.name)) {
                throw new ApplicationException("Item already exists in the stratification state");
            }
        }

        // add it to inventory audit count collection
        InventoryAuditCount auditCount = new InventoryAuditCount();
        auditCount.invAuditRef = inventoryAuditCount.invAuditRef;
        auditCount.inventoryRecordId = inventoryAuditCount.inventoryRecordId;
        auditCount.itemLocationId = inventoryAuditCount.itemLocationId;
        auditCount.locationRef = inventoryAuditCount.locationRef;
        auditCount.itemStorageId = null;
        auditCount.itemDescription = inventoryAuditCount.itemDescription;
        auditCount.product = inventoryAuditCount.product;
        auditCount.itemId = inventoryAuditCount.itemId;
        //auditCount.controlledInventoryCode = invRecord.controlledInventoryCode;
        auditCount.transferredDuringAudit = true;
        auditCount.createdDuringAudit = true;
        auditCount.createdBy = getCurrentUser().fullName;
        auditCount.createdDate = new Date();
        auditCount.stratificationRef = inventoryAuditCount.stratificationRef;
        auditCount.lotNumber = inventoryAuditCount.lotNumber;
        auditCount.expirationDate = inventoryAuditCount.expirationDate;
        auditCount.manufacturerDate = inventoryAuditCount.manufacturerDate;
        auditCount.onHandQty = 0;
        auditCount.unitOfInventoryPrice = inventoryAuditCount.unitOfInventoryPrice;
        auditCount.unitOfInventoryQty = inventoryAuditCount.unitOfInventoryQty;
        auditCount.unitOfInventory = inventoryAuditCount.unitOfInventory;
        auditCount.reasearchRequired = inventoryAuditCount.reasearchRequired;
        auditCount.countComplete = false;
        auditCount.countQuantity = null;
        auditCount.countEnteredBy = null;
        auditCount.countEnteredDate = null;
        auditCount.researchQuantity = null;
        auditCount.researchEnteredBy = null;
        auditCount.researchEnteredDate = null;
        auditCount.adjustedQuantity = null;
        auditCount.adjustedValue = null;
        auditCount.supervisorConcur = null;
        auditCount.isActive = true;

        inventoryAuditCountDao.update(auditCount);

        return inventoryAuditCountDao.getCountListByAudit(inventoryAuditCount.invAuditRef.getId());
    }

    public String getPhoneNumberByType(Contact contact, EPhoneNumberType type) {
        String phoneNumber = "";
        for (PhoneNumber number : contact.phoneNumbers) {
            if (number.phoneNumberType.equals(type)) {
                phoneNumber = number.value;
                break;
            }
        }
        return phoneNumber;
    }
}
