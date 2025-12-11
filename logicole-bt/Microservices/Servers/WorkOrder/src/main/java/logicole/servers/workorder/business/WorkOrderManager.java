package logicole.servers.workorder.business;

import com.mongodb.client.result.DeleteResult;
import logicole.common.crossservice.sync.EDataReferenceEventType;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.businesscontact.Personnel;
import logicole.common.datamodels.asset.management.Assessment;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.AssetGroupRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.asset.management.EQaQcInspectionMethod;
import logicole.common.datamodels.asset.management.ERiskFactor;
import logicole.common.datamodels.asset.schedule.Schedule;
import logicole.common.datamodels.asset.schedule.ScheduleRef;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.EMicroservice;
import logicole.common.datamodels.general.customfield.CustomField;
import logicole.common.datamodels.general.customfield.CustomFieldRef;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchCriterion;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertyproject.RequirementRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.ERequirementCriticality;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProjectRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.system.TagRef;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.datamodels.workorder.ActualCost;
import logicole.common.datamodels.workorder.Assignment;
import logicole.common.datamodels.workorder.AssociateWorkOrder;
import logicole.common.datamodels.workorder.ClassificationType;
import logicole.common.datamodels.workorder.ClassificationTypeRef;
import logicole.common.datamodels.workorder.CmmsError;
import logicole.common.datamodels.workorder.CmmsErrorSearchCriteria;
import logicole.common.datamodels.workorder.CmmsErrorType;
import logicole.common.datamodels.workorder.CmmsExpenseCenter;
import logicole.common.datamodels.workorder.CmmsExpenseCenterRef;
import logicole.common.datamodels.workorder.Comment;
import logicole.common.datamodels.workorder.Contract;
import logicole.common.datamodels.workorder.CostSummary;
import logicole.common.datamodels.workorder.EAssignmentReason;
import logicole.common.datamodels.workorder.EEquipmentInspectionStatus;
import logicole.common.datamodels.workorder.EQualitySelectionCriteria;
import logicole.common.datamodels.workorder.EServiceRequestSearchScope;
import logicole.common.datamodels.workorder.EWorkOrderAppendType;
import logicole.common.datamodels.workorder.EWorkOrderCostType;
import logicole.common.datamodels.workorder.EWorkflowStepName;
import logicole.common.datamodels.workorder.EnvironmentalImpactSummary;
import logicole.common.datamodels.workorder.EquipmentInspection;
import logicole.common.datamodels.workorder.Impact;
import logicole.common.datamodels.workorder.ImpactReason;
import logicole.common.datamodels.workorder.ImpactReasonRef;
import logicole.common.datamodels.workorder.ImpactType;
import logicole.common.datamodels.workorder.ImpactTypeRef;
import logicole.common.datamodels.workorder.LaborCost;
import logicole.common.datamodels.workorder.LaborRateFactor;
import logicole.common.datamodels.workorder.LegacyWorkRequestStatusHistory;
import logicole.common.datamodels.workorder.MaximoEventHistory;
import logicole.common.datamodels.workorder.NonCatalogPart;
import logicole.common.datamodels.workorder.PartOption;
import logicole.common.datamodels.workorder.PriorityGroup;
import logicole.common.datamodels.workorder.PriorityGroupRef;
import logicole.common.datamodels.workorder.QualityEvent;
import logicole.common.datamodels.workorder.QualitySelection;
import logicole.common.datamodels.workorder.ServiceRequest;
import logicole.common.datamodels.workorder.ServiceRequestSearchCriteria;
import logicole.common.datamodels.workorder.Severity;
import logicole.common.datamodels.workorder.SeverityRef;
import logicole.common.datamodels.workorder.Standards;
import logicole.common.datamodels.workorder.WorkLoadSearchCriteria;
import logicole.common.datamodels.workorder.WorkLoadSummary;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderBusinessEvent;
import logicole.common.datamodels.workorder.WorkOrderDashboardInfo;
import logicole.common.datamodels.workorder.WorkOrderHistory;
import logicole.common.datamodels.workorder.WorkOrderSummary;
import logicole.common.datamodels.workorder.WorkOrderSurvey;
import logicole.common.datamodels.workorder.bulk.BulkResponse;
import logicole.common.datamodels.workorder.bulk.FailedItem;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.NumberUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.CustomFieldUtil;
import logicole.common.servers.businessevent.BusinessEventProcessor;
import logicole.servers.workorder.business.calculation.ActualCostCalculation;
import logicole.servers.workorder.business.calculation.EstimatedCostCalculation;
import logicole.servers.workorder.business.calculation.EstimatedLaborCostCalculation;
import logicole.servers.workorder.business.calculation.ProratedCostCalculation;
import logicole.servers.workorder.business.projection.WorkOrderGeneratorFactory;
import logicole.servers.workorder.dao.BaseWorkOrderDao;
import logicole.servers.workorder.dao.CmmsErrorDao;
import logicole.servers.workorder.dao.CmmsErrorTypeDao;
import logicole.servers.workorder.dao.CmmsExpenseCenterDao;
import logicole.servers.workorder.dao.CustomFieldDao;
import logicole.servers.workorder.dao.ImpactReasonDao;
import logicole.servers.workorder.dao.ImpactTypeDao;
import logicole.servers.workorder.dao.LaborRateFactorDao;
import logicole.servers.workorder.dao.ServiceRequestDao;
import logicole.servers.workorder.dao.SeverityDao;
import logicole.servers.workorder.dao.WorkLoadSummaryDao;
import logicole.servers.workorder.dao.WorkOrderBusinessEventHistoryDao;
import logicole.servers.workorder.dao.WorkOrderDao;
import org.bson.Document;
import org.bson.types.ObjectId;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@ApplicationScoped
public class WorkOrderManager extends BaseWorkOrderManager {

    @Inject
    private WorkOrderDao workOrderDao;
    @Inject
    private CmmsErrorTypeDao cmmsErrorTypeDao;
    @Inject
    private CmmsErrorDao cmmsErrorDao;
    @Inject
    private WorkLoadSummaryDao workLoadSummaryDao;
    @Inject
    private ServiceRequestDao serviceRequestDao;
    @Inject
    private SeverityDao severityDao;
    @Inject
    private CustomFieldDao customFieldDao;
    @Inject
    private CustomFieldUtil customFieldUtil;
    @Inject
    private ImpactReasonDao impactReasonDao;
    @Inject
    private ImpactTypeDao impactTypeDao;
    @Inject
    private LaborRateFactorDao laborRateFactorDao;
    @Inject
    private StringUtil stringUtil;
    @Inject
    private CmmsExpenseCenterDao cmmsExpenseCenterDao;
    @Inject
    private DateUtil dateUtil;
    @Inject
    private BusinessEventProcessor businessEventProcessor;
    @Inject
    private WorkOrderBusinessEventHistoryDao workOrderBusinessEventHistoryDao;

    private static final String PRIORITY_GROUP_EMERGENCY_NAME = "Emergency";
    private static final String PRIORITY_GROUP_URGENT_NAME = "Urgent";
    private static final String DEFAULT_PRIORITY_GROUP_NAME = PRIORITY_GROUP_ROUTINE_NAME;
    private static final List<String> SERVICE_REQUEST_PRIORITY_GROUP_NAMES = Collections.unmodifiableList(List.of(PRIORITY_GROUP_ROUTINE_NAME));

    private static final String SEVERITY_RAC1_IMMINENT_NAME = "RAC-1 Imminent";
    private static final String SEVERITY_RAC2_SERIOUS_NAME = "RAC-2 Serious";
    private static final String SEVERITY_RAC3_MODERATE_NAME = "RAC-3 Moderate";
    private static final String SEVERITY_RAC4_MINOR_NAME = "RAC-4 Minor";
    private static final String SEVERITY_RAC5_NEGLIGIBLE_NAME = "RAC-5 Negligible";
    private static final String DEFAULT_SEVERITY_NAME = SEVERITY_RAC5_NEGLIGIBLE_NAME;

    private static final String UNABLE_DETERMINE_DATA_REFERENCE_TYPE = "Unable to determine Data Reference event type (Delete or Update)";
    private static final String ASSIGNMENT_DUPLICATE_MSG = "Assignment already exists. Cannot have more than 1 Assignment with the same Shop Name, Business Name, Contact, and Assigned Date";
    private static final String DEFAULT_CLASSIFICATION_TYPE_NAME = "Requirement";
    private static final String STATUS = "status";
    private static final String WORK_ORDER = "workOrder";

    private static final String WORK_ORDER_CUSTOMIZABLE_TYPE_ID = "5fdb8233005d648e9f0b2a93";
    private static final String CLASSIFICATION_TYPE_NAME_RECURRING_WORK = "Recurring Work";
    private static final String CLASSIFICATION_TYPE_NAME_SERVICE_REQUEST = "Service Request";
    private static final long FOLLOWUP_DAYS_PAST = 30;
    // 1 day in future, but since LocalDate.now sets it to midnight, adding 2
    private static final long FOLLOWUP_DAYS_FUTURE = 2;
    private static final String BUSINESS_EVENT_HISTORY_UPDATE_MESSAGE = "Updated {} {} in {} BusinessEventHistory documents(s)";

    @PostConstruct
    public void postConstruct() {
        baseMongoDao = workOrderDao;
        domain = EMaintenanceDomain.REAL_PROPERTY;
        setDatabaseProperties(BaseWorkOrderDao.DBNAME);
    }

    public WorkOrder findById(String id) {
        return workOrderDao.findById(id);
    }

    public List<WorkOrder> getWorkOrdersByRoomId(String roomId) {
        return workOrderDao.getWorkOrdersByRoomId(roomId, getCurrentUser().currentOrgId);
    }

    public long getWorkOrderCountInSpace(String spaceId, String spaceIdentifier) {
        return workOrderDao.countWorkOrdersInSpace(spaceId, spaceIdentifier, getCurrentUser().currentOrgId);
    }

    public List<WorkOrder> getWorkOrdersByFacilityIds(List<String> facilityIds) {
        return workOrderDao.getWorkOrdersByFacilityIds(facilityIds);
    }

    public List<WorkOrder> getWorkOrdersBySchedule(String scheduleId) {
        return workOrderDao.getBySchedule(scheduleId);
    }

    public List<WorkOrderSummary> getWorkOrderSummariesBySchedule(String scheduleId) {
        List<WorkOrderSummary> workOrderSummaries = new ArrayList<>();
        List<WorkOrder> workOrders = getWorkOrdersBySchedule(scheduleId);
        if (!ListUtil.isEmpty(workOrders)) {
            workOrderSummaries = workOrders.stream().map(WorkOrder::getSummary).collect(Collectors.toList());
        }
        return workOrderSummaries;
    }

    public void deleteWorkOrdersBySchedule(String scheduleId) {
        DeleteResult deleteResult = workOrderDao.deleteBySchedule(scheduleId);
        logger.info("Deleted {} WorkOrder records for Schedule {}", deleteResult.getDeletedCount(), scheduleId);
    }

    public List<WorkOrder> findByIds(List<String> ids) {
        return workOrderDao.findByIds(ids);
    }

    public List<PriorityGroup> getActiveServiceRequestPriorityGroups() {
        return getActivePriorityGroups().stream()
                .filter(priorityGroup -> SERVICE_REQUEST_PRIORITY_GROUP_NAMES.contains(priorityGroup.name))
                .collect(Collectors.toList());
    }

    public List<Severity> getActiveSeverities() {
        return severityDao.getActiveSeverities();
    }

    public Severity getSeverityByName(String name) {
        return severityDao.findByNameIgnoreCase(name);
    }

    public void deleteWorkOrders(List<ObjectId> ids) {
        workOrderDao.deleteByIds(ids);
    }

    public List<WorkOrder> generateWorkOrdersForReplace(Schedule schedule) {
        // Use when creating new Schedule or processing a change to startDate, endDate, recurrence, etc.
        List<WorkOrderSummary> existingWorkOrderSummaries = new ArrayList<>();
        List<WorkOrder> newWorkOrders = WorkOrderGeneratorFactory.getInstance(
                schedule,
                EWorkOrderAppendType.REPLACE_ALL_FUTURE_WORK_ORDERS,
                existingWorkOrderSummaries).generate();

        if (!ListUtil.isEmpty(newWorkOrders)) {
            setRecurringWorkClassificationType(newWorkOrders);
            for (WorkOrder workOrder : newWorkOrders) {
                updateScheduledWorkOrder(workOrder, schedule);
                workOrderDao.save(calculateEstimatedTotals(workOrder));
            }
        }
        return newWorkOrders;
    }

    public List<WorkOrder> generateWorkOrdersForAppend(Schedule schedule) {
        // Use when appending onto an existing Schedule. Does NOT remove or modify existing SCHEDULED WorkOrders
        // but adds additional WorkOrders if appropriate to get to endDate or 'end of 2 FY' date.
        List<WorkOrderSummary> existingWorkOrderSummaries = getWorkOrderSummariesBySchedule(schedule.getId());
        List<WorkOrder> newWorkOrders =
                WorkOrderGeneratorFactory.getInstance(
                        schedule,
                        EWorkOrderAppendType.APPEND_TO_EXISTING_FUTURE_WORK_ORDERS,
                        existingWorkOrderSummaries).generate();

        if (!ListUtil.isEmpty(newWorkOrders)) {
            setRecurringWorkClassificationType(newWorkOrders);
            for (WorkOrder workOrder : newWorkOrders) {
                updateScheduledWorkOrder(workOrder, schedule);
                workOrderDao.save(calculateEstimatedTotals(workOrder));
            }
        }
        return newWorkOrders;
    }

