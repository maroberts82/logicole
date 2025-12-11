package logicole.servers.workorder.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.CustodianRef;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.workflow.WorkflowStep;
import logicole.common.datamodels.workorder.DownTime;
import logicole.common.datamodels.workorder.EWorkLocation;
import logicole.common.datamodels.workorder.EWorkflowActionName;
import logicole.common.datamodels.workorder.EWorkflowName;
import logicole.common.datamodels.workorder.EWorkflowStepName;
import logicole.common.datamodels.workorder.MedicalEquipmentWorkOrderDashboardInfo;
import logicole.common.datamodels.workorder.MedicalEquipmentWorkOrderSearchCriteria;
import logicole.common.datamodels.workorder.MedicalEquipmentWrapper;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderSavePersonnelWrapper;
import logicole.common.datamodels.workorder.WorkOrderType;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.workorder.business.validation.MedicalEquipmentWorkOrderGeneralValidator;
import logicole.servers.workorder.business.validation.MedicalEquipmentWorkOrderValidator;
import logicole.servers.workorder.dao.MedicalEquipmentWorkOrderDao;
import org.bson.Document;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ApplicationScoped
public class MedicalEquipmentWorkOrderManager extends BaseWorkOrderManager {

    private static final String ACCEPTANCE_INSPECTION_WORK_ORDER_TYPE = "Acceptance Inspection";
    private static final String UNSCHEDULED_CLASSIFICATION_TYPE = "Unscheduled";
    private static final List<String> SCHEDULED_WORK_ORDER_TYPE_NAMES = List.of("Inspection", "Preventive Maintenance", "Calibration", "Scheduled Parts Replacement");

    @Inject
    private MedicalEquipmentWorkOrderDao workOrderDao;
    @Inject
    private StringUtil stringUtil;
    @Inject
    private MedicalEquipmentWorkOrderValidator medicalEquipmentWorkOrderValidator;

    @PostConstruct
    private void initialize() {
        this.baseMongoDao = workOrderDao;
        domain = EMaintenanceDomain.MEDICAL_EQUIPMENT;
    }

    public WorkOrder findById(String id) {
        return workOrderDao.findById(id);
    }

    public SearchResult<WorkOrder> getWorkOrderSearchResults(SearchInput searchInput) {
        SearchResult<WorkOrder> searchResult = new SearchResult<>();
        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        if (searchInput.searchCriteria == null) {
            searchInput.searchCriteria = new ArrayList<>();
        }

        searchInput.searchCriteria.add(createSearchCriteriaForDomain(EMaintenanceDomain.MEDICAL_EQUIPMENT));
        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("medicalEquipmentWorkOrderSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("medicalEquipmentWorkOrderSearchFacetCategories"));
        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("medicalEquipmentWorkOrderTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("medicalEquipmentWorkOrderProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("medicalEquipmentWorkOrderSortFields"));
        int limit = searchHelper.getSearchResultLimit(getConfigValue("medicalEquipmentWorkOrderSearchResultLimit"));
        List<Document> returnDocuments = workOrderDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, WorkOrder.class, searchResult);

        return searchResult;
    }

    @Override
    public ESearchEngine getSearchEngine() {
        String workOrderSearchEngine = getConfigValue("medicalEquipmentWorkOrderSearchEngine");

        if (workOrderSearchEngine != null) {
            return searchHelper.getSearchEngine(workOrderSearchEngine);
        } else {
            return null;
        }
    }

    public WorkOrder createWorkOrderFromMedicalEquipmentGain(Asset medicalEquipment) {
        WorkOrder workOrder = new WorkOrder();
        workOrder.assetRef = medicalEquipment.getRef();
        workOrder.workOrderNumber = stringUtil.getUniqueIdentifier();
        workOrder.workOrderDomain = EMaintenanceDomain.MEDICAL_EQUIPMENT;
        workOrder.managedByOrganizationRef = medicalEquipment.managedByNodeRef;
        workOrder.medicalEquipmentWrapper = mapMedicalEquipment(medicalEquipment);
        workOrder.requesterName = getRequesterName(workOrder);
        workOrder.requesterContactNumber = getRequesterContactNumber(workOrder);
        workOrder.priorityGroupRef = getActivePriorityGroupRef(PRIORITY_GROUP_ROUTINE_NAME);
        workOrder.classificationTypeRef = getActiveClassificationTypeRef(UNSCHEDULED_CLASSIFICATION_TYPE);
        workOrder.workOrderTypeRef = getActiveWorkOrderTypeRef(ACCEPTANCE_INSPECTION_WORK_ORDER_TYPE);
        workOrder.workLocation = EWorkLocation.ON_SITE;

        return workOrderDao.save(workOrder);
    }

