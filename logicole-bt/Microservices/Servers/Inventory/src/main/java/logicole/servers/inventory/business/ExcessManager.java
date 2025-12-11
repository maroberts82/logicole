package logicole.servers.inventory.business;

import static logicole.servers.inventory.dao.ExcessDao.SHIPPING_STATUS_NONE;
import static logicole.servers.inventory.dao.ExcessDao.SHIPPING_STATUS_RECEIVED;
import static logicole.servers.inventory.dao.ExcessDao.SHIPPING_STATUS_SHIPPED;

import logicole.common.datamodels.inventory.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.*;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.inventory.dao.ExcessDao;
import logicole.servers.inventory.dao.InventorySystemDao;
import org.bson.types.ObjectId;

import java.util.*;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ExcessManager extends BaseManager {
    
    @Inject
    private ExcessDao excessDao;
    
    @Inject private InventorySystemDao inventorySystemDao;
    
    @Inject private RecordManager recordManager;

    @Inject DateUtil dateUtil;
    
    static final Integer DAYS_UNTIL_ALL_SERVICES = 20;
    static final Integer DAYS_UNTIL_DISPOSITION = 45;
    
    public Excess getExcessDetailById(String excessId) {
        return excessDao.findById(excessId);
    }
    
    public List<Excess> getExcessReportsByOrgId(String reportingOrganizationId) {
        return excessDao.getExcessReportsByOrgId(reportingOrganizationId);
    }
    
    public List<Excess> getExcessRequestsByOrgId(String requestingOrganizationId) {
        return excessDao.getExcessRequestsByOrgId(requestingOrganizationId);
    }
    
    public List <Excess> getAllActiveExcessReports() {
        return excessDao.getAllActiveExcessReports();
    }
    
    public List <Excess> getAllExcessRequests() {
        return excessDao.getAllExcessRequests();
    }

    public List<Excess> getExcessDelinquentLogBayRequests() {
        return excessDao.getExcessDelinquentLogBayRequests();
    }
    
    public List<Excess> getExcessLogBayHistory() {
        return excessDao.getExcessLogBayHistory();
    }
    
    public List<Excess> getExcessLogBayShippingStatus() {
        return excessDao.getExcessLogBayShippingStatus();
    }
    
    public List<Excess> getMyExcessReportsWithActiveRequests(String reportersOrganizationId) {
        return excessDao.getMyExcessReportsWithActiveRequests(reportersOrganizationId);
    }
    
    public List<Excess> getActiveExcessRequestsFromCustomers(String orgId) {
        return excessDao.getActiveRequestsFromLogsCustomers(orgId);
    }
    
    public Excess acceptExcessRequestFromCustomer(Excess excess, Integer reportIndex, Integer requestIndex) {
        ExcessRequest excessRequest = excess.excessRequests.get(requestIndex);
        UpdateRef updateRef = new UpdateRef(getCurrentUser().getId(), getCurrentUser().fullName);
        excessRequest.isRequestForLog = true;
        excessRequest.updatedByRef = updateRef;
        excessRequest.updatedDate = new Date();
        excess.availableQty -= excessRequest.requestedQty;
        excess.updatedByRef = updateRef;
        excess.updatedDate = new Date();
        excess.excessRequests.set(requestIndex, excessRequest);
        excessDao.update(excess);
        return excess;  //  TODO:  Notify the submitter that their request has been approved
    }
    
    public Excess rejectExcessRequestFromCustomer(Excess excess, Integer reportIndex, Integer requestIndex) {
        ExcessRequest excessRequest = excess.excessRequests.get(requestIndex);
        UpdateRef updateRef = new UpdateRef(getCurrentUser().getId(), getCurrentUser().fullName);
        excessRequest.isActive = false;
        excessRequest.updatedByRef = updateRef;
        excessRequest.updatedDate = new Date();
        excess.updatedByRef = updateRef;
        excess.updatedDate = new Date();
        excess.excessRequests.set(requestIndex, excessRequest);
        excessDao.update(excess);
        return excess;  //  TODO:  Notify the submitter that their request has been rejected
    }

    public List<Excess> textSearch(String searchString,
                                   Boolean hasQuantityAvailable,
                                   Boolean isActive,
                                   String requestorsOrganizationId,
                                   String requestorsMilSvcId) {
        return excessDao.textSearch(searchString,
                                    hasQuantityAvailable,
                                    isActive,
                                    requestorsOrganizationId,
                                    requestorsMilSvcId);
    }
    
    public Excess cancelExcessRequest(String excessId) {
        Excess excess = excessDao.findById(excessId);
        //  TODO: Do some validation here.
        UpdateRef updateRef = new UpdateRef(getCurrentUser().getId(), getCurrentUser().fullName);
        excess.cancelQty = getTotalRequestedQty(excess);
        excess.availableQty = excess.reportedQty;
        excess.updatedDate = new Date();
        excess.updatedByRef = updateRef;
        excessDao.update(excess);
    
        return excess;
    }
    
    public Excess requestExcess(Excess excess) throws ApplicationException {
        ExcessRequest requestFromExcess = excess.excessRequests.get(excess.excessRequests.size() - 1);
        Excess excessFromDb = excessDao.findById(excess.getId());
        if (excessFromDb != null) {
            if (requestFromExcess.requestedQty <= excessFromDb.availableQty) {
                UpdateRef updateRef = new UpdateRef(getCurrentUser().getId(), getCurrentUser().fullName);
                excessFromDb.updatedByRef = updateRef;
                excessFromDb.updatedDate = new Date();
                if (requestFromExcess.isRequestForLog) {    //  Only decrement available qty is this is a Log request
                    excessFromDb.availableQty -= requestFromExcess.requestedQty;
                }
                ExcessRequest excessRequest = new ExcessRequest();
                excessRequest.excessRequestId = new ObjectId().toString();  //  To uniquely indentify this request.
                excessRequest.requestingOrgRef = requestFromExcess.requestingOrgRef;
                excessRequest.requestedQty = requestFromExcess.requestedQty;
                excessRequest.isRequestForLog = requestFromExcess.isRequestForLog;
                excessRequest.requestDate = new Date();
                excessRequest.dispositionDate = null;
                excessRequest.shippingStatus = SHIPPING_STATUS_NONE;
                excessRequest.shippingStatusDate = null;    //  Or maybe now?
                excessRequest.delinquentDaysQty = 0;
                excessRequest.shippedQty = 0;
                excessRequest.receivedQty = 0;
                excessRequest.tcnGbl = null;
                excessRequest.shipmentMode = null;
                excessRequest.shipmentDate = null;
                excessRequest.receiptDate = null;
                excessRequest.createdByRef = updateRef;
                excessRequest.createdDate = new Date();
                excessFromDb.excessRequests.add(excessRequest);
                excessDao.update(excessFromDb);
            } else {
                throw new ApplicationException("Insufficient quantity available to satisfy excess request.");
            }
        } else {
            throw new ApplicationException("No active Excess record matching that specified in the requestExcess operation.");
        }
    
        return excessFromDb;
    }
    
    public List<PotentialExcess> getPotentialExcessByOrgId(String orgId) {
        PotentialExcess potentialExcessRecord = null;
        PotentialExcessItemLoc potentialExcessItemLoc = null;
        PotentialExcessItemStorage potentialExcessItemStorage = null;
        List<PotentialExcess> potentialExcessList = new ArrayList<>();
        List<InventoryRecord> potentialExcessInventoryRecs = recordManager.getRecordsByOrgId(orgId);
        for (InventoryRecord inventoryRecord : potentialExcessInventoryRecs) {
            for (ItemLocation itemLocation : inventoryRecord.itemLocations) {
                int totalQtyAvailableForExcess = 0;
                for (ItemStorage itemStorage : itemLocation.itemStorage) {
                    totalQtyAvailableForExcess = 0;
                    int totalExcess = excessDao.getExcessReportedQty(inventoryRecord.itemRef.enterpriseProductIdentifier,
                                                                     inventoryRecord.inventorySystemRef.getId(),
                                                                     itemLocation.locationRef.getId());
                    if (itemStorage.stratificationRef.name.equals("Serviceable") && itemStorage.onHandQty > 0) {
                        totalQtyAvailableForExcess = itemStorage.onHandQty;
                        totalQtyAvailableForExcess -= itemStorage.inPickQty;
                    }
                    totalQtyAvailableForExcess -= totalExcess;
                    if (totalQtyAvailableForExcess > 0) {
                        if (potentialExcessRecord == null) {
                            potentialExcessRecord = new PotentialExcess();
                            potentialExcessRecord.inventoryRecordId = inventoryRecord.getId();
                            potentialExcessRecord.inventorySystemRef = inventoryRecord.inventorySystemRef;
                            potentialExcessRecord.itemId = inventoryRecord.itemRef.getId();
                            potentialExcessRecord.itemDescription = inventoryRecord.itemRef.shortItemDescription;
                            potentialExcessRecord.enterpriseProductIdentifier = inventoryRecord.itemRef.enterpriseProductIdentifier;
    //                        potentialExcessRecord.inventoryLocationRef = itemLocation.locationRef;
                            potentialExcessRecord.unitOfInventoryPrice = inventoryRecord.movingAverageCost;
                            potentialExcessRecord.unitOfInventory = inventoryRecord.unitOfInventory;
                            potentialExcessRecord.isHazardousMaterial = inventoryRecord.itemRef.isHazardous;
    //                        potentialExcessRecord.levelQty = Math.toIntExact(inventoryRecord.inventoryPlanning.currentLevelQty);
    //                        potentialExcessRecord.onHandQty = totalQtyAvailableForExcess;
                        }
                        
                        if (potentialExcessItemLoc == null) {
                            potentialExcessItemLoc = new PotentialExcessItemLoc();
                            potentialExcessItemLoc.itemLocationId = itemLocation.itemLocationIdentifier;
                            potentialExcessItemLoc.locationRef = itemLocation.locationRef;
                            potentialExcessRecord.itemLocations.add(potentialExcessItemLoc);
                        }
                        
                        potentialExcessItemStorage = new PotentialExcessItemStorage();
                        potentialExcessItemStorage.itemStorageId = itemStorage.itemStorageIdentifier;
                        potentialExcessItemStorage.lotNumber = itemStorage.lotNumber;
                        potentialExcessItemStorage.expirationDate = itemStorage.expirationDate;
                        potentialExcessItemStorage.revisedExpirationDate = itemStorage.revisedExpirationDate;
                        potentialExcessItemStorage.manufacturedDate = itemStorage.manufacturerDate;
                        potentialExcessItemStorage.onHandQty = itemStorage.onHandQty;
                        potentialExcessItemStorage.potentialExcessQty = totalQtyAvailableForExcess;
                        potentialExcessItemStorage.reportedExcessQty = totalExcess;
                        potentialExcessItemLoc.itemStorage.add(potentialExcessItemStorage);
                    }
                }
                potentialExcessItemLoc = null;
            }
            if (potentialExcessRecord != null) {
                potentialExcessList.add(potentialExcessRecord);
                potentialExcessRecord = null;
            }
        }
        return potentialExcessList;
    
    }
    
    public Excess reportExcess(PotentialExcess potentialExcess, String serviceId) {
        StringUtil stringUtil = new StringUtil();
        Boolean canUpsertRecord = false;
        InventoryRecord inventoryRecord = recordManager.getRecordById(potentialExcess.inventoryRecordId);
        InventorySystem inventorySystem = inventorySystemDao.findById(inventoryRecord.inventorySystemRef.getId());
        Excess excess = excessDao.getExcessRecord(inventoryRecord, inventorySystem);
        if (excess == null) {
            excess = new Excess();
            UpdateRef updateRef = new UpdateRef(getCurrentUser().getId(), getCurrentUser().fullName);
            excess.reportingService = serviceId;
            excess.inventoryRecordId = inventoryRecord.getId();
            excess.inventorySystemRef = potentialExcess.inventorySystemRef;
            excess.itemId = inventoryRecord.itemRef.getId();
            excess.enterpriseProductIdentifier = inventoryRecord.itemRef.enterpriseProductIdentifier;
            excess.itemDescription = inventoryRecord.itemRef.shortItemDescription;
            excess.unitOfSale = inventoryRecord.unitOfInventory;
            excess.unitOfSalePrice = inventoryRecord.movingAverageCost;
            // TODO use item
            // excess.product = inventoryRecord.product;
            excess.reportingOrgRef = inventorySystem.nodeRef;
            excess.reportedQty = 0;
            excess.reportedDate = new Date();
            excess.allServicesDate = dateUtil.manipulateDate(new Date(), Calendar.DATE, DAYS_UNTIL_ALL_SERVICES);
            excess.dispositionDate = dateUtil.manipulateDate(new Date(), Calendar.DATE, DAYS_UNTIL_DISPOSITION);
            excess.reportingOrgContact = inventorySystem.pointOfContact;
            excess.availableQty = 0;
            excess.cancelQty = 0;
            excess.totalDays = 0;
            excess.isActive = true;
            excess.sendToDRMO = false;
            excess.createdByRef = updateRef;
            excess.createdDate = new Date();
        }
        for (PotentialExcessItemLoc potentialExcessItemLoc : potentialExcess.itemLocations) {
            for (PotentialExcessItemStorage potentialExcessItemStorage : potentialExcessItemLoc.itemStorage) {
                if (potentialExcessItemStorage.reportedExcessQty > 0) {
                    if (recordManager.checkInventoryQty(inventoryRecord.getId(),
                                                        potentialExcessItemLoc.locationRef.getId(),
                                                        potentialExcessItemStorage.itemStorageId) >= potentialExcessItemStorage.reportedExcessQty) {
                        ExcessReport excessReport = new ExcessReport();
                        excessReport.itemLocationId = potentialExcessItemLoc.itemLocationId;
                        excessReport.itemStorageId = potentialExcessItemStorage.itemStorageId;
                        excessReport.inventoryLocationRef = potentialExcessItemLoc.locationRef;
                        excessReport.reportedQty = potentialExcessItemStorage.reportedExcessQty;
                        excessReport.availableQty = potentialExcessItemStorage.reportedExcessQty;
                        excessReport.cancelQty = 0;
                        excessReport.unitOfSale = inventoryRecord.unitOfInventory;
                        excessReport.unitOfSalePrice = inventoryRecord.movingAverageCost;
                        excessReport.lotNumber = potentialExcessItemStorage.lotNumber;
                        excessReport.expirationDate = potentialExcessItemStorage.expirationDate;
                        excessReport.revisedExpirationDate = potentialExcessItemStorage.revisedExpirationDate;
                        excessReport.manufacturedDate = potentialExcessItemStorage.manufacturedDate;
                        Integer excessReportIndex = findExcessReport(excess,
                                                                     potentialExcessItemLoc.itemLocationId,
                                                                     potentialExcessItemStorage.itemStorageId);
                        if (excessReportIndex >= 0) {
                            ExcessReport existingExcessReport = excess.excessReports.get(excessReportIndex);
                            existingExcessReport.reportedQty = potentialExcessItemStorage.reportedExcessQty;
                            existingExcessReport.availableQty = potentialExcessItemStorage.reportedExcessQty;
                        } else {
                            excessReport.id = stringUtil.getUUID();
                            excess.excessReports.add(excessReport);
                        }
                        excess.reportedQty += potentialExcessItemStorage.reportedExcessQty;
                        excess.availableQty += potentialExcessItemStorage.reportedExcessQty;
                        canUpsertRecord = true;
                    }
                }
            }
        }
        if (canUpsertRecord) {
            if (stringUtil.isEmptyOrNull(excess.getId())) {
                excess = excessDao.insert(excess);
            } else {
                excess = excessDao.update(excess);
            }
        }
        return excess;
    }
    
    Integer findExcessReport(Excess excess, String itemLocationId, String itemStorageId) {
        Integer excessReportIndex = -1;
        for (int index = 0; index < excess.excessReports.size(); index++) {
            ExcessReport excessReport = excess.excessReports.get(index);
            if (excessReport.itemLocationId.equals(itemLocationId) && excessReport.itemStorageId.equals(itemStorageId)) {
                excessReportIndex = index;
                break;
            }
        }
        return excessReportIndex;
    }
    
    public Excess adjustExcessQty(String excessId, Integer qtyToReport) {
        Excess excessFromDb = excessDao.findById(excessId);
    
        if (qtyToReport == 0) {
            excessFromDb.reportedQty = 0;
            excessFromDb.availableQty = 0;
            excessFromDb.isActive = false;
            for (ExcessRequest excessRequest : excessFromDb.excessRequests) {
                if (excessRequest.shippingStatus != null &&
                    excessRequest.shippingStatus != SHIPPING_STATUS_NONE &&
                    excessRequest.shippingStatus != SHIPPING_STATUS_SHIPPED &&
                    excessRequest.shippingStatus != SHIPPING_STATUS_RECEIVED) {
                    // TODO: Notification to any outstanding requestors will go here, once something gets implemented.
                }
            }
        } else if (qtyToReport > excessFromDb.reportedQty) {
            excessFromDb.availableQty = qtyToReport - getTotalRequestedQty(excessFromDb);
            excessFromDb.reportedQty = qtyToReport;
        } else {    //  Order of these is important!
            excessFromDb.availableQty = (excessFromDb.availableQty >= qtyToReport) ? qtyToReport : 0;
            excessFromDb.reportedQty = qtyToReport;
            //  TODO:  Deterine whether we need to send notification to any requestors that they won't
            //         be getting (all of) their requested excess items.
        }
    
        excessFromDb.updatedByRef = new UpdateRef(getCurrentUser().id, getCurrentUser().fullName);
        excessFromDb.updatedDate = new Date();
    
        excessDao.update(excessFromDb);
    
        return excessFromDb;
    }

    public Excess shipToDRMO(Excess excess) {
        Excess excessFromDb = excessDao.findById(excess.getId());
        excessFromDb.sendToDRMO = true;
        excessFromDb.updatedDate = new Date();
        excessFromDb.updatedByRef = new UpdateRef(getCurrentUser().id, getCurrentUser().fullName);
        excessFromDb.isActive = false;
        excessFromDb.availableQty = 0;
        excessDao.update(excessFromDb);
        return excessFromDb;    // TODO: Add notification to the originator once we can
    }
    
    public Integer getTotalRequestedQty(Excess excess) {
        Integer totalRequestedQty = 0;
        for (ExcessRequest excessRequest : excess.excessRequests) {
            totalRequestedQty += excessRequest.requestedQty;
        }
        return totalRequestedQty;
    }
    
}