    public void updateScheduledWorkOrders(Schedule schedule) {
        // Big update to WorkOrder, based on data in the Schedule, going way beyond what's in the scheduleRef
        List<WorkOrder> workOrders = workOrderDao.getScheduledWorkOrdersBySchedule(schedule.getId());

        for (WorkOrder workOrder : workOrders) {
            updateScheduledWorkOrder(workOrder, schedule);
            workOrderDao.update(calculateEstimatedTotals(workOrder));
        }
    }

    private void updateScheduledWorkOrder(WorkOrder workOrder, Schedule schedule) {
        // Big update to WorkOrder, based on Schedule, going way beyond what's in the scheduleRef
        workOrder.isScheduled = true;
        workOrder.scheduleRef = schedule.getRef();
        workOrder.maintenanceProcedureRef = schedule.maintenanceProcedureRef;
        workOrder.scheduleBusinessContact = schedule.scheduleBusinessContact;
        workOrder.assignments = new ArrayList<>();
        Assignment assignment = createAssignmentForScheduledWorkOrder(workOrder, schedule);
        workOrder.assignments.add(assignment);

        if (!ListUtil.isEmpty(schedule.assetRefs)) {
            workOrder.assetRefs = schedule.assetRefs;
            workOrder.equipmentInspectionList = buildEquipmentInspectionList(workOrder);
            workOrder.assetRiskFactors = getAssetRiskFactors(workOrder);
        }
        if (schedule.assetGroupRef != null) {
            workOrder.assetGroupRef = schedule.assetGroupRef;
        }

        if (schedule.siteRef != null) {
            workOrder.siteRef = schedule.siteRef;
        }

        if (schedule.facilityRef != null) {
            workOrder.facilityRef = schedule.facilityRef;
        }

        workOrder.spaceRefs = !ListUtil.isEmpty(schedule.spaceRefs) ? schedule.spaceRefs : new ArrayList<>();
        workOrder.otherLocation = !StringUtil.isEmptyOrNull(schedule.otherLocation) ? schedule.otherLocation : null;

        if (null == workOrder.workOrderNumber) {
            workOrder.workOrderNumber = stringUtil.getUniqueIdentifier();
        }

        if (workOrder.managedByOrganizationRef == null) {
            workOrder.managedByOrganizationRef = schedule.managedByOrganizationRef;
        }

        if (workOrder.createdByRef == null) {
            UserProfileRef createdByRef = new UserProfileRef();
            createdByRef.fullName = getCurrentUser().fullName;
            createdByRef.id = getCurrentUser().id;
            workOrder.createdByRef = createdByRef;
        }
    }

    private Assignment createAssignmentForScheduledWorkOrder(WorkOrder workOrder, Schedule schedule) {
        Assignment assignment = new Assignment();
        assignment.assignmentId = stringUtil.getUUID();
        assignment.businessContactRef = schedule.scheduleBusinessContact.businessContactRef;
        assignment.personnel = schedule.scheduleBusinessContact.personnel;
        if (assignment.personnel == null) {
            assignment.personnel = new Personnel();
        }
        if (assignment.personnel.laborRate == null) {
            assignment.personnel.laborRate = schedule.scheduleBusinessContact.service.defaultLaborRate;
        }
        assignment.estimatedCosts = new CostSummary();
        assignment.estimatedCosts.material = schedule.maintenanceProcedureRef.estimatedMaterialCost;
        assignment.estimatedCosts.parts = new MonetaryValue();
        assignment.estimatedCosts.laborFunding = schedule.laborFunding;
        assignment.estimatedCosts.materialFunding = schedule.materialFunding;
        assignment.skillRef = schedule.maintenanceProcedureRef.skillRef;
        assignment.reason = EAssignmentReason.PERFORMANCE_OF_WORK;
        assignment.assignedDate = dateUtil.getCurrentUTCDate();

        LaborCost laborCost = new LaborCost();
        LaborRateFactor laborRateFactor = laborRateFactorDao.findByName("1 - Regular");

        if (laborRateFactor != null) {
            laborCost.laborRateFactorRef = laborRateFactor.getRef();
        }

        laborCost.hours = schedule.maintenanceProcedureRef.estimatedLaborHours == null ? 0.0f :schedule.maintenanceProcedureRef.estimatedLaborHours;

        if (schedule.assetRefs != null && !schedule.assetRefs.isEmpty()) {
            laborCost.hours *= schedule.assetRefs.size();

            if (assignment.estimatedCosts.material != null) {
                assignment.estimatedCosts.material = assignment.estimatedCosts.material.multiply(schedule.assetRefs.size());
            }
        }

        laborCost.cost = schedule.estimatedCost;

        if (workOrder.isDeferred) {
            assignment.estimatedCosts.labor = new MonetaryValue();
            assignment.isEstimatedLaborCostOverride = true;
        }

        assignment.estimatedLaborCosts = new ArrayList<>();
        assignment.estimatedLaborCosts.add(laborCost);
        assignment.isLeadShop = true;

        return calculateAssignmentEstimatedLabor(assignment);
    }

    private void setRecurringWorkClassificationType(List<WorkOrder> workOrders) {
        ClassificationTypeRef recurringWorkClassificationType = getRecurringWorkClassificationTypeRef();
        workOrders.forEach(workOrder -> workOrder.classificationTypeRef = recurringWorkClassificationType);
    }

    private ClassificationTypeRef getRecurringWorkClassificationTypeRef() {
        List<ClassificationType> activeClassificationTypes = getActiveClassificationTypes();
        Optional<ClassificationType> recurringWorkOptional = activeClassificationTypes.stream().filter(type -> type.name.equals(CLASSIFICATION_TYPE_NAME_RECURRING_WORK)).findFirst();
        if (!recurringWorkOptional.isPresent()) {
            throw new ApplicationException("'Recurring Work' Classification Type not found");
        }
        return recurringWorkOptional.get().getRef();
    }

    public List<WorkOrder> saveWorkOrders(List<WorkOrder> workOrders) {
        List<WorkOrder> savedWorkOrders = new ArrayList<>();

        for (WorkOrder workOrder : workOrders) {
            WorkOrder savedWorkOrder = workOrderDao.save(workOrder);
            savedWorkOrders.add(savedWorkOrder);
        }

        return savedWorkOrders;
    }

    public WorkOrder saveWorkOrder(WorkOrder workOrder) {
        updateQualityControlIfModified(workOrder, workOrder.isQualityControlRequired, EQualitySelectionCriteria.AUTOMATIC);
        updateQualityAssuranceIfModified(workOrder, workOrder.isQualityAssuranceRequired, EQualitySelectionCriteria.AUTOMATIC);
        return workOrderDao.save(workOrder);
    }

    public WorkOrder updateMigratedWorkOrder(WorkOrder workOrder) {
        return workOrderDao.save(workOrder);
    }

    public WorkOrder updateMigratedWOFundings(WorkOrder workOrder) {
    	Date estimatedCostSumCreatedDate = null;
    	Date actualCostSumCreatedDate = null;
    	Date qualityControlReworkCostSumCreatedDate = null;
    	Date qualityAssuranceReworkCostSumCreatedDate= null;
    	Date finalAcceptanceReworkCostSumCreatedDate = null;
    	Date reworkCostSumCreatedDate = null;
    	
    	for(Assignment assignment : workOrder.assignments) {
    		if ( assignment.estimatedCosts != null ) {
    			if ( assignment.estimatedCosts.createdDate != null ) {
    				estimatedCostSumCreatedDate = assignment.estimatedCosts.createdDate;
    			}
    			assignment = calculateAssignmentEstimatedLabor(assignment);
    		}

    		if (!ListUtil.isEmpty(assignment.actualCosts)) {
    			for (ActualCost actualCost : assignment.actualCosts) {
    				actualCost.actualCostId = stringUtil.getUUID();
    				actualCost.laborHours = scaleFloatToTwoDecimalPlaces(actualCost.laborHours);
    				actualCost.isProrated = false;
    				
    				if (actualCost.costType == EWorkOrderCostType.ACTUAL && actualCost.costSummary != null ) {
    					actualCostSumCreatedDate = actualCost.costSummary.createdDate = actualCost.servicePerformedDate;
    				}
    				else if ( actualCost.costType == EWorkOrderCostType.QUALITY_ASSURANCE_REWORK && actualCost.costSummary != null ) {
    					reworkCostSumCreatedDate = qualityAssuranceReworkCostSumCreatedDate = actualCost.costSummary.createdDate = actualCost.servicePerformedDate;
    				}
    				else if ( actualCost.costType == EWorkOrderCostType.QUALITY_CONTROL_REWORK && actualCost.costSummary != null ) {
    					reworkCostSumCreatedDate = qualityControlReworkCostSumCreatedDate = actualCost.costSummary.createdDate = actualCost.servicePerformedDate;
    				}
    				else if ( actualCost.costType == EWorkOrderCostType.FINAL_ACCEPTANCE_REWORK && actualCost.costSummary != null ) {
    					reworkCostSumCreatedDate = finalAcceptanceReworkCostSumCreatedDate = actualCost.costSummary.createdDate = actualCost.servicePerformedDate;
    				}
    			}
    		}
            if (assignment.qualityControlReworkCosts != null && qualityControlReworkCostSumCreatedDate != null) {
                assignment.qualityControlReworkCosts.createdDate = qualityControlReworkCostSumCreatedDate;
            }
            if (assignment.qualityAssuranceReworkCosts != null && qualityAssuranceReworkCostSumCreatedDate != null) {
                assignment.qualityAssuranceReworkCosts.createdDate = qualityAssuranceReworkCostSumCreatedDate;
            }
            if (assignment.reworkCosts != null && finalAcceptanceReworkCostSumCreatedDate != null) {
                assignment.reworkCosts.createdDate = finalAcceptanceReworkCostSumCreatedDate;
            }
    	}
    	workOrder =  calculateEstimatedAndActualTotals(workOrder);
    	if (workOrder.estimatedCostSummary != null && estimatedCostSumCreatedDate != null) {
    		workOrder.estimatedCostSummary.createdDate = estimatedCostSumCreatedDate;
    	}
    	if (workOrder.actualCostSummary != null && actualCostSumCreatedDate != null ) {
    		workOrder.actualCostSummary.createdDate = actualCostSumCreatedDate;
    	}

    	if (workOrder.qualityControlReworkCostSummary != null && qualityControlReworkCostSumCreatedDate != null ) {
    		workOrder.qualityControlReworkCostSummary.createdDate = qualityControlReworkCostSumCreatedDate;
    	}
    	if (workOrder.qualityAssuranceReworkCostSummary != null && qualityAssuranceReworkCostSumCreatedDate != null ) {
    		workOrder.qualityAssuranceReworkCostSummary.createdDate = qualityAssuranceReworkCostSumCreatedDate;
    	}

    	if (workOrder.finalAcceptanceReworkCostSummary != null && finalAcceptanceReworkCostSumCreatedDate != null ) {
    		workOrder.finalAcceptanceReworkCostSummary.createdDate = finalAcceptanceReworkCostSumCreatedDate;
    	}
    	if (workOrder.reworkCostSummary != null && reworkCostSumCreatedDate != null ) {
    		workOrder.reworkCostSummary.createdDate = reworkCostSumCreatedDate;
    	}
    	
    	return workOrderDao.update(workOrder);
	}

    public Attachment saveAttachment(String workOrderId, Attachment attachmentToSave) {
        workOrderDao.saveWorkOrderAttachment(workOrderId, attachmentToSave);
        return attachmentToSave;
    }