    private MedicalEquipmentWrapper mapMedicalEquipment(Asset asset) {
        MedicalEquipmentWrapper medicalEquipmentWrapper = new MedicalEquipmentWrapper();
        medicalEquipmentWrapper.isLifeSupport = Boolean.FALSE;

        if (asset.medicalEquipmentAsset != null) {
            medicalEquipmentWrapper.generalInformation = asset.medicalEquipmentAsset.generalInformation;
            medicalEquipmentWrapper.location = asset.medicalEquipmentAsset.location;
            medicalEquipmentWrapper.customerRef = asset.medicalEquipmentAsset.customerRef;
            medicalEquipmentWrapper.custodianRef = asset.medicalEquipmentAsset.custodianRef;
        }

        if (asset.itemRef != null) {
            medicalEquipmentWrapper.enterpriseProductIdentifier = asset.itemRef.enterpriseProductIdentifier;
            medicalEquipmentWrapper.commonModel = asset.itemRef.commonModel;
        }

        return medicalEquipmentWrapper;
    }

    private String getRequesterName(WorkOrder workOrder) {
        String requesterName = null;

        if (workOrder.medicalEquipmentWrapper.custodianRef != null
                && workOrder.medicalEquipmentWrapper.custodianRef.profileRef != null) {
            requesterName = workOrder.medicalEquipmentWrapper.custodianRef.profileRef.fullName;
        }

        return requesterName;
    }

    private String getRequesterContactNumber(WorkOrder workOrder) {
        String requesterContactNumber = null;

        if (workOrder.medicalEquipmentWrapper.custodianRef != null) {
            requesterContactNumber = workOrder.medicalEquipmentWrapper.custodianRef.phoneNumber;
        }

        return requesterContactNumber;
    }

    public MedicalEquipmentWorkOrderDashboardInfo getWorkOrderDashboardStats() {
        MedicalEquipmentWorkOrderDashboardInfo workOrderDashboardInfo = new MedicalEquipmentWorkOrderDashboardInfo();
        workOrderDashboardInfo.acceptanceWorkOrderSize = getNumberOfAcceptanceWorkOrders();
        return workOrderDashboardInfo;
    }

    private long getNumberOfAcceptanceWorkOrders() {
        MedicalEquipmentWorkOrderSearchCriteria workOrderSearchCriteria = new MedicalEquipmentWorkOrderSearchCriteria();
        workOrderSearchCriteria.orgId = getCurrentUser().currentOrgId;
        workOrderSearchCriteria.workflowDefinitionNames = new ArrayList<>();
        workOrderSearchCriteria.workflowDefinitionNames.add(EWorkflowName.STANDARD_MEDICAL_EQUIPMENT_WORK_ORDER.displayText);
        workOrderSearchCriteria.workflowStepNames = new ArrayList<>();
        workOrderSearchCriteria.workflowStepNames.add(EWorkflowStepName.SUBMITTED.displayText);
        return workOrderDao.getNumberOfAcceptanceWorkOrders(workOrderSearchCriteria);
    }

    public WorkOrder addNote(String id, Note note) {
        return workOrderDao.addNote(id, note);
    }

    public WorkOrder saveNote(String id, Note note) {
        return workOrderDao.saveNote(id, note);
    }

    public WorkOrder removeNote(String id, Note note) {
        return workOrderDao.removeNote(id, note);
    }

    public Attachment saveAttachment(String id, Attachment attachmentToSave) {
        WorkOrder workOrder = findById(id);
        if (workOrder == null) {
            throw new ApplicationException(String.format("Work Order %s does not exist", id));
        }
        Attachment returnVal = new Attachment();

        boolean attachmentFound = false;
        for (int i = 0; i < workOrder.attachments.size(); i++) {
            if (attachmentToSave.fileRef.fileId.equals(workOrder.attachments.get(i).fileRef.fileId)) {
                workOrder.attachments.set(i, attachmentToSave);
                attachmentFound = true;
                break;
            }
        }
        if (!attachmentFound) {
            workOrder.attachments.add(attachmentToSave);
        }
        workOrder = workOrderDao.save(workOrder);

        for (int i = 0; i < workOrder.attachments.size(); i++) {
            if (attachmentToSave.fileRef.fileId.equals(workOrder.attachments.get(i).fileRef.fileId)) {
                returnVal = workOrder.attachments.get(i);
                break;
            }
        }

        return returnVal;
    }

