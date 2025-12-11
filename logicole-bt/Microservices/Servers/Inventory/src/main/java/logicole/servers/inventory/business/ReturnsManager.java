package logicole.servers.inventory.business;

import logicole.common.datamodels.inventory.*;
import logicole.common.datamodels.inventory.Return.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.business.BaseManager;
import logicole.servers.inventory.dao.*;

import java.util.Date;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ReturnsManager extends BaseManager {
    @Inject
    InventoryReturnDao inventoryReturnDao;
    @Inject
    ReturnTypeDao returnTypeDao;
    @Inject
    ReturnStatusDao returnStatusDao;
    @Inject
    InventoryRecordDao inventoryRecordDao;
    @Inject
    AccountabilityLogDao accountabilityLogDao;

    public InventoryReturn getInventoryReturnById(String inventoryReturnId) {
        return inventoryReturnDao.findById(inventoryReturnId);
    }

    public List<InventoryReturn> getInventoryReturnsByOrgId(String orgId) {
        return inventoryReturnDao.getReturnsByOrgId(orgId);
    }

    public List<ReturnType> getReturnTypes() {
        return returnTypeDao.findAll();
    }

    public InventoryReturn saveReturnInfo(InventoryReturn returnRecord) throws ApplicationException {

        InventoryReturn inventoryReturn = inventoryReturnDao.findById(returnRecord.getId());
        int quantityDiff = inventoryReturn.returnQuantity - returnRecord.returnQuantity;

        // If return quantity is different, update inventory record
        if (quantityDiff != 0) {
            this.updateItemOnHandQty(returnRecord.inventoryRecordRefId, returnRecord.itemLocationId, returnRecord.storageRecordId, quantityDiff);

            // Write a history on the update...
            List<ReturnHistory> returnHistoryList = inventoryReturn.returnHistory;
            ReturnHistory returnHistory = new ReturnHistory();
            returnHistory.updatedDate = new Date();
            returnHistory.updatedBy = getCurrentUser().fullName;
            returnHistory.updatedStatusRef.name = "Return quantity updated from " + inventoryReturn.returnQuantity.toString() +
                    " to " + returnRecord.returnQuantity.toString();
            returnHistoryList.add(returnHistory);
            inventoryReturn.returnHistory = returnHistoryList;

            // Write the Accountability Log if it is successfully updated...
            AccountabilityLog accountabilityLog = new AccountabilityLog();

            if (quantityDiff < 0) {
                accountabilityLog.accountabilityType = "Inventory Loss";
            } else {
                accountabilityLog.accountabilityType = "Inventory Gain";
            }
            accountabilityLog.description = "Return Adjustment";
            accountabilityLog.quantity = Math.abs(quantityDiff);
            accountabilityLog.inventoryRecordRefId = inventoryReturn.inventoryRecordRefId;
            accountabilityLog.itemLocationId = inventoryReturn.itemLocationId;
            accountabilityLog.storageRecordId = inventoryReturn.storageRecordId;
            accountabilityLog.comments = returnHistory.updatedStatusRef.name;
            accountabilityLog.unitOfInventory = inventoryReturn.unitOfInventory;
            accountabilityLog.unitOfInventoryPrice = inventoryReturn.unitOfInventoryPrice;
            accountabilityLog.unitOfInventoryQty = inventoryReturn.unitOfInventoryQty;
            accountabilityLog.createdBy = getCurrentUser().fullName;
            accountabilityLog.createdDate = new Date();

            accountabilityLogDao.insert(accountabilityLog);
        }

        inventoryReturn.returnQuantity = returnRecord.returnQuantity;
        inventoryReturn.returnReason = returnRecord.returnReason;
        inventoryReturnDao.update(inventoryReturn);

        return inventoryReturn;
    }

    public InventoryReturn saveReturnPickupInfo(InventoryReturn returnRecord) {
        InventoryReturn inventoryReturn = inventoryReturnDao.findById(returnRecord.getId());

        inventoryReturn.callNumber = returnRecord.callNumber;

        ReturnPickup returnPickup = new ReturnPickup();
        returnPickup.referenceDoc = returnRecord.returnPickup.referenceDoc;
        returnPickup.comments = returnRecord.returnPickup.comments;
        returnPickup.pickupDate = returnRecord.returnPickup.pickupDate;
        returnPickup.pocFirstName = returnRecord.returnPickup.pocFirstName;
        returnPickup.pocLastName = returnRecord.returnPickup.pocLastName;
        returnPickup.pocPhone = returnRecord.returnPickup.pocPhone;
        returnPickup.pocEmail = returnRecord.returnPickup.pocEmail;

        inventoryReturn.returnPickup = returnPickup;

        // Change the current status to Disposition Pending.
        ReturnStatusRef returnStatusRef = new ReturnStatusRef();
        ReturnStatus disposition = returnStatusDao.getStatusByName("Disposition Pending");
        returnStatusRef.id = disposition.getId();
        returnStatusRef.name = disposition.name;

        inventoryReturn.returnStatusRef = returnStatusRef;

        // Write a history on the update...
        List<ReturnHistory> returnHistoryList = returnRecord.returnHistory;
        ReturnHistory returnHistory = new ReturnHistory();
        returnHistory.updatedDate = new Date();
        returnHistory.updatedBy = getCurrentUser().fullName;
        returnHistory.updatedStatusRef = returnStatusRef;
        returnHistoryList.add(returnHistory);

        inventoryReturn.returnHistory = returnHistoryList;

        // Update the Return document.
        inventoryReturnDao.update(inventoryReturn);

        return inventoryReturn;
    }

    public InventoryReturn saveReturnDispositionInfo(String dispositionType, InventoryReturn returnRecord) {

        ReturnTypeRef returnTypeRef = new ReturnTypeRef();

        ReturnDestruction returnDestroy = new ReturnDestruction();
        ReturnCheck returnCheck = new ReturnCheck();
        ReturnVendor vendorInfo = new ReturnVendor();
        ReturnPrimeVendor primeVendorInfo = new ReturnPrimeVendor();

        InventoryReturn inventoryReturn = inventoryReturnDao.findById(returnRecord.getId());

        ReturnStatus finalReview = returnStatusDao.getStatusByName("Final Review");

        ReturnStatusRef returnStatusRef = new ReturnStatusRef();
        returnStatusRef.id = finalReview.getId();
        returnStatusRef.name = finalReview.name;

        // Set the Prime Vendor Info...
        if (dispositionType.equals("Prime Vendor Credit")) {
            primeVendorInfo.comments = returnRecord.returnPrimeVendor.comments;
            primeVendorInfo.primeVendorRef = returnRecord.returnPrimeVendor.primeVendorRef;
            primeVendorInfo.creditAccount = returnRecord.returnPrimeVendor.creditAccount;
            primeVendorInfo.creditAmount = returnRecord.returnPrimeVendor.creditAmount;

            inventoryReturn.returnPrimeVendor = primeVendorInfo;

            // Set the Return Type..
            ReturnType returnPrimeVendor = returnTypeDao.getReturnTypeByName("Prime Vendor Credit");
            returnTypeRef.id = returnPrimeVendor.getId();
            returnTypeRef.name = returnPrimeVendor.name;
        }

        if (dispositionType.equals("Credit")) {
            // Set the Prime Vendor Info...
            vendorInfo.comments = returnRecord.returnVendor.comments;
            vendorInfo.vendor = returnRecord.returnVendor.vendor;
            vendorInfo.creditAmount = returnRecord.returnVendor.creditAmount;
            vendorInfo.status = returnRecord.returnVendor.status;

            inventoryReturn.returnVendor = vendorInfo;

            // Set the Return Type..
            ReturnType returnVendor = returnTypeDao.getReturnTypeByName("Credit");
            returnTypeRef.id = returnVendor.getId();
            returnTypeRef.name = returnVendor.name;
        }

        if (dispositionType.equals("Check")) {
            returnCheck.amount = returnRecord.returnCheck.amount;
            returnCheck.checkDate = returnRecord.returnCheck.checkDate;
            returnCheck.checkFrom = returnRecord.returnCheck.checkFrom;
            returnCheck.checkNumber = returnRecord.returnCheck.checkNumber;
            returnCheck.comments = returnRecord.returnCheck.comments;

            inventoryReturn.returnCheck = returnCheck;

            // Set the Return Type..
            ReturnType returnTypeCheck = returnTypeDao.getReturnTypeByName("Check");
            returnTypeRef.id = returnTypeCheck.getId();
            returnTypeRef.name = returnTypeCheck.name;
        }

        if (dispositionType.equals("Destroy")) {
            returnDestroy.comments = returnRecord.returnDestruction.comments;
            returnDestroy.cost = returnRecord.returnDestruction.cost;
            returnDestroy.destructDate = returnRecord.returnDestruction.destructDate;
            returnDestroy.method = returnRecord.returnDestruction.method;
            returnDestroy.status = returnRecord.returnDestruction.status;

            inventoryReturn.returnDestruction = returnDestroy;

            // Set the Return Type..
            ReturnType returnDestruct = returnTypeDao.getReturnTypeByName("Destroy");
            returnTypeRef.id = returnDestruct.getId();
            returnTypeRef.name = returnDestruct.name;
        }

        if (dispositionType.equals("None")) {
            // Reset all the info to empty..
            inventoryReturn.returnDestruction = returnDestroy;
            inventoryReturn.returnCheck = returnCheck;
            inventoryReturn.returnVendor = vendorInfo;
            inventoryReturn.returnPrimeVendor = primeVendorInfo;

            // ReSet the Return Type..
            returnTypeRef.id = "";
            returnTypeRef.name = "";

            ReturnStatus disposition = returnStatusDao.getStatusByName("Disposition Pending");

            returnStatusRef.id = disposition.getId();
            returnStatusRef.name = disposition.name;
        }

        // set the return Type
        inventoryReturn.returnTypeRef = returnTypeRef;

        // Set the current status to Final Review or Disposition pending...
        inventoryReturn.returnStatusRef = returnStatusRef;

        // Write a history on the update...
        List<ReturnHistory> returnHistoryList = returnRecord.returnHistory;
        ReturnHistory returnHistory = new ReturnHistory();
        returnHistory.updatedDate = new Date();
        returnHistory.updatedBy = getCurrentUser().fullName;
        returnHistory.updatedStatusRef = returnStatusRef;
        returnHistoryList.add(returnHistory);

        inventoryReturn.returnHistory = returnHistoryList;

        // Update the Return document.
        inventoryReturnDao.update(inventoryReturn);

        return inventoryReturn;
    }

    public InventoryReturn completeReturn(InventoryReturn returnRecord) {

        ReturnStatus returnStatus = returnStatusDao.getStatusByName("Complete");

        InventoryReturn inventoryReturn = inventoryReturnDao.findById(returnRecord.getId());

        // Change the current status to Disposition Pending.
        ReturnStatusRef returnStatusRef = new ReturnStatusRef();
        returnStatusRef.id = returnStatus.getId();
        returnStatusRef.name = returnStatus.name;

        inventoryReturn.returnStatusRef = returnStatusRef;

        // Write a history on the update...
        List<ReturnHistory> returnHistoryList = returnRecord.returnHistory;
        ReturnHistory returnHistory = new ReturnHistory();
        returnHistory.updatedDate = new Date();
        returnHistory.updatedBy = getCurrentUser().fullName;
        returnHistory.updatedStatusRef = returnStatusRef;
        returnHistoryList.add(returnHistory);

        inventoryReturn.returnHistory = returnHistoryList;

        // Update the Return document.
        inventoryReturnDao.update(inventoryReturn);

        return inventoryReturn;
    }

    public InventoryReturn cancelReturn(InventoryReturn returnRecord) throws ApplicationException {

        ReturnStatus returnStatus = returnStatusDao.getStatusByName("Canceled");

        InventoryReturn inventoryReturn = inventoryReturnDao.findById(returnRecord.getId());

        this.updateItemOnHandQty(inventoryReturn.inventoryRecordRefId, inventoryReturn.itemLocationId, inventoryReturn.storageRecordId, inventoryReturn.returnQuantity);

        // Change the current status to Disposition Pending.
        ReturnStatusRef returnStatusRef = new ReturnStatusRef();
        returnStatusRef.id = returnStatus.getId();
        returnStatusRef.name = returnStatus.name;

        inventoryReturn.returnStatusRef = returnStatusRef;

        // Write a history on the update...
        List<ReturnHistory> returnHistoryList = returnRecord.returnHistory;
        ReturnHistory returnHistory = new ReturnHistory();
        returnHistory.updatedDate = new Date();
        returnHistory.updatedBy = getCurrentUser().fullName;
        returnHistory.updatedStatusRef = returnStatusRef;
        returnHistoryList.add(returnHistory);

        inventoryReturn.returnHistory = returnHistoryList;

        // Update the Return document.
        inventoryReturnDao.update(inventoryReturn);

        // Write the Accountability Log if it is successfully updated...
        AccountabilityLog accountabilityLog = new AccountabilityLog();

        accountabilityLog.accountabilityType = "Inventory Gain";
        accountabilityLog.description = "RETURN CANCEL";
        accountabilityLog.quantity = inventoryReturn.returnQuantity;
        accountabilityLog.inventoryRecordRefId = inventoryReturn.inventoryRecordRefId;
        accountabilityLog.itemLocationId = inventoryReturn.itemLocationId;
        accountabilityLog.storageRecordId = inventoryReturn.storageRecordId;
        accountabilityLog.comments = returnHistory.updatedStatusRef.name;
        accountabilityLog.unitOfInventory = inventoryReturn.unitOfInventory;
        accountabilityLog.unitOfInventoryPrice = inventoryReturn.unitOfInventoryPrice;
        accountabilityLog.unitOfInventoryQty = inventoryReturn.unitOfInventoryQty;
        accountabilityLog.createdBy = getCurrentUser().fullName;
        accountabilityLog.createdDate = new Date();

        accountabilityLogDao.insert(accountabilityLog);

        return inventoryReturn;
    }

    private void updateItemOnHandQty(String inventoryRecordId, String itemLocationId, String storageAreaId, Integer updateQuantity) throws ApplicationException {
        InventoryRecord inventoryRecord = inventoryRecordDao.findById(inventoryRecordId);

        if (inventoryRecord != null) {
            for (ItemLocation location: inventoryRecord.itemLocations) {
                if (location.itemLocationIdentifier.equals(itemLocationId)) {
                    for (ItemStorage itemStorage: location.itemStorage) {
                        if (itemStorage.itemStorageIdentifier.equals(storageAreaId)) {
                            if (itemStorage.onHandQty + updateQuantity < 0) {
                                throw new ApplicationException("Update will result in a negative on hand quantity");
                            } else {
                                itemStorage.onHandQty = itemStorage.onHandQty + updateQuantity;
                                inventoryRecordDao.update(inventoryRecord);
                                break;
                            }
                        }
                    }
                    break;
                }
            }
        } else {
            throw new ApplicationException("This inventory record no longer exists");
        }
    }

}
