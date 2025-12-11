package logicole.servers.inventory.business;

import logicole.common.datamodels.Note;
import logicole.common.datamodels.general.EMicroservice;
import logicole.common.datamodels.inventory.*;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.businessevent.BusinessEventProcessor;
import logicole.servers.inventory.dao.InventorySystemDao;
import logicole.servers.inventory.dao.PickListDao;
import logicole.servers.inventory.dao.PickRequestDao;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.servers.inventory.util.InventoryNoteUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@ApplicationScoped
public class PickListManager extends BaseManager {

    private static final String DATE_PATTERN = "yyyyMMdd";


    @Inject
    private PickRequestDao pickRequestDao;
    @Inject
    private PickListDao pickListDao;
    @Inject
    InventoryNoteUtil inventoryNoteUtil;
    @Inject
    private RecordManager recordManager;
    @Inject
    private PlanningManager planningManager;
    @Inject
    private BusinessEventProcessor businessEventProcessor;
    @Inject
    private InventorySystemDao inventorySystemDao;

    //////////////////////////////
    // PickRequest Methods...
    //////////////////////////////

    @Override
    protected void addInitializationRoutines() {
        this.setDatabaseProperties("inventory");
    }

    public List<PickRequest> getPickRequestsByInventorySystemId(String inventorySystemId) {
        return pickRequestDao.getPickRequestsByInventorySystemId(inventorySystemId);
    }

    public PickRequest updatePickRequest(PickRequest pickRequest) {

        pickRequest.createdBy = getCurrentUser().fullName;
        pickRequest.createdDate = new Date();

        return pickRequestDao.save(pickRequest);
    }

    public PickList updatePickList(PickList pickList) {
        pickList.updateDate = new Date();
        pickList.updatedBy = getCurrentUser().fullName;
        return pickListDao.save(pickList);
    }

    public PickRequest createPickRequest(PickRequest pickRequest) {
        PickRequest newPickRequest = null;

        String enterpriseProductIdentifier = pickRequest.enterpriseProductIdentifier;
      // Needed to use the orgId from inventory system ref for autoFulfillment
        String currentNodeId = pickRequest.inventorySystemRef.organizationId;

        // TODO:
        // 1) get the Inventory Record for the currentNode and Product.
        InventoryRecord inventoryRecord = recordManager.getRecordByInvOwnerAndEnterpriseProductId(
                currentNodeId,
                enterpriseProductIdentifier);

        // 2) If not found, then return Product Not found message

        // 3) If Product found in the inventory, then check whether enough balance.
        Integer availableQty = recordManager.getProductAvailableQuantityForResale(currentNodeId, enterpriseProductIdentifier).availableQuantity;

        // 4) If Not enough quantity, then return "Not Enough Balance" message.

        // 5) If balance is there, update the queuedForPickQty
        // 6) Create a Pick Request and return the PickRequest Object back to the User.
        if (availableQty > 0) {
            recordManager.updateQueuedForPickQty(inventoryRecord.getId(), pickRequest.queuedForPickQty);

            pickRequest.inventorySystemRef = inventoryRecord.inventorySystemRef;
            pickRequest.inventoryRecordId = inventoryRecord.getId();
            pickRequest.createdBy = getCurrentUser().fullName;
            pickRequest.createdDate = new Date();

            newPickRequest = pickRequestDao.insert(pickRequest);
        }

        return newPickRequest;
    }

    /////////////////////////
    // PickList Methods...
    /////////////////////////

    public PickList getPickListById(String pickListId) {
        return pickListDao.findById(pickListId);
    }


    public List<PickList> getPickListsByInventorySystemId(String inventorySystemId) {
        List<PickList> pickLists = pickListDao.getPickListsByInventorySystemId(inventorySystemId);
        pickLists.forEach(pickList -> {
            pickList.pickDetails.sort(Comparator.comparing(pd -> pd.locationName));
        });
        return pickLists;
    }