    public List<Attachment> removeAttachment(String id, String fileId) {
        WorkOrder workOrder = findById(id);

        int attachmentIndex = 0;
        Attachment removeAttachment = null;

        List<Attachment> attachments = workOrder.attachments;
        for (Attachment attachment : attachments) {
            if (attachment.fileRef != null && attachment.fileRef.fileId.equalsIgnoreCase(fileId)) {
                removeAttachment = attachment;
                break;
            } else {
                attachmentIndex++;
            }
        }

        List<Attachment> returnAttach = new ArrayList<>();
        if (removeAttachment != null) {
            attachments.remove(attachmentIndex);
            returnAttach = (workOrderDao.save(workOrder)).attachments;
        }

        return returnAttach;
    }

    public WorkOrder saveGeneralInformation(WorkOrder workOrder) {
        MedicalEquipmentWorkOrderGeneralValidator.validate(workOrder);
        WorkOrder persisted = findById(workOrder.getId());
        persisted.priorityGroupRef = workOrder.priorityGroupRef;
        persisted.workLocation = workOrder.workLocation;
        persisted.medicalEquipmentWrapper.location.temporaryLocation = workOrder.medicalEquipmentWrapper.location.temporaryLocation;
        return workOrderDao.update(persisted);
    }

    public WorkOrderSavePersonnelWrapper savePersonnel(WorkOrder workOrder) {
        WorkOrder persisted = findById(workOrder.getId());

        WorkOrderSavePersonnelWrapper.EWorkflowActionNeeded workflowActionNeeded
                = getSavePersonnelWorkflowActionNeeded(persisted, workOrder);

        persisted.requesterName = workOrder.requesterName;
        persisted.requesterContactNumber = workOrder.requesterContactNumber;
        persisted.customerReferenceNumber = workOrder.customerReferenceNumber;
        persisted.medicalEquipmentWrapper.technicianRef = workOrder.medicalEquipmentWrapper.technicianRef;

        WorkOrderSavePersonnelWrapper workOrderWrapper = new WorkOrderSavePersonnelWrapper();
        workOrderWrapper.workOrder = workOrderDao.update(persisted);
        workOrderWrapper.workflowActionNeeded = workflowActionNeeded;
        return workOrderWrapper;
    }

    private WorkOrderSavePersonnelWrapper.EWorkflowActionNeeded getSavePersonnelWorkflowActionNeeded(WorkOrder persistedWO,
                                                                                                     WorkOrder updatedWO) {
        String existingTechnicianId =
                persistedWO.medicalEquipmentWrapper.technicianRef != null ? persistedWO.medicalEquipmentWrapper.technicianRef.getId() : null;
        String newTechnicianId =
                updatedWO.medicalEquipmentWrapper.technicianRef != null ? updatedWO.medicalEquipmentWrapper.technicianRef.getId() : null;

        if (isWorkOrderOnHold(persistedWO) && !StringUtil.safeEquals(existingTechnicianId, newTechnicianId)) {
            throw new ValidationException("Cannot Assign, Unassign or change Technician when Work Order is On Hold. Must Resume first.");
        }

        if (persistedWO.workflowState.currentPosition >= EWorkflowStepName.IN_PROGRESS.position &&
                isTechnicianRemoved(existingTechnicianId, newTechnicianId)) {
            throw new ValidationException("Cannot Unassign Technician after progress has already begun.");
        }

        WorkOrderSavePersonnelWrapper.EWorkflowActionNeeded workflowActionNeeded = WorkOrderSavePersonnelWrapper.EWorkflowActionNeeded.NO_ACTION_NEEDED;
        boolean technicianAlreadyAssigned = isWorkOrderCurrentlyAssigned(persistedWO);

        if (persistedWO.workflowState.currentPosition == EWorkflowStepName.SUBMITTED.position) {
            if (!technicianAlreadyAssigned && !StringUtil.isBlankOrNull(newTechnicianId)) {
                workflowActionNeeded = WorkOrderSavePersonnelWrapper.EWorkflowActionNeeded.ASSIGN;
            } else if (technicianAlreadyAssigned && StringUtil.isBlankOrNull(newTechnicianId)) {
                workflowActionNeeded = WorkOrderSavePersonnelWrapper.EWorkflowActionNeeded.UNASSIGN;
            }
        }

        return workflowActionNeeded;
    }

    private boolean isTechnicianRemoved(String existingTechnicianId, String newTechnicianId) {
        return (existingTechnicianId != null && newTechnicianId == null);
    }

