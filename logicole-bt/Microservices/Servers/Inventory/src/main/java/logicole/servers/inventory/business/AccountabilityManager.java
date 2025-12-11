package logicole.servers.inventory.business;

import logicole.common.datamodels.inventory.*;
import logicole.common.datamodels.inventory.Return.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.inventory.dao.*;
import logicole.common.servers.businessevent.BusinessEventProcessor;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.general.EMicroservice;

import java.util.*;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class AccountabilityManager extends BaseManager {

    @Inject
    private AccountabilityLogDao accountabilityLogDao;
    @Inject
    private InventoryReturnDao inventoryReturnDao;
    @Inject
    private GainTypeDao gainTypeDao;
    @Inject
    LossTypeDao lossTypeDao;
    @Inject
    private InventoryRecordDao inventoryRecordDao;
    @Inject
    private StorageLocationDao storageLocationDao;
    @Inject
    private ShipmentDao shipmentDao;
    @Inject
    private ReturnStatusDao returnStatusDao;
    @Inject
    private DestructionMethodDao destructionMethodDao;
    @Inject
    private StringUtil stringUtil;
    @Inject
    private DateUtil dateUtil;
    @Inject
    private RecordManager recordManager;
    @Inject
    private PlanningManager planningManager;
    @Inject
    private BusinessEventProcessor businessEventProcessor;

    // Constants defined per SonarLint, to avoid duplicate String literals and help with readability/maintability
    public static final String SERVICEABLE = "Operating Serviceable";
    public static final String REASON_CODE_COMMERCIAL_RETURN = "CRL";
    public static final String ACCOUNTABILITY_DESCRIPTION_TURN_IN_LOSS = "Turn-In-Loss";
    public static final String ACCOUNTABILITY_TYPE_CUSTOMER_RETURN = "Customer Return";
    public static final String ACCOUNTABILITY_TYPE_INVENTORY_GAIN = "Inventory Gain";
    public static final String RETURN_STATUS_READY_FOR_PICKUP = "Ready for Pickup";
    public static final String ACCOUNTABILITY_TYPE_ISSUE_NON_ROUTINE = "Issue Non Routine";
    public static final String ACCOUNTABILITY_TYPE_RECEIPT_NON_ROUTINE = "Receipt Non Routine";

    private Integer createOutShipmentRecord(InventoryRecord invRecord, AccountabilityLog accountabilityLog) {

        Shipment shipment = new Shipment();
        List<ShipmentItem> shipmentItems = new ArrayList<>();

        shipment.shipmentDate = new Date();
        shipment.shipStatus = "PENDING";
        shipment.shipDesc = invRecord.itemRef.shortItemDescription;
        shipment.shipCount = 1;
        shipment.shipmentDirection = "OUTBOUND";
        shipment.shipType = accountabilityLog.description;
        shipment.isActive = true;

        ShipmentItem shipmentItem = new ShipmentItem();
        shipmentItem.itemId = invRecord.itemRef.getId();
        shipmentItem.itemDescription = invRecord.itemRef.shortItemDescription;
        shipmentItem.quantity = accountabilityLog.quantity;
        shipmentItem.unitOfSale = invRecord.unitOfInventory.name;
        shipmentItem.isHazardous = invRecord.itemRef.isHazardous;
        shipmentItem.isFrozen = false;
        shipmentItem.isRefrigerated = false;

        shipmentItems.add(shipmentItem);

        shipment.shipmentItems = shipmentItems;

        shipmentDao.insert(shipment);

        return 0;
    }

    public Integer recordGain(AccountabilityRecord accountabilityRecord, String accountabilityType, String accountabilityCode,
                       String reasonCode, String description, InventoryRecord inventoryRecord)
            throws ApplicationException {

        Integer ret = 0;

        String fromItemStorageId = accountabilityRecord.storageRecordId;
        String fromItemLocationId = accountabilityRecord.fromItemLocationId;
        StratificationRef fromStratificationRef = accountabilityRecord.fromStratificationRef;
        String lotNumber = accountabilityRecord.lotNumber;
        Date expirationDate = accountabilityRecord.expirationDate;
        Date manufacturerDate = accountabilityRecord.manufacturerDate;

        ItemStorage theGainingItemStorage = null;

        // Get the InventoryRecord information, if needed
        InventoryRecord invRecord;
        if (inventoryRecord != null) {
            invRecord = inventoryRecord;
        } else {
            invRecord = inventoryRecordDao.findById(accountabilityRecord.inventoryRecordId);
        }

        // Get the ItemLocations from the InventoryRecord
        List<ItemLocation> itemLocations = invRecord.itemLocations;

        // Process the gain for case where itemStorageId is specified
        if (fromItemStorageId != null) {
            for (ItemLocation gainingItemLocation1 : itemLocations) {

                if (gainingItemLocation1.itemStorage != null) {

                    for (ItemStorage gainingStorage1 : gainingItemLocation1.itemStorage) {

                        if (gainingStorage1.itemStorageIdentifier.equals(fromItemStorageId)) {

                            gainingStorage1.onHandQty += accountabilityRecord.quantity;
                            gainingStorage1.updatedDate = new Date();
                            gainingStorage1.updatedBy = getCurrentUser().fullName;

                            fromItemLocationId = gainingItemLocation1.itemLocationIdentifier;
                            fromStratificationRef = gainingStorage1.stratificationRef;
                            lotNumber = gainingStorage1.lotNumber;
                            expirationDate = gainingStorage1.expirationDate;
                            manufacturerDate = gainingStorage1.manufacturerDate;
                            theGainingItemStorage = gainingStorage1;
                            break;
                        }
                    }
                }
            }
            // Process the gain for case where itemLocationId and stratificationRef (and possibly lotNumber) are specified
        } else if (fromItemLocationId != null && fromStratificationRef != null) {

            for (ItemLocation gainingItemLocation2 : itemLocations) {

                if (gainingItemLocation2.itemLocationIdentifier.equals(fromItemLocationId)) {

                    if (gainingItemLocation2.itemStorage != null) {

                        for (ItemStorage gainingStorage2 : gainingItemLocation2.itemStorage) {

                            if (gainingStorage2.stratificationRef.id.equals(fromStratificationRef.id)
                                    && stringUtil.equalsNullSafe(gainingStorage2.lotNumber, lotNumber)) {

                                gainingStorage2.onHandQty += accountabilityRecord.quantity;
                                gainingStorage2.updatedDate = new Date();
                                gainingStorage2.updatedBy = getCurrentUser().fullName;

                                fromItemStorageId = gainingStorage2.itemStorageIdentifier;
                                expirationDate = gainingStorage2.expirationDate;
                                manufacturerDate = gainingStorage2.manufacturerDate;
                                theGainingItemStorage = gainingStorage2;
                                break;
                            }
                        }
                    }

                    if (theGainingItemStorage == null) {
                        // Matching itemStorage not found...create one
                        // (And of course, if itemStorage array not found, create it, too)
                        if (gainingItemLocation2.itemStorage == null) {
                            List<ItemStorage> itemStorages = new ArrayList<>();
                            gainingItemLocation2.itemStorage = itemStorages;
                        }

                        ItemStorage newItemStorage;

                        if (lotNumber != null) {
                            if (accountabilityType.equals(ACCOUNTABILITY_TYPE_CUSTOMER_RETURN) ||
                                    accountabilityType.equals(ACCOUNTABILITY_TYPE_INVENTORY_GAIN)) {
                                newItemStorage = recordManager.generateNewItemStorage(
                                        fromStratificationRef, lotNumber, expirationDate, manufacturerDate, invRecord, true);
                            } else {
                                newItemStorage = recordManager.generateNewItemStorage(
                                        fromStratificationRef, lotNumber, expirationDate, manufacturerDate, invRecord, false);
                            }
                        } else {
                            newItemStorage = recordManager.generateNewItemStorage(fromStratificationRef);
                        }

                        newItemStorage.onHandQty = accountabilityRecord.quantity;
                        gainingItemLocation2.itemStorage.add(newItemStorage);

                        fromItemStorageId = newItemStorage.itemStorageIdentifier;
                        theGainingItemStorage = newItemStorage;
                    }
                }
            }
        } else {
            throw new ApplicationException(
                    "Unable to process inventory gain. Must either have storageRecordId, or the fromItemLocationId and fromStratificationRef populated in order to perform gain.");
        }

        if (theGainingItemStorage == null) {
            throw new ApplicationException(
                    "Unable to process inventory gain. Could not find itemStorage to increment, based on specified values passed in for storageRecordId, fromItemLocationId, and fromStratificationRef.");
        }

        // Generate AccountabilityLog entry
        AccountabilityLog accountabilityLog = new AccountabilityLogBuilder()
                .accountabilityType(accountabilityType)
                .accountabilityCode(accountabilityCode)
                .reasonCode(reasonCode)
                .description(description)
                .itemLocationId(fromItemLocationId)
                .storageRecordId(fromItemStorageId)
                .stratificationRef(fromStratificationRef)
                .lotNumber(lotNumber)
                .expirationDate(expirationDate)
                .manufacturerDate(manufacturerDate)
                .quantity(accountabilityRecord.quantity)
                .externalDocnum(accountabilityRecord.externalDocument)
                .comments(accountabilityRecord.comments)
                .inventoryRecord(invRecord)
                .build();

        // All good, no exceptions, write the DB updates
        accountabilityLogDao.insert(accountabilityLog);
        inventoryRecordDao.update(invRecord);

        // If transportation required, then create a pending outbound document.
        if (accountabilityRecord.transportRequired) {
            ret = createOutShipmentRecord(invRecord, accountabilityLog);
        }

        return ret;
    }

    public Integer recordGain(AccountabilityRecord accountabilityRecord, String accountabilityType, String accountabilityCode,
                       String reasonCode, String description) throws ApplicationException {

        return recordGain(accountabilityRecord, accountabilityType, accountabilityCode,
                reasonCode, description, null);
    }

    public Integer recordLoss(AccountabilityRecord accountabilityRecord, String accountabilityType,
                       String accountabilityCode, String reasonCode, String description,
                       InventoryRecord inventoryRecord)
            throws ApplicationException {

        Integer ret = 0;

        String fromItemStorageId = accountabilityRecord.storageRecordId;
        String fromItemLocationId = accountabilityRecord.fromItemLocationId;
        StratificationRef fromStratificationRef = accountabilityRecord.fromStratificationRef;
        String lotNumber = accountabilityRecord.lotNumber;

        ItemStorage theLosingItemStorage = null;
        ItemLocation theLosingItemLocation = null;

        boolean matchedOnItemLocationAndStrat = false;

        // Get the InventoryRecord information, if needed
        InventoryRecord invRecord;
        if (inventoryRecord != null) {
            invRecord = inventoryRecord;
        } else {
            invRecord = inventoryRecordDao.findById(accountabilityRecord.inventoryRecordId);
        }

        // Get the ItemLocations from the InventoryRecord
        List<ItemLocation> itemLocations = invRecord.itemLocations;

        // Process the loss for case where itemStorageId is specified
        if (fromItemStorageId != null) {
            for (ItemLocation losingItemLocation1 : itemLocations) {

                if (losingItemLocation1.itemStorage != null) {

                    for (ItemStorage losingStorage1 : losingItemLocation1.itemStorage) {

                        if (losingStorage1.itemStorageIdentifier.equals(fromItemStorageId)) {

                            losingStorage1.onHandQty -= accountabilityRecord.quantity;
                            if (losingStorage1.onHandQty < 0) {
                                throw new ApplicationException(
                                        "Cannot perform inventory loss. Cannot decrement onHandQty to a value less than 0.");
                            }

                            losingStorage1.updatedDate = new Date();
                            losingStorage1.updatedBy = getCurrentUser().fullName;

                            lotNumber = losingStorage1.lotNumber;
                            fromItemLocationId = losingItemLocation1.itemLocationIdentifier;

                            theLosingItemStorage = losingStorage1;
                            theLosingItemLocation = losingItemLocation1;
                            break;
                        }
                    }
                }
                if (theLosingItemStorage != null) {
                    break;
                }
            }
            // Process the loss for case where itemLocationId and stratificationRef (and possibly lotNumber) are specified
        } else if (fromItemLocationId != null && fromStratificationRef != null) {

            for (ItemLocation losingItemLocation2 : itemLocations) {

               if (losingItemLocation2.itemLocationIdentifier.equals(fromItemLocationId) && losingItemLocation2.itemStorage != null) {

                    for (ItemStorage losingStorage2 : losingItemLocation2.itemStorage) {

                        if (losingStorage2.stratificationRef.id.equals(fromStratificationRef.id)
                                && stringUtil.equalsNullSafe(losingStorage2.lotNumber, lotNumber)) {

                            losingStorage2.onHandQty -= accountabilityRecord.quantity;
                            if (losingStorage2.onHandQty < 0) {
                                throw new ApplicationException("Cannot perform inventory loss. Cannot decrement onHandQty to a value less than 0.");
                            }

                            losingStorage2.updatedDate = new Date();
                            losingStorage2.updatedBy = getCurrentUser().fullName;

                            fromItemStorageId = losingStorage2.itemStorageIdentifier;

                            theLosingItemStorage = losingStorage2;
                            theLosingItemLocation = losingItemLocation2;
                            break;
                        } else if (losingStorage2.stratificationRef.id.equals(fromStratificationRef.id)) {
                            matchedOnItemLocationAndStrat = true;
                        }
                    }
                }
                if (theLosingItemStorage != null) {
                    break;
                }
            }
        } else {
            throw new ApplicationException(
                    "Unable to process inventory loss. Must either have storageRecordId, or the fromItemLocationId and fromStratificationRef populated in order to perform loss.");
        }

        if (theLosingItemStorage == null) {
            if (reasonCode.equals(REASON_CODE_COMMERCIAL_RETURN) && matchedOnItemLocationAndStrat && accountabilityRecord.lotNumber != null) {
                throw new ApplicationException(String.format("Lot Number %s not found.", accountabilityRecord.lotNumber));
            } else {
                throw new ApplicationException(
                        "Unable to process inventory loss. Could not find itemStorage to decrement, based on specified values passed in for storageRecordId, fromItemLocationId, fromStratificationRef, and lotNumber.");
            }
        }

        // Generate AccountabilityLog entry (do this before handling potential removal of itemStorage
        AccountabilityLog accountabilityLog = new AccountabilityLogBuilder()
                .accountabilityType(accountabilityType)
                .accountabilityCode(accountabilityCode)
                .reasonCode(reasonCode)
                .description(description)
                .itemLocationId(fromItemLocationId)
                .storageRecordId(fromItemStorageId)
                .stratificationRef(fromStratificationRef)
                .lotNumber(lotNumber)
                .expirationDate(theLosingItemStorage.expirationDate)
                .manufacturerDate(theLosingItemStorage.manufacturerDate)
                .quantity(accountabilityRecord.quantity)
                .externalDocnum(accountabilityRecord.externalDocument)
                .comments(accountabilityRecord.comments)
                .inventoryRecord(invRecord)
                .build();

        // Handle potential removal of itemStorage
        // STIG FINDING: APSC-DV-002400 CAT II -if .itemStorage throws an NPE, we should allow it to be thrown here
        handleLosingItemStorage(theLosingItemLocation.itemStorage, theLosingItemStorage);

        // All good, no exceptions, write the DB updates
        accountabilityLogDao.insert(accountabilityLog);
        inventoryRecordDao.update(invRecord);

        // If transportation required, then create a pending outbound document.
        if (accountabilityRecord.transportRequired) {
            ret = createOutShipmentRecord(invRecord, accountabilityLog);
        }

        return ret;
    }

    Integer recordLoss(AccountabilityRecord accountabilityRecord, String accountabilityType,
                       String accountabilityCode, String reasonCode, String description) throws ApplicationException {

        return recordLoss(accountabilityRecord, accountabilityType, accountabilityCode,
                reasonCode, description, null);
    }

    AccountabilityLog recordCustomerLoss(AccountabilityRecord accountabilityRecord, InventoryRecord customerInventoryRecord) {

        ItemLocation customerItemLocation = null;
        ItemStorage customerItemStorage = null;

        // Set stratificationRef to default of Serviceable if it is not populated
        setStratificationRefToServiceableIfNull(accountabilityRecord);

        // First, try to find the given itemStorage in the primary itemLocation
        for (ItemLocation itemLocation : customerInventoryRecord.itemLocations) {
            boolean isPrimary = itemLocation.isPrimaryLocation;
            if (isPrimary && itemLocation.isActive && itemLocation.itemStorage != null) {
                for (ItemStorage storage : itemLocation.itemStorage) {
                    if (storage.stratificationRef.id.equals(accountabilityRecord.fromStratificationRef.id)
                            && stringUtil.equalsNullSafe(storage.lotNumber, accountabilityRecord.lotNumber)) {
                        customerItemStorage = storage;
                        break;
                    }
                }
            }
            if (customerItemStorage != null) {
                customerItemLocation = itemLocation;
                break;
            }
        }

        // If itemStorage NOT found at primary itemLocation, try to find it at ANY active itemLocation
        if (customerItemStorage == null) {
            for (ItemLocation itemLocation2 : customerInventoryRecord.itemLocations) {

                if (itemLocation2.isActive && itemLocation2.itemStorage != null) {
                    for (ItemStorage storage2 : itemLocation2.itemStorage) {
                        if (storage2.stratificationRef.id.equals(accountabilityRecord.fromStratificationRef.id)
                                && stringUtil.equalsNullSafe(storage2.lotNumber, accountabilityRecord.lotNumber)) {
                            customerItemStorage = storage2;
                            break;
                        }
                    }
                }
                if (customerItemStorage != null) {
                    customerItemLocation = itemLocation2;
                    break;
                }
            }
        }

        // Throw exception if itemStorage not found AND customer DID provide a lotNumber (which means lotNumber was invalid)
        if (customerItemStorage == null && accountabilityRecord.lotNumber != null) {
            throw new ApplicationException(
                    String.format("Unable to record customer loss. Could not find lotNumber %s in customer inventory.",
                            accountabilityRecord.lotNumber));
        }

        // Create additional variables needed for AccountabilityLog
        Date expirationDate = null;
        Date manufacturerDate = null;
        String customerItemLocationId = null;
        String customerItemStorageId = null;
        String accountabilityDescription = null;

        // Complete updates to itemStorage and itemLocation and set AccountabilityLog variable values
        if (customerItemStorage != null) {

            customerItemStorage.onHandQty -= accountabilityRecord.quantity;
            if (customerItemStorage.onHandQty < 0) {
                customerItemStorage.onHandQty = 0;
            }
            customerItemStorage.updatedDate = new Date();
            customerItemStorage.updatedBy = getCurrentUser().fullName;

            if (customerItemStorage.expirationDate != null) {
                expirationDate = customerItemStorage.expirationDate;
            }
            if (customerItemStorage.manufacturerDate != null) {
                manufacturerDate = customerItemStorage.manufacturerDate;
            }

            customerItemStorageId = customerItemStorage.itemStorageIdentifier;
            if (customerItemLocation != null) {
                customerItemLocationId = customerItemLocation.itemLocationIdentifier;
            }
            accountabilityDescription = ACCOUNTABILITY_DESCRIPTION_TURN_IN_LOSS;

        } else {
            accountabilityDescription = ACCOUNTABILITY_DESCRIPTION_TURN_IN_LOSS + " (unable to update Customer InventoryRecord).";
        }

        // Generate AccountabilityLogDO object and return it
        AccountabilityLog accountabilityLog = new AccountabilityLogBuilder()
                .accountabilityType(ACCOUNTABILITY_TYPE_CUSTOMER_RETURN)
                .accountabilityCode("TIL")
                .reasonCode("")
                .description(accountabilityDescription)
                .itemLocationId(customerItemLocationId)
                .storageRecordId(customerItemStorageId)
                .stratificationRef(accountabilityRecord.fromStratificationRef)
                .lotNumber(accountabilityRecord.lotNumber)
                .expirationDate(expirationDate)
                .manufacturerDate(manufacturerDate)
                .quantity(accountabilityRecord.quantity)
                .externalDocnum(accountabilityRecord.externalDocument)
                .comments(accountabilityRecord.comments)
                .inventoryRecord(customerInventoryRecord)
                .build();

        return accountabilityLog;
    }

    public Integer gainInventory(AccountabilityRecord accountabilityRecord) throws ApplicationException {

        // Get the Reference data...
        GainType gainType = gainTypeDao.findById(accountabilityRecord.gainTypeId);
        // Process the gain...
        return recordGain(accountabilityRecord, ACCOUNTABILITY_TYPE_INVENTORY_GAIN,
                gainType.code, gainType.reasonCode, gainType.description);
    }

    public Integer lossInventory(AccountabilityRecord accountabilityRecord) throws ApplicationException {

        // Get the Reference data...
        LossType lossType = lossTypeDao.findById(accountabilityRecord.lossTypeId);
        // Record the loss...
        return recordLoss(accountabilityRecord, "Inventory Loss",
                lossType.code, lossType.reasonCode, lossType.description);
    }

    public Integer destructInventory(AccountabilityRecord accountabilityRecord) throws ApplicationException {

        // Get the Reference data...
        DestructionMethod destructionMethod = destructionMethodDao.findById(accountabilityRecord.destructMethodId);
        // Record the loss...
        return recordLoss(accountabilityRecord, "Destruction",
                "DDL", "", destructionMethod.name);
    }

    public Integer customerReturn(AccountabilityRecord accountabilityRecord) throws ApplicationException {

        AccountabilityLog customerLossAccountabilityLog = null;
        boolean updateCustomerInventoryRecord = false;

        // Lookup supplier InventoryRecord
        InventoryRecord supplierInventoryRecord = inventoryRecordDao.findById(accountabilityRecord.inventoryRecordId);

        // Try to populate customer InventoryOwner and InventoryRecord
        InventoryRecord customerInventoryRecord = recordManager.getRecordByInvOwnerAndEnterpriseProductId(
                accountabilityRecord.returnCustomerNodeRef.id, supplierInventoryRecord.itemRef.enterpriseProductIdentifier);

        // If user wishes to update customer location balance or reduce customer demand BUT customer InventoryRecord was NOT found,
        // throw exception.
        // If user specifies a lotNumber, and it is NOT found in customer InventoryRecord, throw exception.
        if ((accountabilityRecord.updateCustomerLocationBalance != null && accountabilityRecord.updateCustomerLocationBalance) ||
                (accountabilityRecord.reduceCustomerDemand != null && accountabilityRecord.reduceCustomerDemand)) {

            if (customerInventoryRecord == null) {
                throw new ApplicationException("Cannot complete action. Inventory not found for specified customer.");
            }
            if (accountabilityRecord.lotNumber != null) {
                if (recordManager.findItemStorageByLotNumber(customerInventoryRecord, accountabilityRecord.lotNumber) == null) {
                    throw new ApplicationException("Cannot complete action. This lot number not found in customer inventory.");
                 }
                }
            }

        // Ensure necessary fields are populated to process supplier loss and customer gain
        // If storageRecordId is populated, good to go.
        // Otherwise, need to rely on fromItemLocationId and fromStratificationRef
        if (accountabilityRecord.storageRecordId == null) {
            setFromItemLocationIdToPrimaryIfNull(accountabilityRecord, supplierInventoryRecord);
            setStratificationRefToServiceableIfNull(accountabilityRecord);
        }

        // If "update customer location balance" checked, update customer InventoryRecord
        if (accountabilityRecord.updateCustomerLocationBalance != null && accountabilityRecord.updateCustomerLocationBalance) {

            customerLossAccountabilityLog = recordCustomerLoss(accountabilityRecord, customerInventoryRecord);

            if (customerLossAccountabilityLog != null && customerLossAccountabilityLog.description.equals(ACCOUNTABILITY_DESCRIPTION_TURN_IN_LOSS)) {
                updateCustomerInventoryRecord = true;
            }
        }
          String locationId = findLocationIdFromStorageId(accountabilityRecord.storageRecordId, customerInventoryRecord.itemLocations);
        InventoryPlanning planning = planningManager.getInventoryPlanningByRecordIdAndItemLocId(customerInventoryRecord.getId(),
                                                                                                locationId);
        //  If "reduce demand" is checked, decrease demand on the customer inventory record
        if (accountabilityRecord.reduceCustomerDemand != null && accountabilityRecord.reduceCustomerDemand) {
            // Find demand for current month and update it if current demand exists
            if (planning.inventoryDemand != null
                    && !planning.inventoryDemand.isEmpty()) {

                for (InventoryDemand inventoryDemand : planning.inventoryDemand) {
                    if (dateUtil.getMonthsSince(inventoryDemand.demandDate) == 0) {
                        Integer newDemandQty = inventoryDemand.demandQty - accountabilityRecord.quantity;
                        if (newDemandQty < 0) {
                            newDemandQty = 0;
                        }
                        inventoryDemand.demandQty = newDemandQty;
                        break;
                    }
                }
                updateCustomerInventoryRecord = true;
            }
        }

        //  If "issue credit" is checked, then call funds update to the customer funds to increase credit $
        if (accountabilityRecord.issueCustomerCredit != null && accountabilityRecord.issueCustomerCredit) {
            // TODO call funds manager to update credits on customer account...
            // TODO Also make sure R-sales and/or n-sales gets updated for Log.
        }

        // Customer InventoryRecord updated without exception.  Now, process supplier gain.
        // TODO Maybe make the below recordGain method not do the DB update and just return AccountabilityLogDO, so we can do ALL DB writes at once at end
        Integer ret = recordGain(accountabilityRecord, ACCOUNTABILITY_TYPE_CUSTOMER_RETURN,
                "TIG", "",
                String.format("Turn-In-Gain from %s.", accountabilityRecord.returnCustomerNodeRef.name),
                supplierInventoryRecord);

        // Perform DB writes for customer-related updates
        if (customerLossAccountabilityLog != null) {
            accountabilityLogDao.insert(customerLossAccountabilityLog);
        }
        if (updateCustomerInventoryRecord) {
            inventoryRecordDao.update(customerInventoryRecord);
            planningManager.updatePlanningRecord(planning);
        }

        return ret;
    }

    private String findLocationIdFromStorageId(String storageId, List<ItemLocation> locations) {
        String locationId = "";
        for (ItemLocation itemLocation : locations) {
            for(ItemStorage storage: itemLocation.itemStorage) {
                if (storage.itemStorageIdentifier.equalsIgnoreCase(storageId)) {
                  locationId = itemLocation.itemLocationIdentifier;
                  break;
                }
            }
        }
        return locationId;
    }

    public InventoryReturn recordCommercialReturn(AccountabilityRecord accountabilityRecord)
            throws ApplicationException {

        ItemLocation losingItemLocation = null;

        // Get the Reference data...
        ReturnStatus returnStatus = returnStatusDao.getStatusByName(RETURN_STATUS_READY_FOR_PICKUP);

        // Get the Inventory record information
        InventoryRecord invRecordReturn = inventoryRecordDao.findById(accountabilityRecord.inventoryRecordId);

        // Verify that AccountabilityRecord returnCustomerNodeRef matches InventoryOwnerRef
        if (!accountabilityRecord.returnCustomerNodeRef.id.equals(invRecordReturn.inventorySystemRef.organizationId)) {
            throw new ApplicationException(
                    "The Customer should match with the inventory system from the InventoryRecord !");
        }

        // Set accountabilityRecord.fromItemLocationId to primary itemLocation if it isn't set
        setFromItemLocationIdToPrimaryIfNull(accountabilityRecord, invRecordReturn);

        // Set accountabilityRecord.fromStratificationRef to Serviceable if it isn't set
        setStratificationRefToServiceableIfNull(accountabilityRecord);

        // Determine the losing itemLocation and itemStorage
        if (accountabilityRecord.storageRecordId != null) {
            for (ItemLocation loc : invRecordReturn.itemLocations) {
                if (loc.itemStorage != null) {
                    for (ItemStorage s : loc.itemStorage) {
                        if (s.itemStorageIdentifier.equals(accountabilityRecord.storageRecordId)) {
                            losingItemLocation = loc;
                            break;
                        }
                    }
                }
                if (losingItemLocation != null) {
                    break;
                }
            }
        } else {
            for (ItemLocation loc2 : invRecordReturn.itemLocations) {
               if (loc2.itemLocationIdentifier.equals(accountabilityRecord.fromItemLocationId)) {
                    if (loc2.itemStorage != null) {
                        for (ItemStorage s2 : loc2.itemStorage) {
                            if (s2.stratificationRef.id.equals(accountabilityRecord.fromStratificationRef.id) &&
                                    stringUtil.equalsNullSafe(s2.lotNumber, accountabilityRecord.lotNumber)) {
                                losingItemLocation = loc2;
                                break;
                            }
                        }
                    }
                    break;
                }
            }
        }

        if (losingItemLocation == null) {
            throw new ApplicationException(
                    "Cannot perform commercial return. Cannot identify losing itemLocation based on params entered.");
        }

        // Create the InventoryReturn Document.
        InventoryReturn inventoryReturn = generateInventoryReturn(accountabilityRecord, invRecordReturn,
                losingItemLocation, returnStatus);

        // Decrease the On hand Quantity from the Returning customer.
        lossInventory(accountabilityRecord);

        // All good, no exceptions, write return record to the DB
        inventoryReturnDao.insert(inventoryReturn);

        return inventoryReturn;
    }

    AccountabilityLog transferQuantityFrom(AccountabilityRecord accountabilityRecord, InventoryRecord invRecord,
                                             ItemStorage losingItemStorage)
            throws ApplicationException {

        ItemLocation losingItemLocation = null;

        for (ItemLocation itemLocation : invRecord.itemLocations) {
            for (ItemStorage storage : itemLocation.itemStorage) {

                if (storage == losingItemStorage) {  // use of '==' is intentional---looking for exact object reference

                    storage.onHandQty -= accountabilityRecord.quantity;
                    if (storage.onHandQty < 0) {
                        throw new ApplicationException(
                                String.format(
                                        "Unable to transfer inventory. Specified storageRecordId %s has insufficient onHandQty.",
                                        storage.itemStorageIdentifier));
                    }
                    storage.updatedDate = new Date();
                    storage.updatedBy = getCurrentUser().fullName;

                    losingItemLocation = itemLocation;
                    break;
                }
            }
            if (losingItemLocation != null) {
                break;
            }
        }

        // Should never happen unless there is a concurrency issue
        if (losingItemLocation == null) {
            throw new ApplicationException("Unable to handle 'from' portion of inventory transfer. Could not match losing itemLocation and itemStorage.");
        }

        // Create "Transfer From" (losing) accountabilityLogDO first, before handling potential removal of itemStorage
        AccountabilityLog transferFromLog = new AccountabilityLogBuilder()
                .accountabilityType("Inventory Transfer")
                .accountabilityCode("ITL")
                .reasonCode("")
                .description(String.format("Quantity Transfer from %s", losingItemStorage.stratificationRef.name))
                .itemLocationId(losingItemLocation.itemLocationIdentifier)
                .storageRecordId(losingItemStorage.itemStorageIdentifier)
                .stratificationRef(losingItemStorage.stratificationRef)
                .lotNumber(losingItemStorage.lotNumber)
                .expirationDate(losingItemStorage.expirationDate)
                .manufacturerDate(losingItemStorage.manufacturerDate)
                .quantity(accountabilityRecord.quantity)
                .externalDocnum(accountabilityRecord.externalDocument)
                .comments(accountabilityRecord.comments)
                .inventoryRecord(invRecord)
                .build();

        // Handle potential removal of itemStorage
        handleLosingItemStorage(losingItemLocation.itemStorage, losingItemStorage);

        // Return the new AccountabilityLogDO
        return transferFromLog;
    }

    AccountabilityLog transferQuantityTo(AccountabilityRecord accountabilityRecord, InventoryRecord invRecord,
                                           ItemStorage losingItemStorage, boolean isRunningINRMethod)
            throws ApplicationException {

        ItemStorage gainingItemStorage = null;
        ItemLocation gainingItemLocation = null;
        Integer quantity = isRunningINRMethod ? accountabilityRecord.issueQuantity : accountabilityRecord.quantity;

        for (ItemLocation itemLocation : invRecord.itemLocations) {

            if (itemLocation.locationRef.id.equals(accountabilityRecord.transferToLocationId)) {

                for (ItemStorage itemStorage : itemLocation.itemStorage) {

                    if (itemStorage.stratificationRef.id.equals(accountabilityRecord.transferToStratificationRef.id)
                            && stringUtil.equalsNullSafe(itemStorage.lotNumber, losingItemStorage.lotNumber)) {

                        itemStorage.onHandQty += quantity;
                        itemStorage.updatedDate = new Date();
                        itemStorage.updatedBy = getCurrentUser().fullName;

                        gainingItemStorage = itemStorage;
                        break;
                    }
                }
                if (gainingItemStorage == null) {
                    // No itemStorage found with the proper stratification/condition...create one
                    ItemStorage newItemStorage;
                    if (losingItemStorage.lotNumber != null) {
                        newItemStorage = recordManager.generateNewItemStorage(
                                accountabilityRecord.transferToStratificationRef, losingItemStorage.lotNumber, null, null, invRecord, false);
                    } else {
                        newItemStorage = recordManager.generateNewItemStorage(accountabilityRecord.transferToStratificationRef);
                    }

                    newItemStorage.onHandQty = quantity;
                    itemLocation.itemStorage.add(newItemStorage);

                    gainingItemStorage = newItemStorage;
                }
            }
            if (gainingItemStorage != null) {
                gainingItemLocation = itemLocation;
                if (isRunningINRMethod && accountabilityRecord.recordDemand.equals(Boolean.TRUE)) {
                    planningManager.updateDemand(invRecord.getId(), gainingItemLocation.itemLocationIdentifier, new Date(), quantity);
                }
                break;
            }
        }

        // Specified itemLocation doesn't exist in this InventoryRecord. Create it.
        if (gainingItemStorage == null) {

            ItemLocation newItemLocation;
            StorageLocation storageLocation = storageLocationDao.findById(accountabilityRecord.transferToLocationId);
            StorageLocationRef newInventoryLocationRef = storageLocation.getRef();

            if (losingItemStorage.lotNumber != null) {
                newItemLocation = recordManager.createNewItemLocation(
                        newInventoryLocationRef, accountabilityRecord.transferToStratificationRef,
                        true, true, losingItemStorage.lotNumber, invRecord,
                        false, true, true);
            } else {
                newItemLocation = recordManager.createNewItemLocation(
                        newInventoryLocationRef, accountabilityRecord.transferToStratificationRef, true,
                        true, true);
            }

            newItemLocation.itemStorage.get(0).onHandQty = quantity;
            invRecord.itemLocations.add(newItemLocation);

            gainingItemLocation = newItemLocation;
            gainingItemStorage = newItemLocation.itemStorage.get(0);
            if (isRunningINRMethod && accountabilityRecord.recordDemand.equals(Boolean.TRUE)) {
                planningManager.updateDemand(invRecord.getId(), gainingItemLocation.itemLocationIdentifier, new Date(), quantity);
            } else {
                planningManager.createOrUpdatePlanningRecord(invRecord, gainingItemLocation.itemLocationIdentifier);
            }
        }

        // Create "Transfer To" (gaining) AccountabilityLogDO
        AccountabilityLog transferToLog = new AccountabilityLog();
        if (!isRunningINRMethod) {
             transferToLog = new AccountabilityLogBuilder()
                    .accountabilityType("Inventory Transfer")
                    .accountabilityCode("ITG")
                    .reasonCode("")
                    .description(String.format("Quantity transfer to %s", accountabilityRecord.transferToStratificationRef.name))
                    .itemLocationId(gainingItemLocation.itemLocationIdentifier)
                    .storageRecordId(gainingItemStorage.itemStorageIdentifier)
                    .stratificationRef(accountabilityRecord.transferToStratificationRef)
                    .lotNumber(gainingItemStorage.lotNumber)
                    .expirationDate(gainingItemStorage.expirationDate)
                    .manufacturerDate(gainingItemStorage.manufacturerDate)
                    .quantity(accountabilityRecord.quantity)
                    .externalDocnum(accountabilityRecord.externalDocument)
                    .comments(accountabilityRecord.comments)
                    .inventoryRecord(invRecord)
                    .build();
        } else {
            transferToLog = new AccountabilityLogBuilder()
                    .accountabilityType(ACCOUNTABILITY_TYPE_RECEIPT_NON_ROUTINE)
                    .accountabilityCode("RNR")
                    .itemLocationId(gainingItemLocation.itemLocationIdentifier)
                    .storageRecordId(gainingItemStorage.itemStorageIdentifier)
                    .stratificationRef(accountabilityRecord.transferToStratificationRef)
                    .lotNumber(gainingItemStorage.lotNumber)
                    .expirationDate(gainingItemStorage.expirationDate)
                    .manufacturerDate(gainingItemStorage.manufacturerDate)
                    .quantity(accountabilityRecord.issueQuantity)
                    .inventoryRecord(invRecord)
                    .build();
        }

        // Return the new AccountabilityLogDO
        return transferToLog;
    }

    public AccountabilityLog saveAccountabilityLog(AccountabilityLog accountabilityLog) {
        accountabilityLog.createdDate = new Date();
        accountabilityLog.createdBy = AccountabilityManager.this.getCurrentUser().fullName;
        return accountabilityLogDao.insert(accountabilityLog);
    }

    public InventoryRecord transferQuantity(AccountabilityRecord accountabilityRecord) throws ApplicationException {

        // Set key values
        String transferToStorageAreaId = accountabilityRecord.transferToStorageAreaId;
        String transferToLocationId = accountabilityRecord.transferToLocationId;
        StratificationRef transferToStratificationRef = accountabilityRecord.transferToStratificationRef;

        String transferFromItemStorageId = accountabilityRecord.storageRecordId;
        String transferFromItemLocationId = accountabilityRecord.fromItemLocationId;
        StratificationRef transferFromStratificationRef = accountabilityRecord.fromStratificationRef;

        // Throw exception if key values are missing
        if (transferToStorageAreaId == null || transferToLocationId == null || transferToStratificationRef == null) {
            throw new ApplicationException("Unable to transfer inventory. AccountabilityRecord must include transferToStorageAreaId, transferToLocationId and transferToStratificationRef.");
        }
        if (transferFromItemStorageId == null && (transferFromItemLocationId == null || transferFromStratificationRef == null)) {
            throw new ApplicationException(
                    "Unable to transfer inventory. AccountabilityRecord must either include storageRecordId, or (fromItemLocationId and fromStratificationRef).");
        }

        // Get the InventoryRecord
        InventoryRecord inventoryRecord = inventoryRecordDao.findById(accountabilityRecord.inventoryRecordId);

        // Identify the "losing" itemStorage object. Throw exception if unable to find it.
        ItemStorage losingItemStorage = null;
        if (transferFromItemStorageId != null) {
            losingItemStorage = recordManager.getItemStorageById(inventoryRecord, transferFromItemStorageId);
        } else {
            losingItemStorage = recordManager.getItemStorageByLocationStratificationLotNum(
                    inventoryRecord, transferFromItemLocationId, transferFromStratificationRef, accountabilityRecord.lotNumber);
        }
        if (losingItemStorage == null) {
            throw new ApplicationException(
                    "Unable to transfer inventory. Cannot find losing itemStorage based on params provided.");
        }

        // Handle the "Transfer To" (gaining) portion of the operation first
        AccountabilityLog transferToLog = transferQuantityTo(accountabilityRecord, inventoryRecord, losingItemStorage, false);

        // Handle the "Transfer From" (losing) portion of this operation next
        AccountabilityLog transferFromLog = transferQuantityFrom(accountabilityRecord, inventoryRecord, losingItemStorage);

        // Since everything completed OK, finally, run all the DB updates and return the InventoryRecord
        accountabilityLogDao.insert(transferToLog);
        accountabilityLogDao.insert(transferFromLog);
        InventoryRecord retval = inventoryRecordDao.update(inventoryRecord);

        return retval;
    }

    void setFromItemLocationIdToPrimaryIfNull(AccountabilityRecord accountabilityRecord,
                                              InventoryRecord inventoryRecord)
            throws ApplicationException {
        // Set fromItemLocationId to the primary itemLocation for that InventoryRecord, if it is null
        if (accountabilityRecord.fromItemLocationId == null) {
            ItemLocation supplierPrimaryItemLocation = recordManager.getPrimaryItemLocation(inventoryRecord);
            if (supplierPrimaryItemLocation == null) {
                throw new ApplicationException(
                        "Unable to process: fromItemLocationId is null and InventoryRecord has no primary itemLocation.");
            }
            accountabilityRecord.fromItemLocationId = supplierPrimaryItemLocation.itemLocationIdentifier;
        }
    }

    void setStratificationRefToServiceableIfNull(AccountabilityRecord accountabilityRecord) {
        // Set stratificationRef to default of Serviceable if it is not populated
        if (accountabilityRecord.fromStratificationRef == null ||
                accountabilityRecord.fromStratificationRef.id == null ||
                accountabilityRecord.fromStratificationRef.name == null) {
            accountabilityRecord.fromStratificationRef = recordManager.getStratificationRefFromName(SERVICEABLE);
        }
    }

    void handleLosingItemStorage(List<ItemStorage> storageList, ItemStorage s) {
        // if appropriate, remove itemStorage from array or clear lotNumber and related fields
        if (recordManager.okToDeleteItemStorage(storageList, s)) {
            storageList.remove(s);
        } else {
            if (!recordManager.itemStorageHasQuantity(s)) {
                recordManager.clearLotSpecificFieldsInItemStorage(s);
            }
        }
    }

    InventoryReturn generateInventoryReturn(AccountabilityRecord accountabilityRecord,
                                            InventoryRecord inventoryRecord,
                                            ItemLocation losingItemLocation,
                                            ReturnStatus returnStatus) {

        // TODO add item or item ref to InventoryReturn
        InventoryReturn retval = new InventoryReturn();
        retval.inventorySystemRef = inventoryRecord.inventorySystemRef;
        retval.inventoryRecordRefId = accountabilityRecord.inventoryRecordId;
        retval.itemManufacturer = inventoryRecord.itemRef.manufacturer;
        retval.itemId = inventoryRecord.itemRef.getId();
        retval.longItemDescription = inventoryRecord.itemRef.longItemDescription;
        retval.enterpriseProductIdentifier = inventoryRecord.itemRef.enterpriseProductIdentifier;
        retval.itemLocationId = losingItemLocation.itemLocationIdentifier;
        retval.itemLocationName = losingItemLocation.locationRef.name;
        retval.storageRecordId = accountabilityRecord.storageRecordId;
        retval.lotNumber = accountabilityRecord.lotNumber;
        retval.returnCustomerNodeRef = accountabilityRecord.returnCustomerNodeRef;
        retval.returnQuantity = accountabilityRecord.quantity;
        retval.unitOfInventory = inventoryRecord.unitOfInventory.name;
        retval.unitOfInventoryPrice = inventoryRecord.movingAverageCost;
        retval.unitOfInventoryQty = inventoryRecord.unitOfInventory.packageBase.qty;
        retval.returnReason = accountabilityRecord.comments;
        retval.returnStatusRef.id = returnStatus.getId();
        retval.returnStatusRef.name = returnStatus.name;

        // Update History portion of the InventoryReturn
        ReturnHistory returnHistory = new ReturnHistory();
        returnHistory.updatedBy = getCurrentUser().fullName;
        returnHistory.updatedDate = new Date();
        returnHistory.updatedStatusRef.id = returnStatus.getId();
        returnHistory.updatedStatusRef.name = returnStatus.name;
        retval.returnHistory.add(returnHistory);

        // Add audit fields etc.
        retval.createdBy = getCurrentUser().fullName;
        retval.createdDate = new Date();
        retval.isActive = true;

        // Done!
        return retval;
    }

    public GainType getGainType(String gainTypeName) {
        // 1. Get the Reference data...
        GainType gainType = gainTypeDao.findByName(gainTypeName);
        return gainType;
    }

    public LossType getLossType(String lossTypeName) {
        // 1. Get the Reference data...
        LossType lossType = lossTypeDao.findByName(lossTypeName);
        return lossType;
    }

    public List<LossType> getLossTypes() {
        return lossTypeDao.findAll();
    }

    public List<AccountabilityLog> getAccountabilityLogsByItemLocationId(String itemLocationId) {
        return accountabilityLogDao.getAccountabilityLogsByItemLocationId(itemLocationId);
    }

    public List<GainType> getGainTypes() {
        return gainTypeDao.findAll();
    }

    public List<DestructionMethod> getDestructionMethods() {
        return destructionMethodDao.findAll();
    }


    // Inner class using 'builder' pattern to create AccountabilityLogDOs (created this to replace previous method that had huge amount of params)
    class AccountabilityLogBuilder {

        private AccountabilityLog accountabilityLogDO = new AccountabilityLog();

        public AccountabilityLogBuilder accountabilityType(String accountabilityType) {
            this.accountabilityLogDO.accountabilityType = accountabilityType;
            return this;
        }

        public AccountabilityLogBuilder accountabilityCode(String accountabilityCode) {
            this.accountabilityLogDO.accountabilityCode = accountabilityCode;
            return this;
        }

        public AccountabilityLogBuilder reasonCode(String reasonCode) {
            this.accountabilityLogDO.reasonCode = reasonCode;
            return this;
        }

        public AccountabilityLogBuilder description(String description) {
            this.accountabilityLogDO.description = description;
            return this;
        }

        public AccountabilityLogBuilder itemLocationId(String itemLocationId) {
            this.accountabilityLogDO.itemLocationId = itemLocationId;
            return this;
        }

        public AccountabilityLogBuilder stratificationRef(StratificationRef stratificationRef) {
            this.accountabilityLogDO.stratificationRef = stratificationRef;
            return this;
        }

        public AccountabilityLogBuilder lotNumber(String lotNumber) {
            this.accountabilityLogDO.lotNumber = lotNumber;
            return this;
        }

        public AccountabilityLogBuilder expirationDate(Date expirationDate) {
            this.accountabilityLogDO.expirationDate = expirationDate;
            return this;
        }

        public AccountabilityLogBuilder manufacturerDate(Date manufacturerDate) {
            this.accountabilityLogDO.manufacturerDate = manufacturerDate;
            return this;
        }

        public AccountabilityLogBuilder quantity(Integer quantity) {
            this.accountabilityLogDO.quantity = quantity;
            return this;
        }

        public AccountabilityLogBuilder storageRecordId(String storageRecordId) {
            this.accountabilityLogDO.storageRecordId = storageRecordId;
            return this;
        }

        public AccountabilityLogBuilder externalDocnum(String externalDocnum) {
            this.accountabilityLogDO.externalDocnum = externalDocnum;
            return this;
        }

        public AccountabilityLogBuilder comments(String comments) {
            this.accountabilityLogDO.comments = comments;
            return this;
        }

        public AccountabilityLogBuilder inventoryRecord(InventoryRecord inventoryRecord) {
            if (inventoryRecord != null) {
                this.accountabilityLogDO.inventoryRecordRefId = inventoryRecord.getId();
                this.accountabilityLogDO.unitOfInventory = inventoryRecord.unitOfInventory.name;
                this.accountabilityLogDO.unitOfInventoryPrice = inventoryRecord.movingAverageCost;
                this.accountabilityLogDO.unitOfInventoryQty = inventoryRecord.unitOfInventory.packageBase.qty;
                this.accountabilityLogDO.commodityType = inventoryRecord.itemRef.commodityType;
            }
            return this;
        }

        public AccountabilityLog build() {
            this.accountabilityLogDO.createdDate = new Date();
            this.accountabilityLogDO.createdBy = AccountabilityManager.this.getCurrentUser().fullName;
            return this.accountabilityLogDO;
        }
    }

    public InventoryRecord createAccountabilityEventHistory(String action, EBusinessEventType eventType, String documentNumber,
                                                             InventoryRecord inventoryRecord) {
        return businessEventProcessor.handleEvent(this, businessEventHistory ->  {
            businessEventHistory.microservice = EMicroservice.Inventory;
            businessEventHistory.businessEventType = eventType;
            InventoryRecordBusinessEvent inventoryRecordBusinessEvent = new InventoryRecordBusinessEvent();
            inventoryRecordBusinessEvent.action = action;
            inventoryRecordBusinessEvent.inventoryRecord = inventoryRecord;
            businessEventHistory.inventoryRecordBusinessEvent = inventoryRecordBusinessEvent;
            businessEventHistory.documentId = documentNumber;
            return inventoryRecord;
        });
    }

    public AccountabilityRecordDTO issueNonRoutine(AccountabilityRecord accountabilityRecord) {

        AccountabilityRecordDTO accountabilityRecordDTO = null;
        InventoryRecord issuingCustomerInvRecord = recordManager.getRecordById(accountabilityRecord.inventoryRecordId);
        ItemStorage losingItemStorage = recordManager.getItemStorageById(issuingCustomerInvRecord, accountabilityRecord.storageRecordId);
        InventoryRecord receivingCustomerRecord = recordManager.getRecordByOwnerAndProduct(accountabilityRecord.returnCustomerNodeRef.getId(),
                issuingCustomerInvRecord.itemRef.enterpriseProductIdentifier);
        if (receivingCustomerRecord == null) {
            throw new ApplicationException("Inventory Record doesn't exist for receiving customer");
        }

            AccountabilityLog issueNonRoutineAccountabilityLog = reducingQtyFromIssuingCustomer(accountabilityRecord, issuingCustomerInvRecord, losingItemStorage);
            AccountabilityLog receiptNonRoutineLog = transferQuantityTo(accountabilityRecord, receivingCustomerRecord, losingItemStorage, true);
                if (receiptNonRoutineLog != null) {
                    accountabilityRecordDTO = new AccountabilityRecordDTO();
                    createAccountabilityEventHistory(ACCOUNTABILITY_TYPE_ISSUE_NON_ROUTINE, EBusinessEventType.ISSUE_NON_ROUTINE,
                            accountabilityRecord.issuingCustomerDocNum, issuingCustomerInvRecord);
                    accountabilityRecordDTO.issuingCustomerRecord = issuingCustomerInvRecord;


                    createAccountabilityEventHistory(ACCOUNTABILITY_TYPE_RECEIPT_NON_ROUTINE, EBusinessEventType.RECEIPT_NON_ROUTINE,
                            accountabilityRecord.receivingCustomerDocNum, receivingCustomerRecord);
                    accountabilityRecordDTO.receivingCustomerRecord = receivingCustomerRecord;

                    accountabilityRecordDTO.transferFromAccountabilityLog = issueNonRoutineAccountabilityLog;
                    accountabilityRecordDTO.transferToAccountabilityLog = receiptNonRoutineLog;

                }

        return accountabilityRecordDTO;
    }

    private AccountabilityLog reducingQtyFromIssuingCustomer(AccountabilityRecord accountabilityRecord,
                                                       InventoryRecord issuingInvRecord,
                                                       ItemStorage losingStorage) {
        for (ItemLocation location: issuingInvRecord.itemLocations) {
            if (accountabilityRecord.fromItemLocationId.equalsIgnoreCase(location.itemLocationIdentifier)) {
                for (ItemStorage storage : location.itemStorage) {
                    if (storage == losingStorage) {
                        storage.onHandQty -= accountabilityRecord.issueQuantity;
                        storage.updatedDate = new Date();
                        storage.updatedBy = recordManager.getCurrentUser().fullName;
                    }
                }
            }
        }

       return  new AccountabilityLogBuilder()
               .accountabilityType(ACCOUNTABILITY_TYPE_ISSUE_NON_ROUTINE)
               .accountabilityCode("INR")
               .itemLocationId(accountabilityRecord.fromItemLocationId)
               .storageRecordId(losingStorage.itemStorageIdentifier)
               .stratificationRef(losingStorage.stratificationRef)
               .lotNumber(losingStorage.lotNumber)
               .expirationDate(losingStorage.expirationDate)
               .manufacturerDate(losingStorage.manufacturerDate)
               .quantity(accountabilityRecord.issueQuantity)
               .inventoryRecord(issuingInvRecord)
               .build();
    }

}