    public List<PickList> getConfirmedPickListsByInventorySystemId(String inventorySystemId) {
        List<PickList> pickLists = pickListDao.getConfirmedPickListsByInventorySystemId(inventorySystemId);
        pickLists.forEach(pickList -> {
            pickList.pickDetails.sort(Comparator.comparing(pd -> pd.locationName));
        });
        return pickLists;
    }

    public List<PickList> generatePicklist(List<PickRequest> pickRequests) throws ApplicationException {
        List<PickList> pickLists = new ArrayList<>();
        List<PickDetails> processedPickDetails = new ArrayList<>();
        String pickRequestId = null;
        Map<String, List<PickDetails>> groupedByDetails = new HashMap<>();
        for (PickRequest pickRequest : pickRequests) {
            String documentNumber = pickRequestDao.findById(pickRequest.getId()).documentNumber;
            if (Objects.isNull(pickRequestId)) {
                pickRequestId = pickRequest.getId();
            }
            String inventoryRecordId = pickRequest.inventoryRecordId;
            Integer inPickQty = pickRequest.queuedForPickQty < 0 ? 0 : pickRequest.queuedForPickQty;
            String fulfillmentRefId = pickRequest.fulfillmentRef.id;
            String dueOutId = pickRequest.dueoutId;
            PickRequest oldPickRequest = pickRequestDao.findById(pickRequest.getId());
            Boolean isBackOrderRelease = oldPickRequest.isBackOrderRelease != null ? oldPickRequest.isBackOrderRelease : Boolean.FALSE;

            if (inPickQty > 0) {
                List<PickDetails> details = recordManager.updateInPickQty(inventoryRecordId,
                        inPickQty, fulfillmentRefId, dueOutId, isBackOrderRelease, pickRequest.buyerRef.name, documentNumber);
                processedPickDetails.addAll(details);
                if (groupedByDetails.containsKey(pickRequest.buyerRef.id))
                    groupedByDetails.get(pickRequest.buyerRef.id).addAll(details);
                else {
                    groupedByDetails.put(pickRequest.buyerRef.id, details);
                }
                pickRequestDao.delete(oldPickRequest);
            }
        }
        if (!Objects.isNull(pickRequestId) && processedPickDetails.size() > 0) {
            PickRequest pickRequest = pickRequestDao.findById(pickRequestId);
            PickListLayout pickListLayout = inventorySystemDao.findById(pickRequest.inventorySystemRef.id).pickListLayout;
            if (pickListLayout.breakBy.toLowerCase(Locale.ENGLISH).equals("location")) {
                groupedByDetails = processedPickDetails.stream().collect(Collectors.groupingBy(PickDetails::getLocationId));
            }
            sortPickDetailList(groupedByDetails, pickListLayout);
            for (String key : groupedByDetails.keySet()) {
                pickLists.add(createPickList(groupedByDetails.get(key), pickRequest, key, pickListLayout.breakBy));
            }
        }

        return pickLists;
    }

    private void sortPickDetailList(Map<String, List<PickDetails>> groupedByDetails, PickListLayout pickListLayout) {
        PickDetailsComparator.sortFields = getSortFields(pickListLayout);
        for (List<PickDetails> details : groupedByDetails.values()) {
            Collections.sort(details, new PickDetailsComparator());
        }
    }

    private List<String> getSortFields(PickListLayout layout) {
        List<String> fields = new ArrayList<>();
        fields.add(layout.sortPrimary);
        if (!StringUtil.isEmptyOrNull(layout.sortSecondary) && !fields.contains(layout.sortSecondary))
            fields.add(layout.sortSecondary);
        if (!StringUtil.isEmptyOrNull(layout.sortTertiary) && !fields.contains(layout.sortTertiary))
            fields.add(layout.sortTertiary);
        return fields;
    }