    public boolean isWorkOrderCurrentlyAssigned(final WorkOrder workOrder) {
        boolean assigned = false;

        if (workOrder != null && workOrder.workflowState != null && !ListUtil.isEmpty(workOrder.workflowState.workflowStepHistories)) {
            // Get latest-and-greatest "Assign" or "Unassign" value from step history
            for (WorkflowStep step : workOrder.workflowState.workflowStepHistories) {
                if (EWorkflowActionName.ASSIGN.displayText.equals(step.workflowActionName)) {
                    assigned = true;
                } else if (EWorkflowActionName.UNASSIGN.displayText.equals(step.workflowActionName)) {
                    assigned = false;
                }
            }
        }
        return assigned;
    }

    public boolean isWorkOrderOnHold(final WorkOrder workOrder) {
        return (workOrder != null &&
                workOrder.workflowState != null &&
                EWorkflowActionName.HOLD.displayText.equals(workOrder.workflowState.currentStep.previousActionName));
    }

    public WorkOrder saveServiceInformation(WorkOrder workOrder) {
        WorkOrder persisted = findById(workOrder.getId());
        // TODO - failureReason is supposed to be required for a Fail, which has not been established
        persisted.failureReason = workOrder.failureReason;
        boolean isChangeToInoperable = persisted.isInoperable != workOrder.isInoperable;

        if (workOrder.isInoperable && isChangeToInoperable) {
            startDownTime(persisted);
        } else if (!workOrder.isInoperable && isChangeToInoperable) {
            endDownTime(persisted);
        }

        persisted.isInoperable = workOrder.isInoperable;
        persisted.conditionCode = workOrder.conditionCode;
        persisted.maintenanceAssessment = workOrder.maintenanceAssessment;
        workOrderDao.update(persisted);
        return workOrderDao.findById(persisted.getId());
    }


    private void startDownTime(WorkOrder workOrder) {
        if (workOrder.downTimes == null) {
            workOrder.downTimes = new ArrayList<>();
        }

        DownTime downTime = new DownTime();
        downTime.startTime = new Date();
        workOrder.downTimes.add(downTime);
    }

    private void endDownTime(WorkOrder workOrder) {
        if (workOrder.downTimes != null) {
            DownTime downTime = workOrder.downTimes.get(workOrder.downTimes.size() - 1);
            downTime.endTime = new Date();
            downTime.calendarDays = workOrderDao.calculateDownTimeCalendarDays(downTime);
        }
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int recsUpdated;
        switch (dataReferenceUpdate.getRefObjectName()) {
            case "CustodianRef":
                recsUpdated = processCustodianRefUpdate(dataReferenceUpdate);
                break;
            default:
                throw new ApplicationException(
                        String.format(
                                "Invalid DataReferenceUpdate object type specified (%s)",
                                dataReferenceUpdate.getRefObjectName()));
        }
        logger.info("Processed {} data reference updates in MaintenancePlan for Ref type {}",
                recsUpdated, dataReferenceUpdate.getRefObjectName());
    }

    private int processCustodianRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        CustodianRef custodianRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), CustodianRef.class);

        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            throw new ApplicationException("Not valid to delete an CustodianRef");
        }

        return workOrderDao.updateCustodianRef(custodianRef);
    }

    public WorkOrder createWorkOrder(WorkOrder workOrder) {
        workOrder.workOrderNumber = stringUtil.getUniqueIdentifier();
        workOrder.workOrderDomain = EMaintenanceDomain.MEDICAL_EQUIPMENT;
        workOrder.classificationTypeRef = getActiveClassificationTypeRef(UNSCHEDULED_CLASSIFICATION_TYPE);
        medicalEquipmentWorkOrderValidator.validate(workOrder);
        return workOrderDao.insert(workOrder);
    }

    public List<WorkOrderType> getUnscheduledWorkOrderTypes() {
        List<WorkOrderType> activeWorkOrderTypes = getActiveWorkOrderTypes();
        return activeWorkOrderTypes.stream().filter(type -> !SCHEDULED_WORK_ORDER_TYPE_NAMES.contains(type.name)).collect(Collectors.toList());
    }

    public List<WorkOrderType> getScheduledWorkOrderTypes() {
        List<WorkOrderType> activeWorkOrderTypes = getActiveWorkOrderTypes();
        return activeWorkOrderTypes.stream().filter(type -> SCHEDULED_WORK_ORDER_TYPE_NAMES.contains(type.name)).collect(Collectors.toList());
    }

    public List<WorkOrder> getOpenWorkOrders(String customerId, String ecn) {
        return workOrderDao.getOpenWorkOrders(customerId, ecn);
    }

}