    public List<Attachment> removeAttachment(String workOrderId, @NotNull String fileId) {
        WorkOrder workOrder = findById(workOrderId);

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

    public WorkOrder addNote(String id, Note note) {
        return workOrderDao.addNote(id, note);
    }

    public WorkOrder saveNote(String id, Note note) {
        return workOrderDao.saveNote(id, note);
    }

    public WorkOrder removeNote(String id, Note note) {
        return workOrderDao.removeNote(id, note);
    }

    public List<Note> getNotes(String id) {
        List<Note> notes = null;
        WorkOrder workOrder = findById(id);
        if (workOrder != null && workOrder.notes != null) {
            notes = workOrder.notes;
        }
        return notes;
    }

    public List<CustomField> getAllCustomFields(@NotNull String customizableTypeId) {
        return customFieldDao.getAllCustomFields(customizableTypeId);
    }

    public List<CustomFieldValue> getAllCustomFieldValues(String id) {
        List<CustomField> availableCustomFields = customFieldDao.getAllCustomFields(WORK_ORDER_CUSTOMIZABLE_TYPE_ID);

        WorkOrder workOrder = StringUtil.isEmptyOrNull(id) ? null : workOrderDao.findById(id);
        List<CustomFieldValue> savedCustomFieldValues = workOrder == null ? new ArrayList<>() : workOrder.customFieldValues;

        return customFieldUtil.buildAvailableCustomFieldValues(availableCustomFields, savedCustomFieldValues);
    }

    public CustomField addCustomField(Integer maxCustomFieldRecords,
                                      @NotNull CustomField customField) {
        Integer customFieldRecordCount = customFieldDao.getCustomFieldRecordCount(customField.customizableTypeId);

        if (customFieldRecordCount >= maxCustomFieldRecords) {
            throw new ApplicationException("Custom Field limit has been reached. Only " + maxCustomFieldRecords.toString() + " Custom Fields are allowed");
        }

        CustomField newCustomField = customFieldDao.insert(customField);

        CustomFieldValue newCustomFieldValue = new CustomFieldValue();
        newCustomFieldValue.customFieldRef = new CustomFieldRef();
        newCustomFieldValue.customFieldRef.id = newCustomField.getId();
        newCustomFieldValue.customFieldRef.label = newCustomField.label;
        newCustomFieldValue.customFieldRef.fieldType = newCustomField.fieldType;

        return newCustomField;
    }

    public CustomField updateCustomField(@NotNull CustomField customField) {
        CustomField persistedCustomField = customFieldDao.findById(customField.getId());
        CustomFieldRef customFieldRef = persistedCustomField.getRef();

        if (!persistedCustomField.fieldType.equals(customField.fieldType)) {
            removeCustomFieldRefFromWorkOrders(customFieldRef);
        }

        return customFieldDao.update(customField);
    }

    public void deleteCustomField(@NotNull CustomField customField) {
        customFieldDao.delete(customField);
    }

    public boolean checkIfCustomFieldValuesExist(@NotNull String customFieldId) {
        return workOrderDao.checkIfCustomFieldValuesExist(customFieldId);
    }

    public boolean checkDuplicateLabel(String customizableTypeId,
                                       @NotNull String label) {
        List<CustomField> labels = customFieldDao.findByLabel(customizableTypeId, label);

        return !(labels == null || labels.isEmpty());
    }

    public List<CustomFieldValue> saveCustomFieldValues(String id, List<CustomFieldValue> customFieldValues) {
        customFieldUtil.stripNullAndEmptyCustomFieldValues(customFieldValues);
        WorkOrder workOrder = workOrderDao.saveCustomFieldValues(id, customFieldValues);
        return workOrder.customFieldValues;
    }

    public void updateCustomFieldRefInWorkOrders(CustomFieldRef customFieldRef) {
        List<WorkOrder> workOrderList = workOrderDao.getWorkOrdersByCustomFieldId(customFieldRef.id);
        for (WorkOrder workOrder : workOrderList) {
            logger.info("Updating {} {} in WorkOrder {}.", EReferences.CUSTOM_FIELD.toString(), customFieldRef.id, workOrder.getId());
            for (int index = 0; index < workOrder.customFieldValues.size(); index++) {
                if (workOrder.customFieldValues.get(index).customFieldRef.id.equals(customFieldRef.id)) {
                    CustomFieldValue customFieldValue = workOrder.customFieldValues.get(index);
                    customFieldValue.customFieldRef = customFieldRef;
                    workOrder.customFieldValues.set(index, customFieldValue);
                    workOrderDao.saveCustomFieldRefList(workOrder.getId(), workOrder.customFieldValues);
                    break;
                }
            }
        }
    }

    public void removeCustomFieldRefFromWorkOrders(CustomFieldRef customFieldRef) {
        List<WorkOrder> workOrderList = workOrderDao.getWorkOrdersByCustomFieldId(customFieldRef.id);
        for (WorkOrder workOrder : workOrderList) {
            logger.info("Removing {} {} from Work Order {}.", EReferences.CUSTOM_FIELD.toString(), customFieldRef.id, workOrder.getId());
            for (CustomFieldValue customFieldValue : workOrder.customFieldValues) {
                if (customFieldValue.customFieldRef.id.equals(customFieldRef.id)) {
                    workOrder.customFieldValues.remove(customFieldValue);
                    workOrderDao.saveCustomFieldRefList(workOrder.getId(), workOrder.customFieldValues);
                    break;
                }
            }
        }
    }

    public List<TagRef> saveWorkOrderTags(String id, List<TagRef> tagRefList) {
        WorkOrder workOrder = workOrderDao.saveWorkOrderTags(id, tagRefList);
        return workOrder.tagRefList;
    }

    public ESearchEngine getWorkOrderSearchEngine() {
        String workOrderSearchEngine = getConfigValue("workOrderSearchEngine");

        if (workOrderSearchEngine != null) {
            return searchHelper.getSearchEngine(workOrderSearchEngine);
        } else {
            return null;
        }
    }

    public SearchResult<WorkOrder> getWorkOrderSearchResults(SearchInput searchInput) {
        SearchResult<WorkOrder> searchResult = new SearchResult<>();
        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);
        includeDomainInSearchCriteria(searchInput, EMaintenanceDomain.REAL_PROPERTY);
        Document addFields = customizedCriteriaTranslation(searchInput);
        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("workOrderSearchCriteriaFields"));
        boolean skipFacet = customizedCriteriaMap(searchInput, criteriaMap);
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("workOrderSearchFacetCategories"));
        customizedFacetCategoryMap(facetCategoryMap);

        List<String> textSearchFields;
        List<String> projection;
        if ( skipFacet ) {
        	textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("workOrderSimpleTextSearchFields"));
            projection = searchHelper.getSearchConfigValue(getConfigValue("workOrderSimpleProjectFields"));
        } else {
        	textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("workOrderTextSearchFields"));
            projection = searchHelper.getSearchConfigValue(getConfigValue("workOrderProjectFields"));
        }
        
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("workOrderSortFields"));
        int limit = searchHelper.getSearchResultLimit(getConfigValue("workOrderSearchResultLimit"));
        List<Document> returnDocuments = workOrderDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, limit, sort, addFields, skipFacet);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, WorkOrder.class, searchResult);

        return searchResult;
    }

	private boolean customizedCriteriaMap(SearchInput searchInput, Map<String, SearchCategory> criteriaMap) {
		boolean skipFacet = false;
		SearchCriterion closeCriterion = searchInput.searchCriteria.stream()
				.filter(criterion -> criterion.propName.equals("isClosed")).findFirst().orElse(null);
		SearchCategory isClosed = criteriaMap.get("isClosed");
		if (closeCriterion != null && closeCriterion.propValues != null) {
			if (Boolean.TRUE == closeCriterion.propValues[0]) {
				isClosed.customizedBson = "$or:[{$and:[{\"workflowState.currentStep\":{$exists:false}}," +
                        "{\"dmlssWorkRequestState\":\"CLOSED\"}]}, " +
                        "{\"workflowState.currentStep.workflowStepDefinition.isEndOfWorkflow\":true}]";
				skipFacet = true;
			} else {
				isClosed.customizedBson = "$or:[ " +
                        "{\"workflowState.currentStep.workflowStepDefinition.isEndOfWorkflow\":false}, " +
                        "{$and:[{\"workflowState.currentStep\":{$exists:false}},{\"dmlssWorkRequestState\":{$ne:\"CLOSED\"}}]}," +
                        "{\"workflowState.currentStep.currentPosition\": {$in: [\"1\",\"2\",\"3\",\"4\",\"5\"]}}" +
                        "]";
			}
		} else {
			isClosed.customizedBson = null;
		}
		
		return skipFacet;
	}

    private Document customizedCriteriaTranslation(SearchInput searchInput) {
        Document addFields = null;
        SearchCriterion searchCriterion = searchInput.searchCriteria.stream()
                .filter(criterion -> criterion.propName.equals("skillPOC"))
                .findFirst()
                .orElse(null);

        if (searchCriterion != null && searchCriterion.propValues.length > 0) {
            addFields = Document.parse("{" +
                    "$addFields:{\"skillPOCs\":{$map: {'input':'$assignments', 'as':'assign', 'in': {$concat:['$$assign.personnel.contact.firstName', ' ', '$$assign.personnel.contact.lastName']}}}}" +
                    "}");
        }

        return addFields;
    }

    private void customizedFacetCategoryMap(Map<String, SearchCategory> facetCategoryMap) {
        SearchCategory pocName = facetCategoryMap.get("skillPOC");
        pocName.customizedBson = "{" +
                "	$project: {" +
                "		pocName: {" +
                "			$map: {" +
                "				'input': '$assignments'," +
                "				'as': 'assign'," +
                "				'in': {$concat: ['$$assign.personnel.contact.firstName', ' ', '$$assign.personnel.contact.lastName']}" +
                "			}" +
                "		}" +
                "	}" +
                "}," +
                "{$unwind: {path:'$pocName', preserveNullAndEmptyArrays: true}}," +
                "{$sortByCount:'$pocName'}";
    }

    public Integer getMaxUploadSize() {
        String rawValue = getConfigValue("maximumFileUploadSize");
        if (!StringUtil.isEmptyOrNull(rawValue)) {
            return Integer.valueOf(rawValue);
        }
        return null;
    }

    public List<WorkOrderHistory> getWorkOrderHistoryByAssetId(String assetId, Boolean includeScheduled, Boolean includeUnscheduled) {
        List<WorkOrder> workOrders = this.workOrderDao.findByAssetId(assetId, includeScheduled, includeUnscheduled);
        return buildWorkOrderHistories(workOrders, assetId);
    }

    private List<WorkOrderHistory> buildWorkOrderHistories(List<WorkOrder> workOrders, String assetId) {
        List<WorkOrderHistory> histories = new ArrayList<>();
        for (WorkOrder workOrder : workOrders) {
            WorkOrderHistory history = new WorkOrderHistory();

            history.id = workOrder.getId();
            history.subject = workOrder.subject;
            history.closeOutReason = workOrder.closeOutReason;
            Optional<ActualCost> actualCostOptional = workOrderDao.getActualCostByAssetId(workOrder.getId(), assetId);
            actualCostOptional.ifPresent(actualCost -> history.totalActualCosts = actualCost.costSummary == null ? null : actualCost.costSummary.total);
            history.workOrderNumber = workOrder.workOrderNumber;
            history.completionDate = workOrder.completionDate;

            // Added to support no workflow for Legacy work orders.
            if (null == workOrder.workflowState) {
                history.currentStateName = "Closed";
                histories.add(history);
            } else if (!workOrder.workflowState.currentStep.name.equals(EWorkflowStepName.SCHEDULED.displayText)) {
                history.currentStateName = workOrder.workflowState.currentStep.name;
                histories.add(history);
            }
        }
        return histories;
    }

    public List<Assignment> getAssignmentsForWorkOrder(String id) {
        return this.workOrderDao.getAssignmentsForWorkOrder(id);
    }

    public int updateWorkOrderIsDeferred(String id, boolean isDeferred) {
        int updateCount = workOrderDao.updateWorkOrderIsDeferred(id, isDeferred, getCurrentUser().fullName);
        WorkOrder workOrder = workOrderDao.findById(id);

        if (workOrder.assignments != null && !workOrder.assignments.isEmpty()) {
            Assignment assignment = workOrder.assignments.get(0);

            if (workOrder.isDeferred) {
                assignment.estimatedCosts.labor = new MonetaryValue();
                assignment.isEstimatedLaborCostOverride = true;
            } else {
                assignment.isEstimatedLaborCostOverride = false;
            }

            workOrder.assignments.set(0, calculateAssignmentEstimatedLabor(assignment));
            updateEstimatedTotals(workOrder);
        }

        return updateCount;
    }

    public WorkOrder createWorkOrder(WorkOrder workOrder) {
        workOrder.workOrderNumber = stringUtil.getUniqueIdentifier();
        workOrder.priorityNumber = getNextPriorityNumber(workOrder.priorityGroupRef.id, workOrder.classificationTypeRef.id, workOrder.facilityRef.id);

        if (!workOrder.isScheduled && StringUtil.isEmptyOrNull(workOrder.fundingFiscalYear)) {
            int fiscalYear = DateUtil.getCurrentFiscalYear();
            workOrder.fundingFiscalYear = String.valueOf(fiscalYear);
        }
        return this.workOrderDao.insert(workOrder);
    }

    public WorkOrder updateWorkOrderDetails(WorkOrder workOrder) {
        WorkOrder persisted = findById(workOrder.getId());
        persisted.subject = workOrder.subject;
        persisted.justification = workOrder.justification;
        persisted.priorityGroupRef = workOrder.priorityGroupRef;
        persisted.severityRef = workOrder.severityRef;
        persisted.classificationTypeRef = workOrder.classificationTypeRef;
        persisted.workOrderTypeRef = workOrder.workOrderTypeRef;
        persisted.description = workOrder.description;
        persisted.estimatedStartDate = workOrder.estimatedStartDate;
        persisted.estimatedCompletionDate = workOrder.estimatedCompletionDate;

        return this.workOrderDao.update(persisted);
    }

    public WorkOrder updateWorkOrderRequester(WorkOrder workOrder) {
        WorkOrder persisted = findById(workOrder.getId());
        persisted.requestDate = workOrder.requestDate;
        persisted.requesterName = workOrder.requesterName;
        persisted.requesterContactNumber = workOrder.requesterContactNumber;

        return this.workOrderDao.update(persisted);
    }

    public WorkOrder updateWorkOrderLocation(WorkOrder workOrder) {
        WorkOrder persisted = findById(workOrder.getId());
        persisted.managedByOrganizationRef = workOrder.managedByOrganizationRef;
        persisted.siteRef = workOrder.siteRef;
        persisted.facilityRef = workOrder.facilityRef;
        return this.workOrderDao.update(persisted);
    }

    public WorkOrder updateSpaceDetails(WorkOrder workOrder) {
        WorkOrder persisted = findById(workOrder.getId());
        persisted.otherLocation = workOrder.otherLocation;
        return this.workOrderDao.update(persisted);
    }

    public WorkOrder updateZones(WorkOrder workOrder) {
        WorkOrder persisted = findById(workOrder.getId());
        persisted.zoneRefs = workOrder.zoneRefs;
        return this.workOrderDao.update(persisted);
    }

    public WorkOrder updateSpaces(WorkOrder workOrder) {
        WorkOrder persisted = findById(workOrder.getId());
        persisted.spaceRefs = workOrder.spaceRefs;
        return this.workOrderDao.update(persisted);
    }

    public WorkOrder updateEstimatedCosts(String workOrderId, CostSummary costSummary) {
        return workOrderDao.updateEstimatedCosts(workOrderId, costSummary);
    }

    public WorkOrder addAssignment(String workOrderId, Assignment assignment) {
        boolean assignmentAlreadyExists = workOrderDao.checkIfAssignmentExistsOnWorkOrder(workOrderId, assignment);
        if (assignmentAlreadyExists) {
            throw new ApplicationException(ASSIGNMENT_DUPLICATE_MSG);
        }

        if (assignment.isLeadShop) {
            setAllOtherAssignmentsAsNonLeadShop(workOrderId);
        }
        WorkOrder workOrder = workOrderDao.addAssignment(workOrderId, assignment);
        workOrder = updateEstimatedTotals(workOrder);
        return updateActualCosts(workOrder);
    }

    public WorkOrder saveAssignment(String workOrderId, Assignment assignment) {
        if (assignment.isLeadShop) {
            setAllOtherAssignmentsAsNonLeadShop(workOrderId);
        }
        WorkOrder workOrder = workOrderDao.saveAssignment(workOrderId, assignment);
        workOrder = updateEstimatedTotals(workOrder);
        return updateActualCosts(workOrder);
    }

    public WorkOrder removeAssignment(String workOrderId, Assignment assignment) {
        if (assignment.isLeadShop) {
            setAnyOtherAssignmentAsLeadShop(workOrderId, assignment.assignmentId);
        }
        if (!StringUtil.isEmptyOrNull(assignment.assignmentId)) {
            WorkOrder workOrder = workOrderDao.removeAssignment(workOrderId, assignment);
            workOrder = updateEstimatedTotals(workOrder);
            return updateActualCosts(workOrder);
        } else {
            throw new ApplicationException("assignmentId cannot be null");
        }
    }

    private void setAllOtherAssignmentsAsNonLeadShop(String workOrderId) {
        List<Assignment> assignments = workOrderDao.getAssignmentsForWorkOrder(workOrderId);
        for (Assignment otherAssignment : assignments) {
            otherAssignment.isLeadShop = false;
            workOrderDao.saveAssignment(workOrderId, otherAssignment);
        }
    }

    private void setAnyOtherAssignmentAsLeadShop(String workOrderId, String assignmentId) {
        List<Assignment> assignments = workOrderDao.getAssignmentsForWorkOrder(workOrderId);
        for (Assignment otherAssignment : assignments) {
            if (!otherAssignment.assignmentId.equals(assignmentId)) {
                otherAssignment.isLeadShop = true;
                workOrderDao.saveAssignment(workOrderId, otherAssignment);
                break;
            }
        }
    }

    public List<WorkOrder> getScheduledWorkOrdersByBusinessContact(String businessContactId) {
        return workOrderDao.getScheduledWorkOrdersByBusinessContact(businessContactId);
    }

    public List<Standards> getStandardsForWorkOrder(String workOrderId) {
        return workOrderDao.getStandardsForWorkOrder(workOrderId);
    }

    public WorkOrder addStandard(String workOrderId, Standards standards) {
        return workOrderDao.addStandard(workOrderId, standards);
    }

    public WorkOrder saveStandard(String workOrderId, Standards standards) {
        return workOrderDao.saveStandard(workOrderId, standards);
    }

    public WorkOrder removeStandard(String workOrderId, Standards standards) {
        return workOrderDao.removeStandard(workOrderId, standards);
    }

    public BulkResponse updateSectionInspectionForWorkOrders(List<String> ids, boolean isSectionInspection, List<Asset> assets) {
        List<WorkOrder> workOrders = workOrderDao.findByIds(ids);
        Set<String> assetsWithSectionAssigned = assets.stream()
                .filter(asset -> asset.sectionRef != null && asset.sectionRef.getId() != null)
                .map(Asset::getId)
                .collect(Collectors.toSet());
        List<String> idsToUpdate = new ArrayList<>();
        BulkResponse bulkResponse = new BulkResponse();

        for (WorkOrder workOrder : workOrders) {
            boolean isAssetAssignedSection = false;

            if (workOrder.assetRefs != null && !workOrder.assetRefs.isEmpty()) {
                isAssetAssignedSection = workOrder.assetRefs.stream()
                        .anyMatch(assetRef -> assetsWithSectionAssigned.contains(assetRef.id));
            }

            if (!isSectionInspection || isAssetAssignedSection) {
                idsToUpdate.add(workOrder.getId());
                bulkResponse.successfulItems.add(workOrder.workOrderNumber);
            } else {
                FailedItem failedItem = new FailedItem();
                failedItem.workOrderNumber = workOrder.workOrderNumber;
                failedItem.errorMsg = "Section Inspection can not be set for a Work Order without Equipment that is assigned to a section.";
                bulkResponse.failedItems.add(failedItem);
            }
        }

        workOrderDao.updateSectionInspectionForWorkOrders(idsToUpdate, isSectionInspection);
        return bulkResponse;
    }

    public List<WorkOrder> getScheduledWithExclusion(String id) {
        return workOrderDao.getScheduledWithExclusion(id);
    }

    public WorkOrder updateEnvironmentalImpacts(String workOrderId, EnvironmentalImpactSummary environmentalImpactSummary) {
        return workOrderDao.updateEnvironmentalImpacts(workOrderId, environmentalImpactSummary);
    }

    public long getCountByPriorityGroupAndScope(String priorityGroupId, List<String> orgIds, List<String> workflowDefinitionNames, List<Integer> excludePositions) {
        return workOrderDao.getCountByPriorityGroupAndScope(priorityGroupId, orgIds, workflowDefinitionNames, excludePositions);
    }

    public long getCountByClassificationTypeAndScope(String classificationTypeId, List<String> orgIds, List<String> workflowDefinitionNames, List<Integer> excludePositions) {
        return workOrderDao.getCountByClassificationTypeAndScope(classificationTypeId, orgIds, workflowDefinitionNames, excludePositions);
    }

    public ImpactReason updateImpactReason(String id, String name) {
        return impactReasonDao.updateName(id, name);
    }

    public void deleteImpactReason(ImpactReason impactReason) {
        impactReasonDao.delete(impactReason);
    }

    public ImpactType updateImpactType(String id, String name) {
        return impactTypeDao.updateName(id, name);
    }

    public void deleteImpactType(ImpactType impactType) {
        impactTypeDao.delete(impactType);
    }

    public void processImpactReasonRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        ImpactReasonRef impactReasonRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), ImpactReasonRef.class);
        EDataReferenceEventType eDataReferenceEventType;
        int affectedRecords = 0;

        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.DELETE;
            affectedRecords = workOrderDao.deleteImpactReasonRef(impactReasonRef);
        } else if (Boolean.FALSE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.UPDATE;
            affectedRecords = workOrderDao.updateImpactReasonRef(impactReasonRef);
        } else {
            throw new ApplicationException(UNABLE_DETERMINE_DATA_REFERENCE_TYPE);
        }

        logger.info("Processed {} WorkOrder records for {} of ImpactReasonRef, id {}",
                affectedRecords, eDataReferenceEventType.displayText, impactReasonRef.getId());
    }

    public void processImpactTypeRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        ImpactTypeRef impactTypeRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), ImpactTypeRef.class);
        EDataReferenceEventType eDataReferenceEventType;
        int affectedRecords = 0;

        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.DELETE;
            affectedRecords = workOrderDao.deleteImpactTypeRef(impactTypeRef);
        } else if (Boolean.FALSE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.UPDATE;
            affectedRecords = workOrderDao.updateImpactTypeRef(impactTypeRef);
        } else {
            throw new ApplicationException(UNABLE_DETERMINE_DATA_REFERENCE_TYPE);
        }

        logger.info("Processed {} WorkOrder records for {} of ImpactTypeRef, id {}",
                affectedRecords, eDataReferenceEventType.displayText, impactTypeRef.getId());
    }

    public List<ImpactType> getImpactTypes() {
        return impactTypeDao.findAll();
    }

    public List<ImpactReason> getImpactReasons() {
        return impactReasonDao.findAll();
    }

    public WorkOrder addImpact(String id, Impact impact) {
        WorkOrder workOrder = workOrderDao.findById(id);
        impact.id = stringUtil.getUUID();
        removeEmptyOccupants(impact);
        if (impact.impactOccupants != null && !impact.impactOccupants.isEmpty()) {
            impact.impactOccupants.stream().filter(impactOccupant -> impactOccupant.id == null)
                    .forEach(impactOccupant -> impactOccupant.id = stringUtil.getUUID());
        }

        removeEmptyImpactAreas(impact);
        if (impact.impactAreas != null && !impact.impactAreas.isEmpty()) {
            impact.impactAreas.stream().filter(impactArea -> impactArea.id == null)
                    .forEach(impactArea -> impactArea.id = stringUtil.getUUID());

        }
        workOrder.impacts.add(impact);
        return workOrderDao.update(workOrder);
    }

    private void removeEmptyOccupants(Impact impact) {
        if (impact.impactOccupants != null && !impact.impactOccupants.isEmpty()) {
            impact.impactOccupants = impact.impactOccupants.stream()
                    .filter(impactOccupant -> impactOccupant.occupantRef.departmentId != null
                            || impactOccupant.pointOfContact != null
                            || impactOccupant.date != null).collect(Collectors.toList());
        }
    }

    private void removeEmptyImpactAreas(Impact impact) {
        if (impact.impactAreas != null && !impact.impactAreas.isEmpty()) {
            impact.impactAreas = impact.impactAreas.stream()
                    .filter(impactArea -> impactArea.zoneRef.name != null
                            || !StringUtil.isEmptyOrNull(impactArea.pointOfContact)
                            || impactArea.date != null).collect(Collectors.toList());
        }
    }

    public WorkOrder saveImpact(String id, Impact impact) {
        WorkOrder workOrder = workOrderDao.findById(id);
        removeEmptyOccupants(impact);
        int index = -1;
        String idToCheck = "";
        if (workOrder.impacts != null && impact.id != null) {
            int found = -1;
            for (int i = 0; i < workOrder.impacts.size(); i++) {
                idToCheck = workOrder.impacts.get(i).id;
                if (!StringUtil.isEmptyOrNull(idToCheck) && workOrder.impacts.get(i).id.equals(impact.id)) {
                    found = i;
                    break;
                }
            }
            index = found;
            if (index != -1) {
                workOrder.impacts.set(index, impact);
            }
        }
        return workOrderDao.update(workOrder);
    }

    public WorkOrder removeImpact(String id, Impact impact) {
        WorkOrder workOrder = workOrderDao.findById(id);
        if (workOrder.impacts != null && impact.id != null) {
            workOrder.impacts.removeIf(workOrderImpact -> workOrderImpact.id.equals(impact.id));
        }
        return workOrderDao.update(workOrder);
    }

    public void processTagRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        TagRef tagRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), TagRef.class);
        List<WorkOrder> workOrderList = workOrderDao.getWorkOrdersByTagId(tagRef.id);
        for (WorkOrder workOrder : workOrderList) {
            logger.info("Updating {} {} in Work Order {}}.", EReferences.TAG.toString(), tagRef.id, workOrder.getId());
            for (int index = 0; index < workOrder.tagRefList.size(); index++) {
                if (workOrder.tagRefList.get(index).id.equals(tagRef.id) && Boolean.FALSE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    workOrder.tagRefList.set(index, tagRef);
                    workOrderDao.saveTagRefList(workOrder.getId(), workOrder.tagRefList);
                    break;
                }
            }
        }
    }

    public WorkOrder addComment(String id, Comment comment) {
        return workOrderDao.addComment(id, comment);
    }

    public WorkOrder removeComment(String id, Comment comment) {
        return workOrderDao.removeComment(id, comment);
    }

    public WorkOrder saveComment(String id, Comment comment) {
        return workOrderDao.saveComment(id, comment);
    }

    public List<String> getAvailableCostTypes(String workOrderId) {
        List<String> availableCostTypes = new ArrayList<>();
        WorkOrder workOrder = workOrderDao.findById(workOrderId);

        for (String name : EWorkOrderCostType.getDisplayTextList()) {
            if (EWorkOrderCostType.ACTUAL.displayText.equals(name)
                    || (workOrder.workflowState != null && workOrder.workflowState.stateProperties != null
                    && workOrder.workflowState.stateProperties.contains(name))) {
                availableCostTypes.add(name);
            }
        }

        return availableCostTypes;
    }

    private boolean isCostTypeValidForWorkOrder(String workOrderId, EWorkOrderCostType costType) {
        List<String> availableCostTypes = getAvailableCostTypes(workOrderId);
        return availableCostTypes != null && availableCostTypes.contains(costType.displayText);
    }

    public WorkOrder addActualCost(String workOrderId, String assignmentId, ActualCost actualCost) {
        if (actualCost.costType == null) {
            actualCost.costType = EWorkOrderCostType.ACTUAL;
        } else if (!isCostTypeValidForWorkOrder(workOrderId, actualCost.costType)) {
            throw new ApplicationException("The cost type is not valid for the selected work order");
        }

        actualCost.laborHours = scaleFloatToTwoDecimalPlaces(actualCost.laborHours);
        WorkOrder workOrder = workOrderDao.addActualCost(workOrderId, assignmentId, actualCost);
        return updateActualCosts(workOrder);
    }

    public WorkOrder replaceActualCosts(String workOrderId, String assignmentId, List<ActualCost> actualCostList) {
        for (ActualCost actualCost: actualCostList){
            actualCost.actualCostId = stringUtil.getUUID();
            actualCost.laborHours = scaleFloatToTwoDecimalPlaces(actualCost.laborHours);
            actualCost.isProrated = false;
        }

        WorkOrder workOrder = workOrderDao.replaceActualCost(workOrderId, assignmentId, actualCostList);

        return updateActualCosts(workOrder);
    }

    public WorkOrder updateTotalCostSummary(WorkOrder workOrder) {
        ActualCostCalculation calculator = new ActualCostCalculation(workOrder);
        return workOrderDao.update(calculator.calculateSummary());
    }


    public WorkOrder updateActualCost(String workOrderId, ActualCost actualCost) {
        if (!isCostTypeValidForWorkOrder(workOrderId, actualCost.costType)) {
            throw new ApplicationException("The cost type is not valid for the selected work order");
        }

        actualCost.laborHours = scaleFloatToTwoDecimalPlaces(actualCost.laborHours);
        actualCost.isProrated = false;
        WorkOrder workOrder = workOrderDao.updateActualCost(workOrderId, actualCost);
        return updateActualCosts(workOrder);
    }

    private Float scaleFloatToTwoDecimalPlaces(Float value) {
        BigDecimal scaledValue = new BigDecimal(0);

        if (value != null) {
            scaledValue = BigDecimal.valueOf(value);
            scaledValue = scaledValue.setScale(2, RoundingMode.HALF_EVEN);
        }

        return scaledValue.floatValue();
    }

    public WorkOrder deleteActualCost(String assignmentId, ActualCost actualCost) {
        WorkOrder workOrder = workOrderDao.deleteActualCost(assignmentId, actualCost);
        return updateActualCosts(workOrder);
    }

    private WorkOrder updateActualCosts(WorkOrder workOrder) {
        ActualCostCalculation calculator = new ActualCostCalculation(workOrder);
        return workOrderDao.update(calculator.calculate());
    }

    public WorkOrder prorateCostAndHours(String workOrderId, String assignmentId, String actualCostId) {
        ActualCost actualCost = workOrderDao.getActualCost(workOrderId, actualCostId);
        List<ActualCost> proratedCosts = getProratedActualCost(workOrderId, actualCost);
        proratedCosts.forEach(proratedCost -> proratedCost.actualCostId = stringUtil.getUUID());
        return workOrderDao.prorateCostAndHours(workOrderId, assignmentId, actualCost, proratedCosts);
    }

    public List<ActualCost> getProratedActualCost(String workOrderId, ActualCost actualCost) {
        WorkOrder workOrder = workOrderDao.findById(workOrderId);

        if (workOrder.assetRefs == null || workOrder.assetRefs.size() < 2) {
            throw new ApplicationException("There must be more thant 1 asset to prorate");
        }

        if (actualCost.isProrated) {
            throw new ApplicationException("This cost has already been prorated");
        }

        if (!EWorkOrderCostType.ACTUAL.equals(actualCost.costType)) {
            throw new ApplicationException("Rework costs can not be prorated.");
        }

        ProratedCostCalculation calculator = new ProratedCostCalculation(workOrder, actualCost);
        return calculator.calculate();
    }

    public WorkOrder addNonCatalogPart(String id, NonCatalogPart nonCatalogPart) {
        nonCatalogPart.id = stringUtil.getUUID();
        validateNonCatalogPartDecimalPrecision(nonCatalogPart);
        checkForDupeNonCatalogPart(id, nonCatalogPart);
        return workOrderDao.addNonCatalogPart(id, nonCatalogPart);
    }

    public WorkOrder updateNonCatalogPart(String id, NonCatalogPart nonCatalogPart) {
        // Check for dupe, in case the update causes it to be a logical dupe
        validateNonCatalogPartDecimalPrecision(nonCatalogPart);
        checkForDupeNonCatalogPart(id, nonCatalogPart);
        return workOrderDao.updateNonCatalogPart(id, nonCatalogPart);
    }

    public WorkOrder removeNonCatalogPart(String id, NonCatalogPart nonCatalogPart) {
        return workOrderDao.removeNonCatalogPart(id, nonCatalogPart);
    }

    public String findDupeNonCatalogPart(String workOrderId, NonCatalogPart nonCatalogPart) {
        return workOrderDao.findDupeNonCatalogPart(workOrderId, nonCatalogPart);
    }

    private void validateNonCatalogPartDecimalPrecision(NonCatalogPart nonCatalogPart) {
        final int MAX_SCALE = 2;
        if (nonCatalogPart.unitCost != null && nonCatalogPart.unitCost.getScale() > MAX_SCALE) {
            throw new ApplicationException(
                    String.format("nonCatalogPart.unitCost exceeds max allowed scale of %d", MAX_SCALE));
        }
        if (nonCatalogPart.quantityUsed != null && nonCatalogPart.quantityUsed.scale() > MAX_SCALE) {
            throw new ApplicationException(
                    String.format("nonCatalogPart.quantityUsed exceeds max allowed scale of %d", MAX_SCALE));
        }
    }

    private void checkForDupeNonCatalogPart(String workOrderId, NonCatalogPart nonCatalogPart) {
        String dupeNonCatalogPartId = findDupeNonCatalogPart(workOrderId, nonCatalogPart);
        if (dupeNonCatalogPartId != null) {
            throw new ApplicationException("Duplicate Part Description, Provided By, Source, and Unit Cost");
        }
    }

    public List<NonCatalogPart> getNonCatalogParts() {
        return workOrderDao.getNonCatalogParts();
    }

    public List<String> findSourceOptions() {
        return workOrderDao.findSourceOptions();
    }

    public List<PartOption> findPartOptions() {
        return workOrderDao.findPartOptions();
    }

    public void processAssetRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        AssetRef assetRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), AssetRef.class);
        EDataReferenceEventType eDataReferenceEventType;
        int affectedRecords = 0;

        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.DELETE;
            affectedRecords = workOrderDao.deleteAssetRef(assetRef);
        } else if (Boolean.FALSE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.UPDATE;
            affectedRecords = workOrderDao.updateAssetRef(assetRef);
        } else {
            throw new ApplicationException(UNABLE_DETERMINE_DATA_REFERENCE_TYPE);
        }

        logger.info("Processed {} WorkOrder records for {} of AssetRef, id {}",
                affectedRecords, eDataReferenceEventType.displayText, assetRef.getId());
    }

    public void processSpaceRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        SpaceRef spaceRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), SpaceRef.class);
        EDataReferenceEventType eDataReferenceEventType;

        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.DELETE;
        } else if (Boolean.FALSE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.UPDATE;
        } else {
            throw new ApplicationException(UNABLE_DETERMINE_DATA_REFERENCE_TYPE);
        }

        int affectedRecords = workOrderDao.updateSpaceRef(spaceRef, eDataReferenceEventType);
        logger.info("Processed {} WorkOrder records for {} of SpaceRef, id {}",
                affectedRecords, eDataReferenceEventType.displayText, spaceRef.getId());
    }

    public void processScheduleRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        ScheduleRef scheduleRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), ScheduleRef.class);
        EDataReferenceEventType eDataReferenceEventType;
        int affectedRecords = 0;

        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.DELETE;
            affectedRecords = workOrderDao.deleteScheduleRef(scheduleRef);
        } else if (Boolean.FALSE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.UPDATE;
            affectedRecords = workOrderDao.updateScheduleRef(scheduleRef);
        } else {
            throw new ApplicationException(UNABLE_DETERMINE_DATA_REFERENCE_TYPE);
        }

        logger.info("Processed {} WorkOrder records for {} of ScheduleRef, id {}",
                affectedRecords, eDataReferenceEventType.displayText, scheduleRef.getId());
    }

    public PriorityGroupRef getPriorityGroupFromRequirementCriticality(ERequirementCriticality eRequirementCriticality) {
        PriorityGroupRef priorityGroupRef = null;
        String priorityGroupName = null;
        switch (eRequirementCriticality) {
            case IMMINENT:
            case MC_IMMINENT:
                priorityGroupName = PRIORITY_GROUP_EMERGENCY_NAME;
                break;
            case SERIOUS:
            case MC_SERIOUS:
                priorityGroupName = PRIORITY_GROUP_URGENT_NAME;
                break;
            case MODERATE:
            case MC_MODERATE:
            case MINOR:
            case MC_MINOR:
            case NEGLIGIBLE:
            case MC_NEGLIGIBLE:
                priorityGroupName = PRIORITY_GROUP_ROUTINE_NAME;
                break;
        }
        
        PriorityGroup priorityGroup = null;
        if (priorityGroupName != null) {
            priorityGroup = getPriorityGroupByName(priorityGroupName);
        }
        if (priorityGroup != null) {
            priorityGroupRef = priorityGroup.getRef();
        }
        return priorityGroupRef;
    }

    public SeverityRef getSeverityFromRequirementCriticality(ERequirementCriticality eRequirementCriticality) {
        SeverityRef severityRef = null;
        String severityName = null;
        switch (eRequirementCriticality) {
            case IMMINENT:
            case MC_IMMINENT:
                severityName = SEVERITY_RAC1_IMMINENT_NAME;
                break;
            case SERIOUS:
            case MC_SERIOUS:
                severityName = SEVERITY_RAC2_SERIOUS_NAME;
                break;
            case MODERATE:
            case MC_MODERATE:
                severityName = SEVERITY_RAC3_MODERATE_NAME;
                break;
            case MINOR:
            case MC_MINOR:
                severityName = SEVERITY_RAC4_MINOR_NAME;
                break;
            case NEGLIGIBLE:
            case MC_NEGLIGIBLE:
                severityName = SEVERITY_RAC5_NEGLIGIBLE_NAME;
                break;
        }
        Severity severity = severityDao.findByNameIgnoreCase(severityName);
        if (severity != null) {
            severityRef = severity.getRef();

        }
        return severityRef;
    }

    public PriorityGroupRef getDefaultPriorityGroupRef() {
        return this.getPriorityGroupByName(DEFAULT_PRIORITY_GROUP_NAME).getRef();
    }

    public SeverityRef getDefaultSeverityRef() {
        return this.getSeverityByName(DEFAULT_SEVERITY_NAME).getRef();
    }

    public ClassificationTypeRef getDefaultClassificationTypeRef() {
        return this.getClassificationTypeByName(DEFAULT_CLASSIFICATION_TYPE_NAME).getRef();
    }

    public WorkOrder createDeficiencyWorkOrder(Asset asset, String requesterName, String requesterContactNumber) {
        WorkOrder workOrder = new WorkOrder();

        if (asset == null) {
            throw new ApplicationException("An asset is required.");
        }

        workOrder.requesterName = requesterName;
        workOrder.requesterContactNumber = requesterContactNumber;
        workOrder.classificationTypeRef = getActiveClassificationTypeRef("Equipment Deficiency");
        workOrder.priorityGroupRef = getActivePriorityGroupRef(PRIORITY_GROUP_ROUTINE_NAME);
        int fiscalYear = DateUtil.getCurrentFiscalYear();
        workOrder.fundingFiscalYear = String.valueOf(fiscalYear);
        workOrder.managedByOrganizationRef = asset.managedByNodeRef;

        Date date = dateUtil.getCurrentUTCDate();
        workOrder.requestDate = date;
        workOrder.workOrderNumber = stringUtil.getUniqueIdentifier();

        StringBuilder subject = new StringBuilder("Condition WO for ");
        subject.append(asset.identifier);
        workOrder.subject = subject.toString();

        Assessment assessment = findLastAssessment(asset);
        workOrder.description = createDescriptionForDeficiencyWorkOrder(asset, assessment);
        workOrder.assetRefs = new ArrayList<>();
        workOrder.assetRefs.add(asset.getRef());
        workOrder.assetRiskFactors = getAssetRiskFactors(workOrder);

        if (asset.locationInformation != null) {
            workOrder.facilityRef = asset.locationInformation.facilityRef;
            workOrder.siteRef = asset.locationInformation.installationSiteRef;
            workOrder.otherLocation = asset.locationInformation.otherLocation;

            if (asset.locationInformation.spaceRef != null) {
                workOrder.spaceRefs = new ArrayList<>();
                workOrder.spaceRefs.add(asset.locationInformation.spaceRef);
            }
        }

        if (asset.additionalInformation != null) {
            if (asset.additionalInformation.qaInspectionMethod != null) {
                workOrder.isQualityAssuranceRequired = EQaQcInspectionMethod.AUTOMATIC.equals(asset.additionalInformation.qaInspectionMethod);
                workOrder.isQualityAssuranceSampled = workOrder.isQualityAssuranceRequired;
            }

            if (asset.additionalInformation.qcInspectionMethod != null) {
                workOrder.isQualityControlRequired = EQaQcInspectionMethod.AUTOMATIC.equals(asset.additionalInformation.qcInspectionMethod);
                workOrder.isQualityControlSampled = workOrder.isQualityControlRequired;
            }
        }

        Assignment assignment = new Assignment();
        assignment.reason = EAssignmentReason.PERFORMANCE_OF_WORK;
        assignment.assignedDate = new Date();
        assignment.contract = new Contract();
        workOrder.assignments.add(assignment);

        return createWorkOrder(workOrder);
    }

    private Assessment findLastAssessment(Asset asset) {
        Assessment assessment = null;
        if (asset.conditionInformation != null && asset.conditionInformation.assessments != null
                && !asset.conditionInformation.assessments.isEmpty()) {
            for (Assessment current : asset.conditionInformation.assessments) {
                if (assessment == null
                        || (current.createdDate != null
                        && current.createdDate.compareTo(assessment.createdDate) > 0)) {
                    assessment = current;
                }
            }
        }

        return assessment;
    }

    private String createDescriptionForDeficiencyWorkOrder(Asset asset, Assessment assessment) {
        StringBuilder description = new StringBuilder("Asset: ");
        description.append(asset.identifier).append(System.lineSeparator());
        description.append("Condition: ");

        if (assessment != null && assessment.condition != null) {
            description.append(assessment.condition.displayText);
        }

        description.append(System.lineSeparator());

        description.append("Condition Observations: ");

        if (assessment != null && assessment.conditionObservations != null) {
            description.append(assessment.conditionObservations);
        }

        description.append(System.lineSeparator());

        description.append("Condition Recommendations: ");

        if (assessment != null && assessment.conditionRecommendations != null) {
            description.append(assessment.conditionRecommendations);
        }

        description.append(System.lineSeparator());
        return description.toString();
    }

    public List<WorkOrder> getByAssetIds(List<String> assetIds) {
        return workOrderDao.findByAssetIds(assetIds);
    }

    public void processAssetGroupRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        AssetGroupRef assetGroupRef =
                jsonUtil.deserialize(dataReferenceUpdate.getObject(), AssetGroupRef.class);
        EDataReferenceEventType eDataReferenceEventType;
        int affectedRecords = 0;

        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.DELETE;
            // Deletes are handled elsewhere
        } else if (Boolean.FALSE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.UPDATE;
            affectedRecords = workOrderDao.updateAssetGroupRef(assetGroupRef);
        } else {
            throw new ApplicationException(UNABLE_DETERMINE_DATA_REFERENCE_TYPE);
        }

        logger.info("Processed {} Work Order records for {} of assetGroupRef, id {}",
                affectedRecords, eDataReferenceEventType.displayText, assetGroupRef.getId());
    }

    public void updateAssetGroupScheduledWorkOrderAssetRefs(Schedule schedule) {
        updateScheduledWorkOrders(schedule);
    }

    public List<WorkLoadSummary> getWorkLoadSummary(WorkLoadSearchCriteria workLoadSearchCriteria) {
        workLoadSearchCriteria.node = getCurrentUser().currentOrgId;
        return workLoadSummaryDao.getWorkLoadSummary(workLoadSearchCriteria);
    }

    public List<WorkOrder> getHigherPriorityWorkOrders(Schedule schedule) {
        return workOrderDao.getHigherPriorityWorkOrders(schedule);
    }

    public List<WorkOrder> getLowerPriorityWorkOrders(Schedule schedule) {
        return workOrderDao.getLowerPriorityWorkOrders(schedule);
    }

    public List<WorkOrder> getRelatedWorkOrders(Schedule schedule) {
        return workOrderDao.getRelatedWorkOrders(schedule);
    }

    public WorkOrderDashboardInfo getWorkOrderDashboardStats() {
        WorkOrderDashboardInfo workOrderDashboardInfo = new WorkOrderDashboardInfo();

        workOrderDashboardInfo.startOfWorkLoadMonth = determineStartOfWorkLoadMonth();
        workOrderDashboardInfo.activeOldWorkOrdersDays = getActiveOldWorkOrdersDays();
        workOrderDashboardInfo.awaitingPartsDays = searchHelper.getSearchResultLimit(getConfigValue("awaitingPartsDays"));
        workOrderDashboardInfo.externalCmmsErrors = getNumberOfExternalCmmsErrors();

        workOrderDashboardInfo = workOrderDao.getWorkOrderDashboardInfo(workOrderDashboardInfo, getCurrentUser().currentOrgId);

        return workOrderDashboardInfo;
    }

    public List<CmmsErrorType> getCmmsErrorTypes() {
        return cmmsErrorTypeDao.findAll();
    }

    public CmmsErrorType getCmmsErrorTypeByKey(String errorType) {
        return cmmsErrorTypeDao.findByErrorType(errorType);
    }

    public List<CmmsError> getCmmsErrors(CmmsErrorSearchCriteria cmmsErrorSearchCriteria) {
        return cmmsErrorDao.getCmmsErrors(cmmsErrorSearchCriteria, getCurrentUser().currentOrgId);
    }

    public void deleteCmmsError(String cmmsErrorId) {
        cmmsErrorDao.deleteById(cmmsErrorId, getCurrentUser());
    }

    public CmmsError createCmmsError(CmmsError cmmsError) {
        return cmmsErrorDao.insert(cmmsError);
    }

    private int getActiveOldWorkOrdersDays() {
        Configuration activeOldWorkOrdersDaysConfiguration = workOrderConfigurationDao.getConfigProperty("activeOldWorkOrderDays");
        int activeOldWorkOrdersDays = 60;

        if (activeOldWorkOrdersDaysConfiguration != null && activeOldWorkOrdersDaysConfiguration.value != null
                && NumberUtil.canParseInteger(activeOldWorkOrdersDaysConfiguration.value)) {
            activeOldWorkOrdersDays = NumberUtil.tryParseInteger(activeOldWorkOrdersDaysConfiguration.value, activeOldWorkOrdersDays);
        }

        return activeOldWorkOrdersDays;
    }

    public List<WorkLoadSummary> getWorkLoadSummaryForNextMonth(WorkLoadSearchCriteria workLoadSearchCriteria) {
        Date startOfWorkLoadMonth = determineStartOfWorkLoadMonth();
        LocalDate startOfMonth = DateUtil.localDateFromDate(startOfWorkLoadMonth);
        LocalDate endOfMonth = startOfMonth.with(TemporalAdjusters.lastDayOfMonth());

        workLoadSearchCriteria.fromDate = startOfWorkLoadMonth;
        workLoadSearchCriteria.toDate = DateUtil.dateFromLocalDate(endOfMonth);
        workLoadSearchCriteria.node = getCurrentUser().currentOrgId;

        return workLoadSummaryDao.getWorkLoadSummary(workLoadSearchCriteria);
    }

    private Date determineStartOfWorkLoadMonth() {
        LocalDate start = getWorkLoadSummaryStartLocalDate();
        Date startOfWorkLoadMonth = DateUtil.dateFromLocalDate(start);
        LocalDate endOfMonth = start.with(TemporalAdjusters.lastDayOfMonth());
        LocalDate startOfNextMonth = start.with(TemporalAdjusters.firstDayOfNextMonth());

        WorkLoadSearchCriteria workLoadSearchCriteria = new WorkLoadSearchCriteria();
        workLoadSearchCriteria.fromDate = DateUtil.dateFromLocalDate(start);
        workLoadSearchCriteria.toDate = DateUtil.dateFromLocalDate(endOfMonth);
        workLoadSearchCriteria.node = getCurrentUser().currentOrgId;

        Configuration workLoadForMonthDaysOutConfiguration = workOrderConfigurationDao.getConfigProperty("workLoadForMonthDaysOut");
        int workLoadForMonthDaysOut = 10;

        if (workLoadForMonthDaysOutConfiguration != null && workLoadForMonthDaysOutConfiguration.value != null
                && NumberUtil.canParseInteger(workLoadForMonthDaysOutConfiguration.value)) {
            workLoadForMonthDaysOut = NumberUtil.tryParseInteger(workLoadForMonthDaysOutConfiguration.value, 10);
        }

        if (workLoadSummaryDao.getSizeOfWorkLoad(workLoadSearchCriteria) == 0
                && start.until(startOfNextMonth, ChronoUnit.DAYS) <= workLoadForMonthDaysOut) {
            startOfWorkLoadMonth = DateUtil.dateFromLocalDate(startOfNextMonth);
        }

        return startOfWorkLoadMonth;
    }

    private LocalDate getWorkLoadSummaryStartLocalDate() {
        LocalDate start;
        long olderThanTodayUnopenedWorkOrderCount = getOlderThanTodayUnopenedWorkOrderCount();
        if (olderThanTodayUnopenedWorkOrderCount > 0) {
            WorkLoadSearchCriteria olderWorkLoadSearchCriteria = getOlderThanTodayWorkLoadSearchCriteria();
            List<WorkLoadSummary> workLoadSummary = workLoadSummaryDao.getWorkLoadSummary(olderWorkLoadSearchCriteria);
            start = DateUtil.localDateFromDate(workLoadSummary.get(0).estimatedStartDate);
        } else {
            start = DateUtil.truncateToday();
        }
        return start;
    }

    private long getOlderThanTodayUnopenedWorkOrderCount() {
        WorkLoadSearchCriteria workLoadSearchCriteria = getOlderThanTodayWorkLoadSearchCriteria();
        return workLoadSummaryDao.getSizeOfWorkLoad(workLoadSearchCriteria);
    }

    private WorkLoadSearchCriteria getOlderThanTodayWorkLoadSearchCriteria() {
        LocalDate yesterday = DateUtil.truncateToday().minusDays(1L);
        WorkLoadSearchCriteria workLoadSearchCriteria = new WorkLoadSearchCriteria();
        workLoadSearchCriteria.toDate = DateUtil.dateFromLocalDate(yesterday);
        workLoadSearchCriteria.node = getCurrentUser().currentOrgId;
        return workLoadSearchCriteria;
    }

    public long getNumberOfExternalCmmsErrors() {
        CmmsErrorSearchCriteria searchCriteria = new CmmsErrorSearchCriteria();
        searchCriteria.fromDate = DateUtil.dateFromLocalDate(LocalDate.now().minusDays(7));
        return cmmsErrorDao.getNumberOfCmmsErrors(searchCriteria, getCurrentUser().currentOrgId);
    }

    public List<WorkOrder> getWorkOrdersBySectionId(String sectionId) {
        return workOrderDao.getWorkOrdersBySectionId(sectionId);
    }

    public List<LaborRateFactor> getLaborRateFactors() {
        return laborRateFactorDao.findAll();
    }

    public WorkOrder saveAssignmentEstimate(String workOrderId, Assignment assignment) {
        WorkOrder workOrder = workOrderDao.saveAssignmentEstimate(workOrderId, calculateAssignmentEstimatedLabor(assignment));
        return updateEstimatedTotals(workOrder);
    }

    private Assignment calculateAssignmentEstimatedLabor(Assignment assignment) {
        EstimatedLaborCostCalculation calculator = new EstimatedLaborCostCalculation(assignment);
        return calculator.calculate();
    }

    public WorkOrder calculateEstimatedAndActualTotals(WorkOrder workOrder) {
        workOrder = calculateEstimatedTotals(workOrder);
        workOrder = calculateActualTotals(workOrder);
        return workOrder;
    }

    private WorkOrder calculateEstimatedTotals(WorkOrder workOrder) {
        EstimatedCostCalculation calculator = new EstimatedCostCalculation(workOrder);
        return calculator.calculate();
    }

    private WorkOrder calculateActualTotals(WorkOrder workOrder) {
        ActualCostCalculation calculator = new ActualCostCalculation(workOrder);
        return calculator.calculate();
    }

    private WorkOrder updateEstimatedTotals(WorkOrder workOrder) {
        return workOrderDao.update(calculateEstimatedTotals(workOrder));
    }

    public WorkOrder saveDonatedResources(String workOrderId, List<String> donatedResources) {
        return workOrderDao.saveDonatedResources(workOrderId, donatedResources);
    }

    public WorkOrder updateWorkOrderSections(WorkOrder workOrder) {
        WorkOrder persisted = findById(workOrder.getId());
        persisted.sectionRefs = workOrder.sectionRefs;
        persisted.assetRefs = workOrder.assetRefs;
        return workOrderDao.update(persisted);
    }

    public List<WorkOrder> getAssociateWorkOrders(String workOrderId) {
        return workOrderDao.getAssociateWorkOrders(workOrderId);
    }

    public List<WorkOrder> getAssociateAndNonAssociateWorkOrders(String workOrderId) {
        return workOrderDao.getAssociateAndNonAssociateWorkOrders(workOrderId);
    }

    public WorkOrder updateAssociateWorkOrders(WorkOrder workOrder) {
        WorkOrder persisted = findById(workOrder.getId());
        persisted.associateWorkOrders = workOrder.associateWorkOrders;
        return workOrderDao.update(persisted);
    }

    public void addAssociateWorkOrder(String workOrderNumber, String workOrderNumberToAdd) {
        WorkOrder workOrder = workOrderDao.findByWorkOrderNumber(workOrderNumber);
        boolean workOrderNumberAlreadyAdded = workOrder.associateWorkOrders.stream().anyMatch(associateWorkOrder -> Objects.equals(associateWorkOrder.workOrderNumber, workOrderNumberToAdd));
        if (!workOrderNumberAlreadyAdded) {
            AssociateWorkOrder associateWorkOrder = new AssociateWorkOrder();
            associateWorkOrder.workOrderNumber = workOrderNumberToAdd;
            workOrder.associateWorkOrders.add(associateWorkOrder);
        }
        workOrderDao.update(workOrder);
    }

    public void removeAssociateWorkOrder(String workOrderNumber, String workOrderNumberToRemove) {
        WorkOrder workOrder = workOrderDao.findByWorkOrderNumber(workOrderNumber);
        workOrder.associateWorkOrders.removeIf(associateWorkOrder -> Objects.equals(associateWorkOrder.workOrderNumber, workOrderNumberToRemove));
        workOrderDao.update(workOrder);
    }

    public WorkOrder updateWorkOrderAssets(WorkOrder workOrder) {
        WorkOrder persisted = findById(workOrder.getId());
        persisted.assetRefs = workOrder.assetRefs;
        persisted.spaceRefs = workOrder.spaceRefs;
        persisted.equipmentInspectionList = buildEquipmentInspectionList(persisted);
        persisted.assetRiskFactors = getAssetRiskFactors(workOrder);

        updateQualityControlIfModified(persisted, workOrder.isQualityControlRequired, EQualitySelectionCriteria.AUTOMATIC);
        updateQualityAssuranceIfModified(persisted, workOrder.isQualityAssuranceRequired, EQualitySelectionCriteria.AUTOMATIC);

        return workOrderDao.update(persisted);
    }

    private List<ERiskFactor> getAssetRiskFactors(WorkOrder workOrder) {
        List<ERiskFactor> assetRiskFactors = new ArrayList<>();
        if (workOrder.assetRefs != null) {
            Set<ERiskFactor> riskFactorSet = workOrder.assetRefs.stream()
                    .map(assetRef -> assetRef.riskFactor)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toUnmodifiableSet());
            assetRiskFactors.addAll(riskFactorSet);
        }
        return assetRiskFactors;
    }

    public WorkOrder updateWorkOrderProject(String id, RealPropertyProjectRef projectRef) {
        return workOrderDao.updateWorkOrderProject(id, projectRef);
    }

    public WorkOrder updateQuality(WorkOrder workOrder) {
        WorkOrder persisted = workOrderDao.findById(workOrder.getId());
        updateQualityControlIfModified(persisted, workOrder.isQualityControlRequired, EQualitySelectionCriteria.MANUAL);
        updateQualityAssuranceIfModified(persisted, workOrder.isQualityAssuranceRequired, EQualitySelectionCriteria.MANUAL);

        return workOrderDao.updateQuality(persisted);
    }

    private void updateQualityControlIfModified(WorkOrder workOrder, boolean isQualityControlRequired, EQualitySelectionCriteria selectionCriteria) {
        if (EQualitySelectionCriteria.AUTOMATIC.equals(selectionCriteria) && !isQualityControlRequired) {
            return;
        }

        workOrder.isQualityControlRequired = isQualityControlRequired;

        if (isQualityControlRequired
                && workOrder.qualityControlSelection == null) {
            QualitySelection qualitySelection = new QualitySelection();
            qualitySelection.selectionCriteria = selectionCriteria;
            qualitySelection.selectionDate = new Date();
            workOrder.qualityControlSelection = qualitySelection;
        } else if (!isQualityControlRequired) {
            workOrder.qualityControlSelection = null;
        }
    }

    private void updateQualityAssuranceIfModified(WorkOrder workOrder, boolean isQualityAssuranceRequired, EQualitySelectionCriteria selectionCriteria) {
        if (EQualitySelectionCriteria.AUTOMATIC.equals(selectionCriteria) && !isQualityAssuranceRequired) {
            return;
        }

        workOrder.isQualityAssuranceRequired = isQualityAssuranceRequired;

        if (isQualityAssuranceRequired
                && workOrder.qualityAssuranceSelection == null) {
            QualitySelection qualitySelection = new QualitySelection();
            qualitySelection.selectionCriteria = selectionCriteria;
            qualitySelection.selectionDate = new Date();
            workOrder.qualityAssuranceSelection = qualitySelection;
        } else if (!isQualityAssuranceRequired) {
            workOrder.qualityAssuranceSelection = null;
        }
    }

    public WorkOrder addQualityEvent(String id, QualityEvent qualityEvent) {
        if (qualityEvent.evaluationHours == null) {
            qualityEvent.evaluationHours = 0.0f;
        }

        return workOrderDao.addQualityEvent(id, qualityEvent);
    }

    public int getBulkUpdateRecordLimit() {
        int limit = 500;
        String rawValue = getConfigValue("bulkUpdateRecordLimit");
        if (!StringUtil.isEmptyOrNull(rawValue)) {
            limit = Integer.parseInt(rawValue);
        }
        return limit;
    }

    public List<WorkOrder> getWorkOrdersForPrioritization(String priorityGroupId, String classificationTypeId, String facilityId) {
        return workOrderDao.getWorkOrdersForPrioritization(priorityGroupId, classificationTypeId, facilityId);
    }

    public int updateWorkOrderPriorityOrder(List<WorkOrder> workOrders) {
        return workOrderDao.updateWorkOrderPriorityOrder(workOrders);
    }

    public long getClosedWorkOrderCountByFacilityId(String facilityId) {
        return workOrderDao.getClosedWorkOrderCountByFacilityId(facilityId);
    }

    public long getOpenWorkOrderCountByFacilityId(String facilityId) {
        return workOrderDao.getOpenWorkOrderCountByFacilityId(facilityId);
    }

    public long getActiveWorkOrderCountByAssetId(String assetId) {
        return workOrderDao.getActiveWorkOrderCountByAssetId(assetId);
    }

    public int getNextPriorityNumber(String priorityGroupId, String classificationTypeId, String facilityId) {
        int priorityNumber = 9999;
        ClassificationType recurringWork = getClassificationTypeByName(CLASSIFICATION_TYPE_NAME_RECURRING_WORK);
        if (!Objects.equals(recurringWork.getId(), classificationTypeId)) {
            priorityNumber = workOrderDao.getNextPriorityNumber(priorityGroupId, classificationTypeId, facilityId);
        }
        return priorityNumber;
    }

    public WorkOrder saveLeavingReviewStepData(WorkOrder workOrder) {
        WorkOrder persisted = findById(workOrder.getId());
        persisted.relatedCause = workOrder.relatedCause;
        persisted.closeOutReason = workOrder.closeOutReason;
        persisted.completionDate = workOrder.completionDate;
        return workOrderDao.update(persisted);
    }

    public WorkOrder updateWorkOrderRequirementRef(String workOrderId, RequirementRef requirementRef) {
        return workOrderDao.updateRequirementRef(workOrderId, requirementRef);
    }

    public List<WorkOrder> getWorkOrdersByRequirementId(String requirementId) {
        return workOrderDao.getWorkOrdersByRequirementId(requirementId);
    }

    public WorkOrder clearCloseOutReason(WorkOrder workOrder) {
        WorkOrder persisted = findById(workOrder.getId());
        persisted.closeOutReason = null;
        return workOrderDao.update(persisted);
    }

    public WorkOrder saveQualitySelections(WorkOrder workOrder) {
        WorkOrder persisted = findById(workOrder.getId());
        persisted.qualityAssuranceSelection = workOrder.qualityAssuranceSelection;
        persisted.qualityControlSelection = workOrder.qualityControlSelection;
        persisted.isQualityControlSampled = workOrder.isQualityControlSampled;
        persisted.isQualityControlRequired = workOrder.isQualityControlRequired;
        persisted.isQualityAssuranceSampled = workOrder.isQualityAssuranceSampled;
        persisted.isQualityAssuranceRequired = workOrder.isQualityAssuranceRequired;
        return workOrderDao.update(persisted);
    }

    public List<EquipmentInspection> buildEquipmentInspectionList(WorkOrder workOrder) {
        if (workOrder.scheduleRef == null || StringUtil.isEmptyOrNull(workOrder.scheduleRef.getId())) {
            return new ArrayList<>();
        }

        List<EquipmentInspection> inspectionList = new ArrayList<>(workOrder.equipmentInspectionList);
        // NEW AND UPDATE CONDITIONS
        for (int i = 0; i < workOrder.assetRefs.size(); i++) {
            int finalI = i;
            boolean equipmentPresent = workOrder.equipmentInspectionList.stream().anyMatch(e -> e.equipmentId.equals(workOrder.assetRefs.get(finalI).id));
            if (!equipmentPresent) {
                EquipmentInspection equipmentInspection = new EquipmentInspection();
                equipmentInspection.equipmentId = workOrder.assetRefs.get(finalI).id;
                equipmentInspection.comment = "";
                equipmentInspection.equipmentInspectionStatus = EEquipmentInspectionStatus.UNDETERMINED.displayText;
                equipmentInspection.statusDate = null;
                inspectionList.add(equipmentInspection);
            }
        }
        // REMOVE CONDITION
        List<EquipmentInspection> equipmentToRemove = new ArrayList<>();
        for (int i = 0; i < inspectionList.size(); i++) {
            int finalI = i;
            boolean equipmentPresent = workOrder.assetRefs.stream().anyMatch(e -> e.id.equals(inspectionList.get(finalI).equipmentId));
            if (!equipmentPresent) {
                equipmentToRemove.add(inspectionList.get(finalI));
            }
        }
        for (int i = 0; i < equipmentToRemove.size(); i++) {
            int finalI = i;
            inspectionList.removeIf(e -> e.equipmentId.equals(equipmentToRemove.get(finalI).equipmentId));
        }
        return inspectionList;
    }

    public WorkOrder updateWorkOrderEquipmentInspections(WorkOrder workOrder) {
        WorkOrder persisted = findById(workOrder.getId());
        persisted.equipmentInspectionList = workOrder.equipmentInspectionList;
        return workOrderDao.update(persisted);
    }

    public List<WorkOrder> getByExternalWorkOrderId(String externalWorkOrderId, String managedByOrgId) {
        return workOrderDao.getByExternalWorkOrderId(externalWorkOrderId, managedByOrgId);
    }

    public void addMaximoEventHistory(String workOrderId, MaximoEventHistory maximoEventHistory) {
        workOrderDao.addMaximoEventHistory(workOrderId, maximoEventHistory);
    }

    public List<CmmsExpenseCenter> getCmmsExpenseCenters() {
        return cmmsExpenseCenterDao.getCmmsExpenseCenters();
    }

    public List<CmmsExpenseCenter> getCmmsExpenseCentersByOrganizationId(String organizationId) {
        return cmmsExpenseCenterDao.getCmmsExpenseCentersByOrganizationId(organizationId);
    }

    public CmmsExpenseCenter getCmmsExpenseCenterByExpenseCenterId(String expenseCenterId) {
        CmmsExpenseCenter retVal = null;
        List<CmmsExpenseCenter> expenseCenters = cmmsExpenseCenterDao.findByExpenseCenterId(expenseCenterId);
        if (!ListUtil.isEmpty(expenseCenters) && expenseCenters.size() == 1) {
            retVal = expenseCenters.get(0);
        }
        return retVal;
    }

    public CmmsExpenseCenter createCmmsExpenseCenter(CmmsExpenseCenter cmmsExpenseCenter) {
        return cmmsExpenseCenterDao.insert(cmmsExpenseCenter);
    }

    public CmmsExpenseCenter updateCmmsExpenseCenter(CmmsExpenseCenter cmmsExpenseCenter) {
        if (cmmsExpenseCenter.dmlssRealPropertyFunding == null) {
            CmmsExpenseCenter existingCmmsExpenseCenter = cmmsExpenseCenterDao.findById(cmmsExpenseCenter.getId());
            if (existingCmmsExpenseCenter.dmlssRealPropertyFunding != null) {
                cmmsExpenseCenter.dmlssRealPropertyFunding = existingCmmsExpenseCenter.dmlssRealPropertyFunding;
            }
        }
        return cmmsExpenseCenterDao.update(cmmsExpenseCenter);
    }

    public void deleteCmmsExpenseCenter(String id) {
        cmmsExpenseCenterDao.deleteById(id);
    }

    public List<CmmsExpenseCenter> getCmmsExpenseCentersByDodaacAndFiscalYear(String dodaac, String fiscalYear) {
        return cmmsExpenseCenterDao.getCmmsExpenseCentersByDodaacAndFiscalYear(dodaac, fiscalYear);
    }

    public List<CmmsExpenseCenter> getCmmsExpenseCentersByOrganizationAndFiscalYear(String orgId, String fiscalYear) {
        return cmmsExpenseCenterDao.getCmmsExpenseCentersByOrganizationAndFiscalYear(orgId, fiscalYear);
    }

    public CmmsExpenseCenter getCmmsExpenseCenterIdAndOrg(String expenseCenterId, String orgId) {
        return cmmsExpenseCenterDao.findByExpenseCenterIdAndOrg(expenseCenterId, orgId);
    }

    public CmmsExpenseCenter getDefaultCmmsExpenseCenter(String dodaac, String fiscalYear) {
        CmmsExpenseCenter defaultExpenseCenter = null;
        List<CmmsExpenseCenter> expenseCenters = getCmmsExpenseCentersByDodaacAndFiscalYear(dodaac, fiscalYear);

        if (!ListUtil.isEmpty(expenseCenters)) {
            for (CmmsExpenseCenter expenseCenter : expenseCenters) {
                if (expenseCenter.isDefault) {
                    defaultExpenseCenter = expenseCenter;
                    break;
                }
            }
            if (defaultExpenseCenter == null) {
                defaultExpenseCenter = expenseCenters.get(0);
            }
        }
        return defaultExpenseCenter;
    }

    public CmmsExpenseCenter getCmmsExpenseCenterById(String id) {
        return cmmsExpenseCenterDao.findById(id);
    }

    public WorkOrder saveCmmsExpenseCenter(WorkOrder workOrder) {
        WorkOrder persisted = findById(workOrder.getId());
        persisted.cmmsExpenseCenterRef = workOrder.cmmsExpenseCenterRef;
        persisted.fundingFiscalYear = workOrder.fundingFiscalYear;
        return workOrderDao.update(persisted);
    }

    public void updateWorkOrderCompletionDate(String workOrderId, Date completionDate) {
        workOrderDao.updateWorkOrderCompletionDate(workOrderId, completionDate);
    }

    /*
     * We have two different Configuration classes. We'll be going to one one day. For now, making it work.
     * Applies to getAllConfigurations, addUpdateConfiguration, getConfiguration, and getConfigurationByName
     */
    public List<logicole.common.datamodels.Configuration> getAllConfigurations() {
        List<logicole.common.datamodels.Configuration> configsToReturn = new ArrayList<>();
        List<Configuration> configsFromDb = workOrderConfigurationDao.findAll();
        configsFromDb.forEach(config -> {
            logicole.common.datamodels.Configuration configToReturn = new logicole.common.datamodels.Configuration();
            configToReturn.setId(config.getId());
            configToReturn.owner = WORK_ORDER;
            configToReturn.name = config.property;
            configToReturn.value = config.value;
            configsToReturn.add(configToReturn);
        });
        return configsToReturn;
    }

    public logicole.common.datamodels.Configuration addUpdateConfiguration(logicole.common.datamodels.Configuration configuration) {
        logicole.common.datamodels.general.Configuration configurationToSave = new logicole.common.datamodels.general.Configuration();
        configurationToSave.setId(configuration.getId());
        configurationToSave.property = configuration.name;
        configurationToSave.value = configuration.value;
        configurationToSave = workOrderConfigurationDao.save(configurationToSave);

        logicole.common.datamodels.Configuration configurationToReturn = new logicole.common.datamodels.Configuration();
        configurationToReturn.setId(configurationToSave.getId());
        configurationToReturn.owner = WORK_ORDER;
        configurationToReturn.name = configurationToSave.property;
        configurationToReturn.value = configurationToSave.value;
        return configurationToReturn;
    }

    public logicole.common.datamodels.Configuration getConfiguration(String id) {
        Configuration configuration1 = workOrderConfigurationDao.findById(id);
        logicole.common.datamodels.Configuration configuration = new logicole.common.datamodels.Configuration();
        configuration.setId(configuration1.getId());
        configuration.owner = WORK_ORDER;
        configuration.name = configuration1.property;
        configuration.value = configuration1.value;
        return configuration;
    }

    public logicole.common.datamodels.Configuration getConfigurationByName(String name) {
        Configuration configuration1 = workOrderConfigurationDao.getConfigProperty(name);
        logicole.common.datamodels.Configuration configuration = new logicole.common.datamodels.Configuration();
        configuration.setId(configuration1.getId());
        configuration.owner = WORK_ORDER;
        configuration.name = configuration1.property;
        configuration.value = configuration1.value;
        return configuration;
    }

    public WorkOrder createServiceRequest(WorkOrder workOrder) {
        int fiscalYear = DateUtil.getCurrentFiscalYear();
        workOrder.fundingFiscalYear = String.valueOf(fiscalYear);
        workOrder.workOrderNumber = stringUtil.getUniqueIdentifier();
        ClassificationType classificationType = getClassificationTypeByName(CLASSIFICATION_TYPE_NAME_SERVICE_REQUEST);

        if (classificationType != null) {
            workOrder.classificationTypeRef = classificationType.getRef();
        }

        workOrder.priorityNumber = getNextPriorityNumber(workOrder.priorityGroupRef.id, workOrder.classificationTypeRef.id, workOrder.facilityRef.id);
        workOrder.isServiceRequest = true;
        return this.workOrderDao.insert(workOrder);
    }

    public List<ServiceRequest> getServiceRequests(ServiceRequestSearchCriteria searchCriteria) {
        searchCriteria.userId = searchCriteria.searchScope == EServiceRequestSearchScope.USER ? getCurrentUser().id : null;
        searchCriteria.node = getCurrentUser().currentOrgId;
        return serviceRequestDao.getWorkRequests(searchCriteria);
    }

    public WorkOrder cloneServiceRequest(String id) {
        WorkOrder cloned = workOrderDao.findById(id);
        WorkOrder workOrder = new WorkOrder();
        workOrder.clonedWorkOrderId = cloned.getId();
        workOrder.requestDate = new Date();
        workOrder.requestType = cloned.requestType;
        workOrder.priorityGroupRef = cloned.priorityGroupRef;
        workOrder.siteRef = cloned.siteRef;
        workOrder.facilityRef = cloned.facilityRef;

        Note note = new Note();
        note.dateCreated = new Date();
        note.firstName = "";
        note.lastName = "";
        note.noteId = ObjectId.get().toHexString();
        note.section = "";
        note.noteText = "Service Request created from Service Request - " + cloned.workOrderNumber;
        cloned.notes.add(note);

        return workOrder;
    }

    public WorkOrder updateServiceRequestLocation(WorkOrder workOrder) {
        WorkOrder persisted = findById(workOrder.getId());
        persisted.siteRef = workOrder.siteRef;
        persisted.facilityRef = workOrder.facilityRef;
        persisted.spaceRefs = workOrder.spaceRefs;
        persisted.otherLocation = workOrder.otherLocation;
        return workOrderDao.update(persisted);
    }

    public WorkOrder updateServiceRequestDetails(WorkOrder workOrder) {
        WorkOrder persisted = findById(workOrder.getId());
        persisted.subject = workOrder.subject;
        persisted.justification = workOrder.justification;
        persisted.requesterName = workOrder.requesterName;
        persisted.requestType = workOrder.requestType;
        persisted.requestDate = workOrder.requestDate;
        persisted.requesterContactNumber = workOrder.requesterContactNumber;
        persisted.priorityGroupRef = workOrder.priorityGroupRef;
        persisted.classificationTypeRef = workOrder.classificationTypeRef;
        persisted.workOrderTypeRef = workOrder.workOrderTypeRef;
        persisted.description = workOrder.description;

        return workOrderDao.update(persisted);
    }

    public WorkOrder updateWorkOrderSurvey(String workOrderId, WorkOrderSurvey survey) {
        return workOrderDao.updateWorkOrderSurvey(workOrderId, survey);
    }

    public WorkOrder addSurveyComment(String id, Comment comment) {
        return workOrderDao.addSurveyComment(id, comment);
    }

    public WorkOrder removeSurveyComment(String id, Comment comment) {
        return workOrderDao.removeSurveyComment(id, comment);
    }

    public WorkOrder saveSurveyComment(String id, Comment comment) {
        return workOrderDao.saveSurveyComment(id, comment);
    }

    public List<WorkOrder> findBySiteDodaacAndDmlssWorkRequestSerial(String siteDodaac, Integer dmlssWorkRequestSerial) {
        return workOrderDao.findBySiteDodaacAndDmlssWorkRequestSerial(siteDodaac, dmlssWorkRequestSerial);
    }

    public WorkOrder addReplaceLegacyWorkRequestStatusHistories(String workOrderId,
                                                                List<LegacyWorkRequestStatusHistory> statusHistories) {
        return workOrderDao.addReplaceLegacyWorkRequestStatusHistories(workOrderId, statusHistories);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count;
        var refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;
        String workOrderUpdateMessage = "Updated {} {} in {} WorkOrder(s)";
        String cmmsErrorUpdateMessage = "Updated {} {} in {} CMMSError(s)";
        String cmmsExpenseCenterUpdateMessage = "Updated {} {} in {} CmmsExpenseCenter(s)";

        switch (refObjectName) {
            case "FacilityRef":
                var facilityRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), FacilityRef.class);
                id = facilityRef.getId();

                count = cmmsErrorDao.updateFacilityRefs(facilityRef);
                logger.info(cmmsErrorUpdateMessage, refObjectName, id, count);

                count = workOrderDao.updateFacilityRefs(facilityRef);
                logger.info(workOrderUpdateMessage, refObjectName, id, count);

                break;
            case "InstallationRef":
                var installationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), InstallationRef.class);
                id = installationRef.getId();

                count = cmmsExpenseCenterDao.updateInstallationRefs(installationRef);
                logger.info(cmmsExpenseCenterUpdateMessage, refObjectName, id, count);
                break;
            case "OrganizationRef":
                var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                id = organizationRef.getId();

                count = classificationTypeDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} ClassificationType(s)", refObjectName, id, count);

                count = cmmsExpenseCenterDao.updateOrgRefs(organizationRef);
                logger.info(cmmsExpenseCenterUpdateMessage, refObjectName, id, count);

                count = customFieldDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} CustomField(s)", refObjectName, id, count);

                count = priorityGroupDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} PriorityGroup(s)", refObjectName, id, count);

                count = severityDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} Severity(ies)", refObjectName, id, count);

                count = workOrderTypeDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} WorkOrderType(s)", refObjectName, id, count);

                count = workOrderDao.updateOrgRefs(organizationRef);
                logger.info(workOrderUpdateMessage, refObjectName, id, count);

                count = workOrderBusinessEventHistoryDao.updateOrganizationRef(organizationRef);
                logger.info(BUSINESS_EVENT_HISTORY_UPDATE_MESSAGE, refObjectName, id, count);

                count = workOrderBusinessEventHistoryDao.updateExpenseFundingSourceRefsOwningOrg(organizationRef);
                logger.info(BUSINESS_EVENT_HISTORY_UPDATE_MESSAGE, refObjectName, id, count);

                count = workOrderBusinessEventHistoryDao.updateProjectFundingSourceRefsOwningOrg(organizationRef);
                logger.info(BUSINESS_EVENT_HISTORY_UPDATE_MESSAGE, refObjectName, id, count);

                count = cmmsErrorDao.updateManagedByOrganizationRef(organizationRef);
                logger.info("Updated {} {} in {} CmmsError documents(s)", refObjectName, id, count);

                break;
            case "SiteRef":
                var siteRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), SiteRef.class);
                id = siteRef.getId();

                count = cmmsErrorDao.updateSiteRefs(siteRef);
                logger.info(cmmsErrorUpdateMessage, refObjectName, id, count);

                count = workOrderDao.updateSiteRefs(siteRef);
                logger.info(workOrderUpdateMessage, refObjectName, id, count);
                break;
            default:
                logger.warn("no {} case found for switch to update Work Order data reference", refObjectName);
                break;
        }
    }
    
    public List<CmmsExpenseCenterRef> getAvailableCmmsExpenseCenterRefs(@NotNull String workOrderId, @NotNull String fiscalYear) {
    	WorkOrder workOrder = findById(workOrderId);
    	List<CmmsExpenseCenter> cmmsExpenseCenters = getCmmsExpenseCentersByOrganizationAndFiscalYear(workOrder.managedByOrganizationRef.id,  fiscalYear);
    	List<Assignment> assignments =	workOrder.assignments;
    	List<FundingNodeRef> expenseFundings = new ArrayList<>();
    	FundingNodeRef expenseFundNode = null;
    	if ( !ListUtil.isEmpty(assignments)) {
    		for (Assignment assignment : assignments ) {
    			if ( assignment.estimatedCosts != null ) {
					if (assignment.estimatedCosts.laborFunding != null
							&& (expenseFundNode = assignment.estimatedCosts.laborFunding.expenseFundingNodeRef) != null
							&& !expenseFundings.contains(expenseFundNode)) {
    					expenseFundings.add(expenseFundNode);
    				}
					
					if (assignment.estimatedCosts.materialFunding != null
							&& (expenseFundNode = assignment.estimatedCosts.materialFunding.expenseFundingNodeRef) != null
							&& !expenseFundings.contains(expenseFundNode)) {
    					expenseFundings.add(expenseFundNode);
    				}
					if (assignment.estimatedCosts.partsFunding != null
							&& (expenseFundNode = assignment.estimatedCosts.partsFunding.expenseFundingNodeRef) != null
							&& !expenseFundings.contains(expenseFundNode)) {
    					expenseFundings.add(expenseFundNode);
    				}
    			}
    		}
    		
    		if ( !ListUtil.isEmpty(expenseFundings)) {
    			cmmsExpenseCenters = cmmsExpenseCenters.stream().filter(item -> expenseFundings.contains(item.expenseFundingNodeRef)).collect(Collectors.toList());
    		}
    	}
    	
    	if (ListUtil.isEmpty(cmmsExpenseCenters) ) {
    		return new ArrayList<CmmsExpenseCenterRef>(0);
    	}
    	else {
    		return cmmsExpenseCenters.stream().map(CmmsExpenseCenter::getRef).collect(Collectors.toList());
    	}
    }
    
    
    public BusinessEventHistory saveFundUpdateBusinessEvent(String workOrderId, String eventType, WorkOrderBusinessEvent workOrderEvent) {
		WorkOrder workOrder = findById(workOrderId);
		if ( workOrder != null && workOrderEvent != null) {
			return businessEventProcessor.handleEvent(this, businessEventHistory -> {
				businessEventHistory.microservice = EMicroservice.WorkOrder;
				businessEventHistory.businessEventType = EBusinessEventType.fromName(eventType);
				businessEventHistory.documentId = workOrder.workOrderNumber;
				businessEventHistory.fiscalYear = workOrder.fundingFiscalYear.trim();
				businessEventHistory.managedByNodeRef = workOrder.managedByOrganizationRef;
	
				businessEventHistory.workOrderBusinessEvent = workOrderEvent;
				return businessEventHistory;
			});
		} else {
            logger.error("Failed to save fund update business event for WorkOrder {}", workOrderId);
			return null;
		}
	}

}