    private PickList createPickList(List<PickDetails> pickDetailsList, PickRequest firstPickRequest, String buyerId, String breakBy) {
        PickList newPickList = new PickList();
        SimpleDateFormat formatter = new SimpleDateFormat(DATE_PATTERN);
        String dateString = formatter.format(new Date());
        List<PickList> lastPickLists = pickListDao.getPicklistBySystemDateAndSequence(firstPickRequest.inventorySystemRef.id, dateString);
        if (!Objects.isNull(lastPickLists) && !lastPickLists.isEmpty()) {
            PickList lastPickList = lastPickLists.get(0); // it should have record with highest sequence number first
            newPickList.sequence = lastPickList.sequence + 1; // over 10K should format to zero?
        } else {
            newPickList.sequence = 1;
        }
        newPickList.sellerName = firstPickRequest.sellerRef.sellerName;
        newPickList.sellerId = firstPickRequest.sellerRef.id;
        newPickList.inventorySystemId = firstPickRequest.inventorySystemRef.id;
        newPickList.assignedUser = getCurrentUser().fullName;
        newPickList.status = EPickListStatus.GENERATED;
        newPickList.updateDate = new Date();
        newPickList.updatedBy = getCurrentUser().fullName;
        newPickList.pickDetails = pickDetailsList;
        newPickList.dateString = dateString;
        newPickList.name = breakBy.toLowerCase(Locale.ENGLISH).equals("location") ? "L_" + pickDetailsList.get(0).locationRef.name : "C_" + firstPickRequest.buyerRef.name;
        newPickList.name += (formatter.format(new Date()) + String.format("%04d", newPickList.sequence));
        newPickList.buyerRef = firstPickRequest.buyerRef;
        return pickListDao.insert(newPickList);
    }

    public List<PickRequest> cancelPickRequest(List<PickRequest> pickRequests) {
        for (PickRequest pickRequest : pickRequests) {
            PickRequest oldPickRequest = pickRequestDao.findById(pickRequest.getId());
            recordManager.updateQueuedForPickQty(oldPickRequest.inventoryRecordId, (oldPickRequest.queuedForPickQty * -1));
            pickRequestDao.delete(oldPickRequest);
        }
        return pickRequests;
    }

    public PickList confirmPicklist(PickList pickList) {
        boolean anyDetailsProcessed = false;
        PickDetails pickDetail = null;
        PickDetails updateDetail = null;

        PickList oldPickList = pickListDao.findById(pickList.getId());
        List<PickDetails> pickDetails = pickList.pickDetails;
        for (int i = 0; i < pickDetails.size(); i++) {
            pickDetail = pickDetails.get(i);
            String inventoryRecordId = pickDetail.inventoryRecordId;
            String itemLocationId = pickDetail.itemLocationId;

            Integer quantityPicked = pickDetail.quantityPicked;
            Integer inPickQty = pickDetail.inPickQty < 0 ? 0 : pickDetail.inPickQty;
            String pickDetailId = pickDetail.pickDetailId;

            if (quantityPicked >= 0 && quantityPicked <= inPickQty ) {
                if (quantityPicked > 0)
                    recordManager.updateBalanceQty(inventoryRecordId, itemLocationId, inPickQty, quantityPicked);
                // Update demand if pick is confirmed...
                // To be Done. Will be handled on Demand Log tickets
                planningManager.updateDemand(inventoryRecordId, itemLocationId, new Date(), quantityPicked);

                //loop into oldPickList.pickDetails to update quantities
                List<PickDetails> pickDetailToUpdate = oldPickList.pickDetails;
                for (int j = 0; j < pickDetailToUpdate.size(); j++) {
                    updateDetail = pickDetailToUpdate.get(j);
                    if (updateDetail.pickDetailId.equals(pickDetailId)) {
                        updateDetail.isLocked = quantityPicked < inPickQty;
                        updateDetail.inPickQty -= quantityPicked;
                        if (pickDetail.inPickQty < 0) {
                            pickDetail.inPickQty = 0;
                        }
                        updateDetail.quantityPicked =  quantityPicked < pickDetail.inPickQty ? inPickQty - quantityPicked : quantityPicked;
                        if (updateDetail.isLocked)
                            updateDetail.inPickQty = 0;
                        if(quantityPicked < inPickQty){
                            updateDetail.discrepancyQty = inPickQty - quantityPicked  ;
                            updateDetail.discrepancy = true;
                        }
                        updateDetail.status = EPickListStatus.CONFIRMED; //confimred as partial is hidden.
                        anyDetailsProcessed = true;
                        if (updateDetail.isBackOrderRelease == null || !updateDetail.isBackOrderRelease) {
                            createBusinessEvent(oldPickList.getId(), updateDetail, oldPickList.buyerRef, oldPickList.sellerId, EBusinessEventType.ISSUE_SALE);
                        } else {
                            createBusinessEvent(oldPickList.getId(), updateDetail, oldPickList.buyerRef, oldPickList.sellerId, EBusinessEventType.BACKORDER_RELEASE_ISSUE_SALE);
                        }
                    }
                }
            }
        }
        if (anyDetailsProcessed) {
            oldPickList.updatedBy = getCurrentUser().fullName;
            oldPickList.updateDate = new Date();
            oldPickList.status = oldPickList.pickDetails.stream().allMatch(a -> a.status == EPickListStatus.CONFIRMED)
                    ? EPickListStatus.CONFIRMED : oldPickList.status;
        }
        return pickListDao.update(oldPickList);
    }

    private PickDetails createBusinessEvent(String pickListId, PickDetails pickDetails, BuyerRef buyerRef, String sellerId, EBusinessEventType eventType) {
        return businessEventProcessor.handleEvent(this, businessEvent -> {
            businessEvent.microservice = EMicroservice.Inventory;
            businessEvent.businessEventType = eventType;
            businessEvent.documentId = pickDetails.documentNumber;
            InventoryBusinessEvent inventoryBusinessEvent = new InventoryBusinessEvent();
            inventoryBusinessEvent.pickListId = pickListId;
            inventoryBusinessEvent.pickDetails = pickDetails;
            inventoryBusinessEvent.buyerRef = buyerRef;
            inventoryBusinessEvent.sellerId = sellerId;
            businessEvent.inventoryBusinessEvent = inventoryBusinessEvent;
            return pickDetails;
        });
    }

    public PickList savePicklistNote(String picklistId, Note note) {

        PickList retval;

        PickList pickList = pickListDao.findById(picklistId);
        if (pickList == null) {
            throw new ApplicationException("Unable to save Picklist note. Picklist not found.");
        }

        // Add the new Note
        if (pickList.notes == null) {
            pickList.notes = new ArrayList<>();
        }
        inventoryNoteUtil.addNewNoteToExistingList(pickList.notes, note);

        // Write DB update
        retval = pickListDao.update(pickList);

        return retval;
    }

    public PickList savePicklistNotes(String picklistId, List<Note> notes) {

        PickList retval;

        PickList pickList = pickListDao.findById(picklistId);
        if (pickList == null) {
            throw new ApplicationException("Unable to save PickList notes. PickList not found.");
        }

        // Add the new Notes
        if (pickList.notes == null) {
            pickList.notes = new ArrayList<>();
        }
        inventoryNoteUtil.addMultipleNotesToExistingList(pickList.notes, notes);

        // Write DB update
        retval = pickListDao.update(pickList);

        return retval;
    }

    public PickList removePicklistNote(String picklistId, String noteId) {

        PickList retval;

        PickList picklist = pickListDao.findById(picklistId);
        if (picklist == null) {
            throw new ApplicationException("Unable to remove PickList note. PickList not found.");
        }

        if (picklist.notes != null) {
            inventoryNoteUtil.removeNoteFromList(picklist.notes, noteId);
            retval = pickListDao.update(picklist);
        } else {
            retval = picklist;
        }

        return retval;
    }

    public PickList removePicklistNotes(String picklistId, List<String> noteIds) {

        PickList retval;

        PickList picklist = pickListDao.findById(picklistId);
        if (picklist == null) {
            throw new ApplicationException("Unable to remove PickList note. PickList not found.");
        }

        if (picklist.notes != null) {
            inventoryNoteUtil.removeMultipleNotesFromList(picklist.notes, noteIds);
            retval = pickListDao.update(picklist);
        } else {
            retval = picklist;
        }

        return retval;
    }


}
