package logicole.servers.workorder.dao;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.UpdateOneModel;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.WriteModel;
import com.mongodb.client.result.DeleteResult;
import logicole.common.crossservice.sync.EDataReferenceEventType;
import logicole.common.crossservice.util.PersistedEntityUtil;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.management.AssetGroupRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.asset.schedule.Schedule;
import logicole.common.datamodels.asset.schedule.ScheduleRef;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertyproject.RequirementRef;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProjectRef;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.system.TagRef;
import logicole.common.datamodels.workflow.WorkflowStep;
import logicole.common.datamodels.workflow.WorkflowStepDuration;
import logicole.common.datamodels.workorder.ActualCost;
import logicole.common.datamodels.workorder.Assignment;
import logicole.common.datamodels.workorder.Comment;
import logicole.common.datamodels.workorder.CostSummary;
import logicole.common.datamodels.workorder.EWorkflowActionName;
import logicole.common.datamodels.workorder.EWorkflowName;
import logicole.common.datamodels.workorder.EWorkflowStepName;
import logicole.common.datamodels.workorder.EnvironmentalImpactSummary;
import logicole.common.datamodels.workorder.ImpactReasonRef;
import logicole.common.datamodels.workorder.ImpactTypeRef;
import logicole.common.datamodels.workorder.LegacyWorkRequestStatusHistory;
import logicole.common.datamodels.workorder.MaximoEventHistory;
import logicole.common.datamodels.workorder.NonCatalogPart;
import logicole.common.datamodels.workorder.PartOption;
import logicole.common.datamodels.workorder.QualityEvent;
import logicole.common.datamodels.workorder.Standards;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderDashboardInfo;
import logicole.common.datamodels.workorder.WorkOrderRef;
import logicole.common.datamodels.workorder.WorkOrderSurvey;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.CalendarDaySpan;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.Document;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Dependent
public class WorkOrderDao extends BaseWorkOrderDao<WorkOrder> {

    @Inject
    private StringUtil stringUtil;
    @Inject
    private PersistedEntityUtil persistedEntityUtil;

    private static final String COLLECTION_NAME = "WorkOrder";
    private static final boolean ALLOW_DELETE = true;
    private static final String IS_DEFERRED = "isDeferred";
    private static final String DEFERRED_BY = "deferredBy";
    private static final String IS_SECTION_INSPECTION = "isSectionInspection";
    private static final String NON_CATALOG_PARTS = "nonCatalogParts";
    private static final String UNWIND = "{$unwind: '$nonCatalogParts'}";
    private static final String ASSIGNMENTS = "assignments";
    private static final String ASSIGNMENTS_ASSIGNMENT_ID = ASSIGNMENTS + ".assignmentId";
    private static final String ASSET_REF_ID = "assetRefs.id";
    private static final String SCHEDULE_REF_ID = "scheduleRef.id";
    private static final String WORKFLOW_STATE_CURRENT_POSITION = "workflowState.currentPosition";
    private static final String COMMENT_FOLLOWUP_DATE = "comments.followUpDate";
    private static final String MANGED_BY_ORGANIZATION_REF_ANCESTRY = "managedByOrganizationRef.ancestry";
    private static final String WORKFLOW_STATE_CURRENT_STEP_PREVIOUS_ACTION_NAME = "workflowState.currentStep.previousActionName";
    private static final String WORKFLOW_STATE_CURRENT_STEP_ENTRY_DATE = "workflowState.currentStep.stepEntryDate";
    private static final String WORKFLOW_STATE_WORKFLOW_DEFINITION_REF_NAME = "workflowState.workflowDefinitionRef.name";
    private static final String ASSIGNMENTS_ACTUAL_COST = "assignments.$.actualCosts";
    private static final String WORK_ORDER_NUMBER = "workOrderNumber";
    private static final String REQUEST_DATE = "requestDate";
    private static final String WORKFLOW_STATE_CURRENT_STEP_NAME = "workflowState.currentStep.name";
    private static final String WORKFLOW_STATE = "workflowState";
    private static final String SITE_REF = "siteRef";
    private static final String SITE_REF_ID = SITE_REF + ".id";
    private static final String FACILITY_REF = "facilityRef";
    private static final String FACILITY_REF_ID = FACILITY_REF + ".id";
    private static final String CUSTOM_FIELD_VALUES_PATH = "customFieldValues";
    private static final String CUSTOM_FIELD_VALUES_REF = CUSTOM_FIELD_VALUES_PATH + ".customFieldRef";
    private static final String CUSTOM_FIELD_VALUES_REF_ID = CUSTOM_FIELD_VALUES_REF + ".id";
    private static final String TAG_REFS_PATH = "tagRefList";
    private static final String PRIORITY_GROUP_REF_ID = "priorityGroupRef.id";
    private static final String CLASSIFICATION_TYPE_REF_ID = "classificationTypeRef.id";
    private static final String MANAGED_BY_REF_ID = "managedByOrganizationRef.id";
    private static final String MANAGED_BY_REF = "managedByOrganizationRef";
    private static final String IS_SURVEY_COMPLETED = "isSurveyCompleted";

    private static final String SPACE_REF_LIST = "spaceRefs";
    private static final String SPACE_REF_ELEMENT = SPACE_REF_LIST + ".$[element]";
    private static final String SPACE_REF_ID = SPACE_REF_LIST + ".id";

    private static final String NOMENCLATURE_REF_MANAGED_BY_NODE_REF =
            "assetRefs.$[element].nomenclatureRef.managedByNodeRef";
    private static final String NOMENCLATURE_REF_MANAGED_BY_NODE_REF_ID =
            "assetRefs.nomenclatureRef.managedByNodeRef.id";
    private static final String ELEMENT_NOMENCLATURE_REF_MANAGED_BY_NODE_REF_ID_FILTER =
            "element.nomenclatureRef.managedByNodeRef.id";

    private static final String ACTUAL_COSTS_LABOR_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG =
            "assignments.$[].actualCosts.$[].costSummary.laborFunding.expenseFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final String ACTUAL_COSTS_LABOR_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "assignments.actualCosts.costSummary.laborFunding.expenseFundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String ACTUAL_COSTS_LABOR_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG =
            "assignments.$[].actualCosts.$[].costSummary.laborFunding.projectFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final  String ACTUAL_COSTS_LABOR_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "assignments.actualCosts.costSummary.laborFunding.projectFundingNodeRef.fundingSourceRefs.owningOrg.id";

    private static final String ACTUAL_COSTS_MATERIAL_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG =
            "assignments.$[].actualCosts.$[].costSummary.materialFunding.expenseFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final String ACTUAL_COSTS_MATERIAL_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "assignments.actualCosts.costSummary.materialFunding.expenseFundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String ACTUAL_COSTS_MATERIAL_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG =
            "assignments.$[].actualCosts.$[].costSummary.materialFunding.projectFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final  String ACTUAL_COSTS_MATERIAL_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "assignments.actualCosts.costSummary.materialFunding.projectFundingNodeRef.fundingSourceRefs.owningOrg.id";

    private static final String ACTUAL_COSTS_PARTS_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG =
            "assignments.$[].actualCosts.$[].costSummary.partsFunding.expenseFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final String ACTUAL_COSTS_PARTS_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "assignments.actualCosts.costSummary.partsFunding.expenseFundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String ACTUAL_COSTS_PARTS_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG =
            "assignments.$[].actualCosts.$[].costSummary.partsFunding.projectFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final String ACTUAL_COSTS_PARTS_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "assignments.actualCosts.costSummary.partsFunding.projectFundingNodeRef.fundingSourceRefs.owningOrg.id";

    private static final String ESTIMATED_COSTS_LABOR_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG =
            "assignments.$[].estimatedCosts.laborFunding.expenseFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final String ESTIMATED_COSTS_LABOR_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "assignments.estimatedCosts.laborFunding.expenseFundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String ESTIMATED_COSTS_LABOR_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG =
            "assignments.$[].estimatedCosts.laborFunding.projectFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final  String ESTIMATED_COSTS_LABOR_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "assignments.estimatedCosts.laborFunding.projectFundingNodeRef.fundingSourceRefs.owningOrg.id";

    private static final String ESTIMATED_COSTS_MATERIAL_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG =
            "assignments.$[].estimatedCosts.materialFunding.expenseFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final String ESTIMATED_COSTS_MATERIAL_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "assignments.estimatedCosts.materialFunding.expenseFundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String ESTIMATED_COSTS_MATERIAL_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG =
            "assignments.$[].estimatedCosts.materialFunding.projectFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final  String ESTIMATED_COSTS_MATERIAL_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "assignments.estimatedCosts.materialFunding.projectFundingNodeRef.fundingSourceRefs.owningOrg.id";

    private static final String ESTIMATED_COSTS_PARTS_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG =
            "assignments.$[].estimatedCosts.partsFunding.expenseFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final String ESTIMATED_COSTS_PARTS_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "assignments.estimatedCosts.partsFunding.expenseFundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String ESTIMATED_COSTS_PARTS_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG =
            "assignments.$[].estimatedCosts.partsFunding.projectFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final String ESTIMATED_COSTS_PARTS_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "assignments.estimatedCosts.partsFunding.projectFundingNodeRef.fundingSourceRefs.owningOrg.id";

    private static final String ELEMENT_OWNING_ORG_ID_FILTER = "element.owningOrg.id";

    private static final String MAINTENANCE_PROCEDURE_REF_FREQUENCY_REF_MANAGED_BY_NODE_REF =
            "maintenanceProcedureRef.frequencyRef.managedByNodeRef";

    private static final String MAXIMO_EVENT_HISTORIES_CURRENT_USER_BT_REF_ORGANIZATION_REF =
            "maximoEventHistories.$[element].currentUserBtRef.organizationRef";
    private static final String MAXIMO_EVENT_HISTORIES_CURRENT_USER_BT_REF_ORGANIZATION_REF_ID =
            "maximoEventHistories.currentUserBtRef.organizationRef.id";
    private static final String ELEMENT_CURRENT_USER_BT_REF_ID_FILTER = "element.currentUserBtRef.organizationRef.id";

    private static final String MEDICAL_EQUIPMENT_WRAPPER_CUSTOMER_REF = "medicalEquipmentWrapper.customerRef";

    private static final String STANDARDS_REGULATORY_COMPLIANCE_CODE_REF =
            "standards.$[element].regulatoryComplianceCodeRef.managedByNodeRef";
    private static final String STANDARDS_REGULATORY_COMPLIANCE_CODE_REF_ID =
            "standards.regulatoryComplianceCodeRef.managedByNodeRef.id";
    private static final String ELEMENT_REGULATORY_COMPLIANCE_CODE_REF_ID_FILTER =
            "element.regulatoryComplianceCodeRef.managedByNodeRef.id";

    private static final String WORKFLOW_STATE_ORGANIZATION_REF = "workflowState.organizationRef";

    private static final String WORKFLOW_STATE_WORKFLOW_STEP_HISTORIES_CURRENT_USER_BT_REF_ORGANIZATION_REF =
            "workflowState.workflowStepHistories.$[element].currentUserBtRef.organizationRef";
    private static final String WORKFLOW_STATE_WORKFLOW_STEP_HISTORIES_CURRENT_USER_BT_REF_ORGANIZATION_REF_ID =
            "workflowState.workflowStepHistories.currentUserBtRef.organizationRef.id";

    private static final String ACTUAL_COSTS_ASSET_REF_NOMENCLATURE_REF_MANAGED_BY_NODE_REF =
            "assignments.$[].actualCosts.$[element].assetRef.nomenclatureRef.managedByNodeRef";
    private static final String ACTUAL_COSTS_ASSET_REF_NOMENCLATURE_REF_MANAGED_BY_NODE_REF_ID =
            "assignments.actualCosts.assetRef.nomenclatureRef.managedByNodeRef.id";
    private static final String ELEMENT_ASSET_REF_NOMENCLATURE_REF_MANAGED_BY_NODE_REF_ID_FILTER =
            "element.assetRef.nomenclatureRef.managedByNodeRef.id";

    public WorkOrderDao() {
        super(WorkOrder.class, COLLECTION_NAME, WorkOrderRef.class, ALLOW_DELETE);
    }

    @Override
    public WorkOrder findById(String id) {
        WorkOrder workOrder = super.findById(id);
        addCurrentStepDuration(workOrder);
        return workOrder;
    }

    @Override
    public List<WorkOrder> findByIds(List<String> ids) {
        List<WorkOrder> workOrders = super.findByIds(ids);
        workOrders.forEach(this::addCurrentStepDuration);
        return workOrders;
    }

    private void addCurrentStepDuration(WorkOrder workOrder) {
        if (workOrder != null &&
                workOrder.workflowState != null &&
                workOrder.workflowState.currentStep != null &&
                workOrder.workflowState.currentPosition != EWorkflowStepName.CLOSED.position) {
            WorkflowStep currentStep = workOrder.workflowState.currentStep;
            Date today = new Date();
            if (currentStep.stepEntryDate != null) {
                CalendarDaySpan calendarDaySpan = DateUtil.calculateCalendarDaysBetweenDates(currentStep.stepEntryDate, today);
                currentStep.workflowStepDuration = new WorkflowStepDuration();
                currentStep.workflowStepDuration.calendarDays = calendarDaySpan.days;
                currentStep.workflowStepDuration.calendarHours = calendarDaySpan.hours;
                currentStep.workflowStepDuration.calendarMinutes = calendarDaySpan.minutes;

                if (currentStep.stepEntryDate.compareTo(today) <= 0) {
                    currentStep.workflowStepDuration.businessDays = DateUtil.calculateBusinessDays(currentStep.stepEntryDate, today);
                } else if (workOrder.dmlssWorkRequestSerial != null) {
                    currentStep.workflowStepDuration.businessDays = 0;
                } else {
                    throw new ApplicationException("stepEntryDate cannot be later than today");
                }
            }
        }
    }

    public List<WorkOrder> getBySchedule(String scheduleId) {
        Query<WorkOrder> query = getQuery();
        query.field(SCHEDULE_REF_ID).equal(scheduleId);
        query.criteria("dmlssWorkRequestState").notEqual("CLOSED");
        return query.asList();
    }

    public DeleteResult deleteBySchedule(String scheduleId) {
        Query<WorkOrder> query = getQuery();
        query.field(SCHEDULE_REF_ID).equal(scheduleId);
        query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).equal(EWorkflowStepName.SCHEDULED.displayText);
        return deleteMany(query.getFilter());
    }

    public WorkOrder addNote(String id, Note note) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        note.noteId = stringUtil.getUUID();
        updateOperations.push("notes", note);

        return findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder saveNote(String id, Note note) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        query.field("notes.noteId").equal(note.noteId);
        updateOperations.set("notes.$", note);

        return findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder removeNote(String id, Note note) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.pull("notes", note);

        return findOneAndUpdate(query, updateOperations);
    }

    public boolean checkIfCustomFieldValuesExist(@NotNull String customFieldId) {
        List<WorkOrder> recordsWithCustomFieldValues = getWorkOrdersByCustomFieldId(customFieldId);
        return !(recordsWithCustomFieldValues == null || recordsWithCustomFieldValues.isEmpty());
    }

    public List<WorkOrder> getWorkOrdersByCustomFieldId(String customFieldId) {
        Query<WorkOrder> query = getQuery();
        query.field(CUSTOM_FIELD_VALUES_REF_ID).equal(customFieldId);
        return query.asList();
    }

    public List<WorkOrder> findBySiteDodaacAndDmlssWorkRequestSerial(String siteDodaac, Integer dmlssWorkRequestSerial) {
        Query<WorkOrder> query = getQuery();
        query.field("facilityRef.siteDodaac").equal(siteDodaac);
        query.field("dmlssWorkRequestSerial").equal(dmlssWorkRequestSerial);
        return query.asList();
    }

    public WorkOrder saveCustomFieldValues(String id, List<CustomFieldValue> customFieldValues) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.set(CUSTOM_FIELD_VALUES_PATH, customFieldValues);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder saveCustomFieldRefList(String workOrderId, List<CustomFieldValue> customFieldValues) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.set(CUSTOM_FIELD_VALUES_PATH, customFieldValues);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder saveWorkOrderTags(String id, List<TagRef> tagRefList) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.set(TAG_REFS_PATH, tagRefList);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public List<Assignment> getAssignmentsForWorkOrder(String id) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(id));
        return query.get().assignments;
    }

    public int updateWorkOrderIsDeferred(String id, boolean isDeferred, String fullName) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.set(IS_DEFERRED, isDeferred);
        if (isDeferred) {
            updateOperations.set(DEFERRED_BY, fullName);
        } else {
            updateOperations.unset(DEFERRED_BY);
        }

        return update(query, updateOperations);
    }

    public WorkOrder updateEstimatedCosts(String workOrderId, CostSummary costSummary) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.set("estimatedCostSummary", costSummary);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public boolean checkIfAssignmentExistsOnWorkOrder(String workOrderId, Assignment assignment) {
        boolean assignmentExists = false;

        Date beginningOfAssignedDate = DateUtil.startOfDay(assignment.assignedDate);
        Date endOfAssignedDate = DateUtil.endOfDay(assignment.assignedDate);

        // elemMatch() ensures all given Filters match on 1 element in array
        List<WorkOrder> matchingAssignmentOnWorkOrder =
                find(Filters.and(
                        Filters.eq("_id", new ObjectId(workOrderId)),
                        Filters.elemMatch(ASSIGNMENTS,
                                Filters.and(
                                        Filters.eq("skillRef.name", assignment.skillRef.name),
                                        Filters.eq("businessContactRef.name", assignment.businessContactRef.name),
                                        Filters.eq("personnel.personnelId", assignment.personnel.personnelId),
                                        Filters.eq("personnel.contact.contactId", assignment.personnel.contact.contactId),
                                        Filters.gte("assignedDate", beginningOfAssignedDate),
                                        Filters.lte("assignedDate", endOfAssignedDate)
                                ))))
                        .into(new ArrayList<>());

        if (!matchingAssignmentOnWorkOrder.isEmpty()) {
            assignmentExists = true;
        }
        return assignmentExists;
    }

    public WorkOrder addAssignment(String workOrderId, Assignment assignment) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        assignment.assignmentId = stringUtil.getUUID();
        updateOperations.push(ASSIGNMENTS, assignment);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder saveAssignment(String workOrderId, Assignment assignment) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        query.field(ASSIGNMENTS_ASSIGNMENT_ID).equal(assignment.assignmentId);
        updateOperations.set("assignments.$", assignment);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder saveAssignmentEstimate(String workOrderId, Assignment assignment) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));
        query.field(ASSIGNMENTS_ASSIGNMENT_ID).equal(assignment.assignmentId);

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.set("assignments.$.estimatedLaborCosts", assignment.estimatedLaborCosts);
        updateOperations.set("assignments.$.estimatedCosts", assignment.estimatedCosts);
        updateOperations.set("assignments.$.isEstimatedLaborCostOverride", assignment.isEstimatedLaborCostOverride);
        updateOperations.set("assignments.$.personnel", assignment.personnel);

        return findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder removeAssignment(String workOrderId, Assignment assignment) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.pull(ASSIGNMENTS, assignment);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public List<WorkOrder> getScheduledWorkOrdersByBusinessContact(String businessContactId) {
        Query<WorkOrder> query = getQuery();
        query.field("assignments.businessContactRef.id").equal(businessContactId);
        query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).equal(EWorkflowStepName.SCHEDULED.displayText);
        return query.asList();
    }

    public List<Standards> getStandardsForWorkOrder(String workOrderId) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));
        return query.get().standards;
    }

    public WorkOrder addStandard(String workOrderId, Standards standards) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        standards.standardId = stringUtil.getUUID();
        updateOperations.push("standards", standards);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder saveStandard(String workOrderId, Standards standards) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        query.field("standards.standardId").equal(standards.standardId);
        updateOperations.set("standards.$", standards);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder removeStandard(String workOrderId, Standards standards) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.pull("standards", standards);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public int updateSectionInspectionForWorkOrders(List<String> ids, boolean isSectionInspection) {
        Query<WorkOrder> query = getQuery();
        List<ObjectId> objIds = persistedEntityUtil.getObjectIdsFromStrings(ids);
        query.field("_id").in(objIds);

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.set(IS_SECTION_INSPECTION, isSectionInspection);

        return update(query, updateOperations);
    }

    public List<WorkOrder> getScheduledWithExclusion(String id) {
        Query<WorkOrder> query = getQuery();
        query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).equal(EWorkflowStepName.SCHEDULED.displayText);
        query.field("_id").notEqual(new ObjectId(id));
        return query.asList();
    }

    public List<WorkOrder> getWorkOrdersByRoomId(String roomId, String managedByNodeId) {
        Query<WorkOrder> query = getQuery();
        query.filter("spaceRefs.id", roomId);
        query.criteria("dmlssWorkRequestState").notEqual("CLOSED");
        query.criteria(WORKFLOW_STATE_CURRENT_STEP_NAME).exists();
        query.criteria(WORKFLOW_STATE_CURRENT_STEP_NAME).hasNoneOf(Arrays.asList(EWorkflowStepName.SCHEDULED.displayText, EWorkflowStepName.CLOSED.displayText, "", null));
        if (!OrganizationConstants.isRootOrDevUser(managedByNodeId)) {
            query.field(MANGED_BY_ORGANIZATION_REF_ANCESTRY).contains(managedByNodeId);
        }
        return query.asList();
    }

    public long countWorkOrdersInSpace(String spaceId, String spaceIdentifier, String managedByNodeId) {
        Query<WorkOrder> query = getQuery();
        includeDomainQueryFilter(query, EMaintenanceDomain.REAL_PROPERTY);
        query.filter("spaceRefs.id", spaceId);
        query.filter("spaceRefs.identifier", spaceIdentifier);
        query.criteria("dmlssWorkRequestState").notEqual("CLOSED");
        query.criteria(WORKFLOW_STATE_CURRENT_STEP_NAME).exists();
        query.criteria(WORKFLOW_STATE_CURRENT_STEP_NAME).hasNoneOf(Arrays.asList(EWorkflowStepName.SCHEDULED.displayText, EWorkflowStepName.CLOSED.displayText, "", null));
        if (!OrganizationConstants.isRootOrDevUser(managedByNodeId)) {
            query.field(MANGED_BY_ORGANIZATION_REF_ANCESTRY).contains(managedByNodeId);
        }
        return query.count();
    }

    public List<WorkOrder> getWorkOrdersByFacilityIds(List<String> facilityIds) {
        Query<WorkOrder> query = getQuery();
        List<Integer> positionInclusions = new ArrayList<>(Arrays.asList(EWorkflowStepName.REVIEW.position, EWorkflowStepName.IN_PROGRESS.position));
        includeDomainQueryFilter(query, EMaintenanceDomain.REAL_PROPERTY);
        query.field(FACILITY_REF_ID).in(facilityIds);
        query.field(WORKFLOW_STATE_CURRENT_POSITION).in(positionInclusions);
        query.criteria("dmlssWorkRequestState").notEqual("CLOSED");
        return query.asList();
    }

    public WorkOrder updateEnvironmentalImpacts(String workOrderId,
                                                EnvironmentalImpactSummary environmentalImpactSummary) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.set("environmentalImpactSummary", environmentalImpactSummary);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public int deleteImpactReasonRef(ImpactReasonRef impactReasonRef) {
        return this.updateImpactReasonRef(impactReasonRef, EDataReferenceEventType.DELETE);
    }

    public int updateImpactReasonRef(ImpactReasonRef impactReasonRef) {
        return this.updateImpactReasonRef(impactReasonRef, EDataReferenceEventType.UPDATE);
    }

    private int updateImpactReasonRef(ImpactReasonRef impactReasonRef,
                                      EDataReferenceEventType dataReferenceEventType) {
        Query<WorkOrder> query = getQuery();
        query.field("impacts.reasonRef.id").equal(impactReasonRef.getId());

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        if (EDataReferenceEventType.DELETE.equals(dataReferenceEventType)) {
            updateOperations.set("impacts.$[filter].reasonRef", null);
        } else {
            updateOperations.set("impacts.$[filter].reasonRef", impactReasonRef);
        }

        UpdateOptions updateOptions = new UpdateOptions();
        updateOptions.arrayFilters(
                Collections.singletonList(Filters.eq("filter.reasonRef.id", impactReasonRef.getId())));

        return this.update(query, updateOperations, updateOptions);
    }

    public int deleteImpactTypeRef(ImpactTypeRef impactTypeRef) {
        return this.updateImpactTypeRef(impactTypeRef, EDataReferenceEventType.DELETE);
    }

    public int updateImpactTypeRef(ImpactTypeRef impactTypeRef) {
        return this.updateImpactTypeRef(impactTypeRef, EDataReferenceEventType.UPDATE);
    }

    private int updateImpactTypeRef(ImpactTypeRef impactTypeRef,
                                    EDataReferenceEventType dataReferenceEventType) {
        Query<WorkOrder> query = getQuery();
        query.field("impacts.typeRef.id").equal(impactTypeRef.getId());
        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        if (EDataReferenceEventType.DELETE.equals(dataReferenceEventType)) {
            updateOperations.set("impacts.$[filter].typeRef", null);
        } else {
            updateOperations.set("impacts.$[filter].typeRef", impactTypeRef);
        }
        UpdateOptions updateOptions = new UpdateOptions();
        updateOptions.arrayFilters(
                Collections.singletonList(Filters.eq("filter.typeRef.id", impactTypeRef.getId())));
        return this.update(query, updateOperations, updateOptions);
    }

    public long getCountByPriorityGroupAndScope(String priorityGroupId, List<String> orgIds, List<String> workflowDefinitionNames, List<Integer> excludePositions) {
        Query<WorkOrder> query = getQuery();
        query.field(PRIORITY_GROUP_REF_ID).equal(priorityGroupId);
        query.field(MANAGED_BY_REF_ID).in(orgIds);
        query.field(WORKFLOW_STATE_WORKFLOW_DEFINITION_REF_NAME).hasAnyOf(workflowDefinitionNames);
        query.field(WORKFLOW_STATE_CURRENT_POSITION).hasNoneOf(excludePositions);
        return query.count();
    }

    public long getCountByClassificationTypeAndScope(String classificationTypeId,
                                                     List<String> orgIds,
                                                     List<String> workflowDefinitionNames,
                                                     List<Integer> excludePositions) {
        Query<WorkOrder> query = getQuery();
        query.field(CLASSIFICATION_TYPE_REF_ID).equal(classificationTypeId);
        query.field(MANAGED_BY_REF_ID).in(orgIds);
        query.field(WORKFLOW_STATE_WORKFLOW_DEFINITION_REF_NAME).hasAnyOf(workflowDefinitionNames);
        query.field(WORKFLOW_STATE_CURRENT_POSITION).hasNoneOf(excludePositions);
        return query.count();
    }

    public WorkOrder addComment(String id, Comment comment) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        comment.id = stringUtil.getUUID();
        updateOperations.push("comments", comment);

        return findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder removeComment(String id, Comment comment) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.pull("comments", comment);

        return findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder saveComment(String id, Comment comment) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        query.field("comments.id").equal(comment.id);
        updateOperations.set("comments.$.followUpDate", comment.followUpDate);
        updateOperations.set("comments.$.text", comment.text);

        return findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder addNonCatalogPart(String id, NonCatalogPart nonCatalogPart) {
        if (nonCatalogPart.id == null) {
            nonCatalogPart.id = stringUtil.getUUID();
        }
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.push(NON_CATALOG_PARTS, nonCatalogPart);

        return findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder updateNonCatalogPart(String id, NonCatalogPart nonCatalogPart) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(id));
        query.field("nonCatalogParts.id").equal(nonCatalogPart.id);

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.set("nonCatalogParts.$", nonCatalogPart);

        return findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder removeNonCatalogPart(String id, NonCatalogPart nonCatalogPart) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.pull(NON_CATALOG_PARTS, nonCatalogPart);

        return findOneAndUpdate(query, updateOperations);
    }

    public String findDupeNonCatalogPart(String workOrderId, NonCatalogPart nonCatalogPart) {
        String retVal = null;
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));
        query.project("_id", true);
        query.project(NON_CATALOG_PARTS, true);
        WorkOrder workOrder = query.get();

        if (workOrder != null && workOrder.nonCatalogParts != null && !workOrder.nonCatalogParts
                .isEmpty()) {
            for (NonCatalogPart ncp : workOrder.nonCatalogParts) {
                if (StringUtil.safeEqualsIgnoreCase(ncp.id, nonCatalogPart.id)) {
                    // that's the one that was passed in...ignore
                } else {
                    if (StringUtil
                            .safeEqualsIgnoreCase(ncp.partDescription, nonCatalogPart.partDescription)
                            &&
                            ncp.providedBy.equals(nonCatalogPart.providedBy) &&
                            StringUtil.safeEqualsIgnoreCase(ncp.source, nonCatalogPart.source) &&
                            ncp.unitCost.safeEquals(nonCatalogPart.unitCost)) {
                        retVal = ncp.id;
                        break;
                    }
                }
            }
        }
        return retVal;
    }

    public List<NonCatalogPart> getNonCatalogParts() {
        // Grab the distinct nonCatalogParts from existing WorkOrders
        List<NonCatalogPart> ncpList = new ArrayList<>();

        Document unwind = Document.parse(UNWIND);
        Document group = Document.parse("{$group: {_id: {nonCatalogParts: '$nonCatalogParts'}}}");
        Document sort = Document.parse("{$sort: {'_id.nonCatalogParts.partNumber': 1}}");
        List<Document> pipeline = Arrays.asList(unwind, group, sort);

        aggregate(pipeline, Document.class).allowDiskUse(Boolean.TRUE).into(new ArrayList<>())
                .forEach(aggregationDoc -> {
                    Document ncpDoc = aggregationDoc.get("_id", Document.class)
                            .get(NON_CATALOG_PARTS, Document.class);
                    String ncpId = ncpDoc.get("id", String.class);
                    String partNumber = ncpDoc.get("partNumber", String.class);
                    String partDescription = ncpDoc.get("partDescription", String.class);
                    String source = ncpDoc.get("source", String.class);

                    NonCatalogPart.EProvidedBy providedBy = null;
                    try {
                        providedBy = NonCatalogPart.EProvidedBy
                                .valueOf(ncpDoc.get("providedBy", String.class));
                    } catch (Exception e) {
                        logger.info("Unable to deserialize providedBy for nonCatalogPart {}: {}", ncpId,
                                e.getMessage());
                    }

                    MonetaryValue unitCost = null;
                    try {
                        unitCost = new MonetaryValue(ncpDoc.get("unitCost", String.class));
                    } catch (Exception e) {
                        logger.info("Unable to deserialize unitCost for nonCatalogPart {}: {}", ncpId,
                                e.getMessage());
                    }

                    BigDecimal quantityUsed = null;
                    try {
                        quantityUsed = new BigDecimal(ncpDoc.get("quantityUsed", String.class));
                    } catch (Exception e) {
                        logger
                                .info("Unable to deserialize quantityUsed for nonCatalogPart {}: {}", ncpId,
                                        e.getMessage());
                    }

                    ncpList.add(
                            new NonCatalogPart(ncpId, partNumber, partDescription, providedBy, source,
                                    unitCost, quantityUsed));
                });
        return ncpList;
    }

    public List<String> findSourceOptions() {
        List<String> sourceOptionsList = new ArrayList<>();
        // Using aggregation instead of "distinctWhereExists" in order to perform sorting in the DB
        Document unwind = Document.parse(UNWIND);
        Document group = Document.parse(
                "{$group: {" +
                        "_id: { " +
                        "source: '$nonCatalogParts.source'" +
                        "} " +
                        "} " +
                        "} ");
        Document sort = Document.parse("{$sort: {_id: 1}}");
        List<Document> pipeline = Arrays.asList(unwind, group, sort);

        aggregate(pipeline, Document.class).allowDiskUse(Boolean.TRUE).into(new ArrayList<>())
                .forEach(aggregationDoc -> {
                    Document sourceDoc = aggregationDoc.get("_id", Document.class);
                    sourceOptionsList.add(sourceDoc.get("source", String.class));
                });
        return sourceOptionsList;
    }

    public List<PartOption> findPartOptions() {
        List<PartOption> partOptionsList = new ArrayList<>();
        Document unwind = Document.parse(UNWIND);
        Document group = Document.parse(
                "{$group: {" +
                        "_id: { " +
                        "partNumber: '$nonCatalogParts.partNumber', " +
                        "partDescription: '$nonCatalogParts.partDescription'" +
                        "} " +
                        "} " +
                        "} ");
        Document sort = Document.parse("{$sort: {_id: 1}}");
        List<Document> pipeline = Arrays.asList(unwind, group, sort);

        aggregate(pipeline, Document.class).allowDiskUse(Boolean.TRUE).into(new ArrayList<>())
                .forEach(aggregationDoc -> {
                    Document partOptionDoc = aggregationDoc.get("_id", Document.class);
                    partOptionsList.add(new PartOption(
                            partOptionDoc.get("partNumber", String.class),
                            partOptionDoc.get("partDescription", String.class)));
                });
        return partOptionsList;
    }


    public WorkOrder addActualCost(String workOrderId, String assignmentId, ActualCost actualCost) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));
        query.field(ASSIGNMENTS_ASSIGNMENT_ID).equal(assignmentId);

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        actualCost.actualCostId = stringUtil.getUUID();
        updateOperations.push(ASSIGNMENTS_ACTUAL_COST, actualCost);

        return findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder replaceActualCost(String workOrderId, String assignmentId, List<ActualCost> actualCostList) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));
        query.field(ASSIGNMENTS_ASSIGNMENT_ID).equal(assignmentId);

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.set("assignments.$[assignment].actualCosts", actualCostList);

        FindOneAndUpdateOptions updateOptions = new FindOneAndUpdateOptions();
        updateOptions.arrayFilters(
                Collections.singletonList(Filters.eq("assignment.assignmentId", assignmentId)));
        return findOneAndUpdate(query, updateOperations, updateOptions.returnDocument(ReturnDocument.AFTER));
    }

    public WorkOrder updateActualCost(String workOrderId, ActualCost actualCost) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.set("assignments.$[].actualCosts.$[cost]", actualCost);

        FindOneAndUpdateOptions updateOptions = new FindOneAndUpdateOptions();
        updateOptions.arrayFilters(
                Collections.singletonList(Filters.eq("cost.actualCostId", actualCost.actualCostId)));

        return findOneAndUpdate(query, updateOperations, updateOptions.returnDocument(ReturnDocument.AFTER));
    }

    public WorkOrder deleteActualCost(String assignmentId, ActualCost actualCost) {
        Query<WorkOrder> query = getQuery();
        query.field(ASSIGNMENTS_ASSIGNMENT_ID).equal(assignmentId);

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.pull(ASSIGNMENTS_ACTUAL_COST, actualCost);

        return findOneAndUpdate(query, updateOperations);
    }


    public ActualCost getActualCost(String workOrderId, String actualCostId) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));
        query.field("assignments.actualCosts.actualCostId").equal(actualCostId);
        query.project("assignments.actualCosts", true);
        List<Assignment> assignments = query.get().assignments;
        Optional<ActualCost> actualCostOptional = List.copyOf(assignments).stream()
                .flatMap(assignment -> assignment.actualCosts.stream())
                .filter(Objects::nonNull)
                .filter(actualCost -> Objects.equals(actualCost.actualCostId, actualCostId))
                .findFirst();

        return actualCostOptional.orElseThrow(() -> new ApplicationException("Actual Cost not found"));
    }

    public Optional<ActualCost> getActualCostByAssetId(String workOrderId, String assetId) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));
        query.field("assignments.actualCosts.assetRef.id").equal(assetId);
        query.project("assignments.actualCosts", true);
        WorkOrder workOrder = query.get();
        if (workOrder != null) {
            List<Assignment> assignments = workOrder.assignments;
            return List.copyOf(assignments).stream()
                    .flatMap(assignment -> assignment.actualCosts.stream())
                    .filter(Objects::nonNull)
                    .filter(actualCost -> Objects.equals(actualCost.assetRef.getId(), assetId))
                    .findFirst();
        } else {
            return Optional.empty();
        }
    }

    public WorkOrder prorateCostAndHours(String workOrderId, String assignmentId, ActualCost actualCost, List<ActualCost> proratedCosts) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));
        query.field(ASSIGNMENTS_ASSIGNMENT_ID).equal(assignmentId);
        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.pull(ASSIGNMENTS_ACTUAL_COST, actualCost);
        update(query, updateOperations);

        query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));
        query.field(ASSIGNMENTS_ASSIGNMENT_ID).equal(assignmentId);
        updateOperations = getDatabaseOperation();
        updateOperations.pushMany(ASSIGNMENTS_ACTUAL_COST, proratedCosts);
        return findOneAndUpdate(query, updateOperations);
    }

    public List<WorkOrder> findByAssetId(String assetId, Boolean includeScheduled,
                                         Boolean includeUnscheduled) {
        // if both params are false, throw exception
        if (Boolean.FALSE.equals(includeScheduled) && Boolean.FALSE.equals(includeUnscheduled)) {
            throw new ApplicationException(
                    "Must specify 'true' for at least one option (includeScheduled and/or includeUnscheduled)");
        }

        Query<WorkOrder> query = getQueryForType();
        query.field(ASSET_REF_ID).equal(assetId);

        if (!(includeScheduled && includeUnscheduled)) { // if both true then above criteria works
            query.field("isScheduled").equal(Boolean.TRUE.equals(includeScheduled));
        }

        return query.asList();
    }

    public List<WorkOrder> findByAssetIds(List<String> assetIds) {
        Query<WorkOrder> query = getQuery();
        query.field(ASSET_REF_ID).in(assetIds);
        return query.asList();
    }

    public int deleteAssetRef(AssetRef assetRef) {
        return this.updateAssetRef(assetRef, EDataReferenceEventType.DELETE);
    }

    public int updateAssetRef(AssetRef assetRef) {
        return this.updateAssetRef(assetRef, EDataReferenceEventType.UPDATE);
    }

    private int updateAssetRef(AssetRef assetRef, EDataReferenceEventType dataReferenceEventType) {
        Query<WorkOrder> query = getQuery();
        query.field(ASSET_REF_ID).equal(assetRef.id);
        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        if (EDataReferenceEventType.DELETE.equals(dataReferenceEventType)) {
            updateOperations.set("assetRefs.$", null);
        } else {
            updateOperations.set("assetRefs.$", assetRef);
        }
        return update(query, updateOperations);
    }

    public int deleteScheduleRef(ScheduleRef scheduleRef) {
        return this.updateScheduleRef(scheduleRef, EDataReferenceEventType.DELETE);
    }

    public int updateScheduleRef(ScheduleRef scheduleRef) {
        return this.updateScheduleRef(scheduleRef, EDataReferenceEventType.UPDATE);
    }

    private int updateScheduleRef(ScheduleRef scheduleRef, EDataReferenceEventType dataReferenceEventType) {
        Query<WorkOrder> query = getQuery();
        query.field(SCHEDULE_REF_ID).equal(scheduleRef.id);
        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        if (EDataReferenceEventType.DELETE.equals(dataReferenceEventType)) {
            updateOperations.set("scheduleRefs.$", null);
        } else {
            updateOperations.set("scheduleRefs.$", scheduleRef);
        }
        return update(query, updateOperations);
    }

    public int updateAssetGroupRef(AssetGroupRef assetGroupRef) {
        Query<WorkOrder> query = getQuery();
        query.field("assetGroupRef.id").equal(assetGroupRef.id);

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.set("assetGroupRef", assetGroupRef);

        return update(query, updateOperations);
    }

    public List<WorkOrder> getHigherPriorityWorkOrders(Schedule schedule) {
        Query<WorkOrder> query = getQuery();
        query.field("maintenanceProcedureRef.frequencyRef.rollupPriority").lessThan(schedule.maintenanceProcedureRef.frequencyRef.rollupPriority);
        query.field(ASSET_REF_ID).in(schedule.assetRefs.stream().map(ReferenceObject::getId).collect(Collectors.toList()));
        return query.asList();
    }

    public List<WorkOrder> getLowerPriorityWorkOrders(Schedule schedule) {
        Query<WorkOrder> query = getQuery();
        query.field("maintenanceProcedureRef.frequencyRef.rollupPriority").greaterThan(schedule.maintenanceProcedureRef.frequencyRef.rollupPriority);
        query.field(ASSET_REF_ID).in(schedule.assetRefs.stream().map(ReferenceObject::getId).collect(Collectors.toList()));
        return query.asList();
    }

    public List<WorkOrder> getRelatedWorkOrders(Schedule schedule) {
        Query<WorkOrder> query = getQuery();
        query.field(ASSET_REF_ID).in(schedule.assetRefs.stream().map(ReferenceObject::getId).collect(Collectors.toList()));
        return query.asList();
    }

    public WorkOrderDashboardInfo getWorkOrderDashboardInfo(WorkOrderDashboardInfo workOrderDashboardInfo, String orgId) {
        Document match = Document.parse("{$match: {'_metaData.isDeleted': {$in: [false, null]}, 'managedByOrganizationRef.ancestry': /" + orgId + "/, workOrderDomain: '" + EMaintenanceDomain.REAL_PROPERTY + "'}}");
        Document project1 = Document.parse("{$project: {isRolledUp: 1, 'workflowState.currentStep': 1, 'workflowState.workflowDefinitionRef': 1, 'comments': 1, estimatedStartDate: 1, requestDate: 1, isServiceRequest: 1, workOrderDomain: 1}}");

        Instant instantActiveOldWorkOrdersDays = Instant.now().minus(Duration.ofDays(workOrderDashboardInfo.activeOldWorkOrdersDays));
        Instant instantAwaitingPartsDays = Instant.now().minus(Duration.ofDays(workOrderDashboardInfo.awaitingPartsDays));
        Instant instant30DaysAgo = Instant.now().minus(Duration.ofDays(30));
        Instant instant02DaysAgo = Instant.now().minus(Duration.ofDays(2));

        String count = "{$count: 'count'}";
        String workLoadForNextMonth = "workLoadForNextMonth: [{$match: {isRolledUp: {$in: [false, null]}, 'workflowState.currentStep.name': '" + EWorkflowStepName.SCHEDULED.displayText + "', '$expr': {$and: [{ '$eq': [{ '$month': '$estimatedStartDate' }, {'$month': { date: new Date() }}] }, { '$eq': [{ '$year': '$estimatedStartDate' }, {'$year': { date: new Date() }}] }]}}}, " + count + "]";
        String workOrdersRequiringRework = "workOrdersRequiringRework: [{$match: {'workflowState.currentStep.previousActionName': '" + EWorkflowActionName.REWORK.displayText + "', 'workflowState.currentStep.name': {$ne: '" + EWorkflowStepName.SCHEDULED.displayText + "'}}}, " + count + "]";
        String activeOldWorkOrdersSize = "activeOldWorkOrdersSize: [{$match: {'workflowState.currentStep.name': {$nin: ['" + EWorkflowStepName.SCHEDULED.displayText + "', '" + EWorkflowStepName.CLOSED.displayText + "', '" + EWorkflowStepName.SUBMITTED.displayText + "']}, 'workflowState.workflowDefinitionRef.name': {$in: ['" + EWorkflowName.STANDARD_WORK_ORDER.displayText + "','" + EWorkflowName.STANDARD_SERVICE_REQUEST.displayText + "']}, 'requestDate': {$lte: ISODate('" + instantActiveOldWorkOrdersDays + "')}}}, " + count + "]";
        String workOrdersInFinalAcceptance = "workOrdersInFinalAcceptance: [{$match: {'workflowState.currentStep.name': '" + EWorkflowStepName.FINAL_ACCEPTANCE.displayText + "'}}, " + count + "]";
        String workOrdersInQualityControl = "workOrdersInQualityControl: [{$match: {'workflowState.currentStep.name': '" + EWorkflowStepName.QUALITY_CONTROL.displayText + "'}}, " + count + "]";
        String workOrdersInQualityAssurance = "workOrdersInQualityAssurance: [{$match: {'workflowState.currentStep.name': '" + EWorkflowStepName.QUALITY_ASSURANCE.displayText + "'}}, " + count + "]";
        String workOrdersMarkedForFollowup = "workOrdersMarkedForFollowup: [{$match: {'workflowState.currentStep.name': {$ne: '" + EWorkflowStepName.CLOSED.displayText + "'}, 'workflowState.workflowDefinitionRef.name': {$in: ['" + EWorkflowName.STANDARD_WORK_ORDER.displayText + "','" + EWorkflowName.STANDARD_SERVICE_REQUEST.displayText + "']}, 'comments.followUpDate': {$gte: ISODate('" + instant30DaysAgo + "'), $lte: ISODate('" + instant02DaysAgo + "')}}}, " + count + "]";
        String workOrdersAwaitingParts = "workOrdersAwaitingParts: [{$match: {'workflowState.currentStep.previousActionName': '" + EWorkflowActionName.AWAITING_PARTS.displayText + "', 'workflowState.workflowDefinitionRef.name': {$in: ['" + EWorkflowName.STANDARD_WORK_ORDER.displayText + "','" + EWorkflowName.STANDARD_SERVICE_REQUEST.displayText + "']}, 'workflowState.currentStep.stepEntryDate': {$lte: ISODate('" + instantAwaitingPartsDays + "')}}}, " + count + "]";
        String serviceRequestCancellationsSize = "serviceRequestCancellationsSize: [{$match: {'workflowState.currentStep.previousActionName': '" + EWorkflowActionName.REQUEST_CANCEL.displayText + "', 'isServiceRequest': true}}, " + count + "]";
        String serviceRequestSubmittedSize = "serviceRequestSubmittedSize: [{$match: {'workflowState.currentStep.name': '" + EWorkflowStepName.SUBMITTED.displayText + "', 'isServiceRequest': true}}, " + count + "]";
        
        Document facet = Document.parse("{$facet: {" + workLoadForNextMonth + ", " + workOrdersRequiringRework + ", " + activeOldWorkOrdersSize + ", " + workOrdersInFinalAcceptance + ", " + workOrdersInQualityControl + ", " + workOrdersAwaitingParts + ", " + workOrdersMarkedForFollowup + ", " + workOrdersInQualityAssurance + ", " + serviceRequestCancellationsSize + ", " + serviceRequestSubmittedSize + "}}");

        Document project2 = Document.parse("{$project: {" +
                "    'workLoadForNextMonth': { '$arrayElemAt': ['$workLoadForNextMonth.count', 0] }," +
                "    'workOrdersRequiringRework': { '$arrayElemAt': ['$workOrdersRequiringRework.count', 0] }," +
                "    'activeOldWorkOrdersSize': { '$arrayElemAt': ['$activeOldWorkOrdersSize.count', 0] }," +
                "    'workOrdersInFinalAcceptance': { '$arrayElemAt': ['$workOrdersInFinalAcceptance.count', 0] }," +
                "    'workOrdersInQualityControl': { '$arrayElemAt': ['$workOrdersInQualityControl.count', 0] }," +
                "    'workOrdersInQualityAssurance': { '$arrayElemAt': ['$workOrdersInQualityAssurance.count', 0] }," +
                "    'workOrdersMarkedForFollowup': { '$arrayElemAt': ['$workOrdersMarkedForFollowup.count', 0] }," +
                "    'workOrdersAwaitingParts': { '$arrayElemAt': ['$workOrdersAwaitingParts.count', 0] }," +
                "    'serviceRequestCancellationsSize': { '$arrayElemAt': ['$serviceRequestCancellationsSize.count', 0] }," +
                "    'serviceRequestSubmittedSize': { '$arrayElemAt': ['$serviceRequestSubmittedSize.count', 0] }" +
                "  }}");

        List<Document> pipeline = Arrays.asList(match, project1, facet, project2);

        List<WorkOrderDashboardInfo> resultList = aggregate(pipeline, WorkOrderDashboardInfo.class).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());

        if (!resultList.isEmpty()) {
            WorkOrderDashboardInfo result = resultList.get(0);
            workOrderDashboardInfo.workLoadForNextMonth = result.workLoadForNextMonth;
            workOrderDashboardInfo.workOrdersRequiringRework = result.workOrdersRequiringRework;
            workOrderDashboardInfo.activeOldWorkOrdersSize = result.activeOldWorkOrdersSize;
            workOrderDashboardInfo.workOrdersInFinalAcceptance = result.workOrdersInFinalAcceptance;
            workOrderDashboardInfo.workOrdersInQualityControl = result.workOrdersInQualityControl;
            workOrderDashboardInfo.workOrdersInQualityAssurance = result.workOrdersInQualityAssurance;
            workOrderDashboardInfo.workOrdersMarkedForFollowup = result.workOrdersMarkedForFollowup;
            workOrderDashboardInfo.workOrdersAwaitingParts = result.workOrdersAwaitingParts;
            workOrderDashboardInfo.serviceRequestCancellationsSize = result.serviceRequestCancellationsSize;
            workOrderDashboardInfo.serviceRequestSubmittedSize = result.serviceRequestSubmittedSize;
        }

        return workOrderDashboardInfo;
    }

    public List<WorkOrder> getWorkOrdersBySectionId(String sectionId) {
        Query<WorkOrder> query = getQuery();
        query.filter("sectionRefs.id", sectionId);
        return query.asList();
    }

    public List<WorkOrder> getWorkOrdersByTagId(String tagId) {
        Query<WorkOrder> query = getQuery();
        query.filter("tagRefList.id", tagId);
        return query.asList();
    }

    public void saveTagRefList(String workOrderId, List<TagRef> tagRefList) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.set(TAG_REFS_PATH, tagRefList);

        update(query, updateOperations);
    }

    public WorkOrder saveDonatedResources(String workOrderId, List<String> donatedResources) {
        Query<WorkOrder> query = getQueryForType();
        query.field("_id").equal(new ObjectId(workOrderId));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.set("donatedResources", donatedResources);

        return findOneAndUpdate(query, updateOperations);
    }

    public int updateFacilityRefs(FacilityRef facilityRef) {
        return updateRefs(FACILITY_REF, facilityRef);
    }

    public int updateSiteRefs(SiteRef siteRef) {
        return updateRefs(SITE_REF, siteRef);
    }

    public List<WorkOrder> getScheduledWorkOrdersBySchedule(String scheduleId) {
        Query<WorkOrder> query = getQuery();
        query.field(SCHEDULE_REF_ID).equal(scheduleId);
        query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).equal(EWorkflowStepName.SCHEDULED.displayText);
        return query.asList();
    }

    public List<WorkOrder> getAssociateWorkOrders(String workOrderId) {
        WorkOrder workOrder = findById(workOrderId);
        List<String> associateWorkOrderNumbers = workOrder.associateWorkOrders.stream().map(associateWorkOrder -> associateWorkOrder.workOrderNumber).collect(Collectors.toList());
        Query<WorkOrder> query = getQuery();
        query.field(WORK_ORDER_NUMBER).in(associateWorkOrderNumbers);
        return query.asList();
    }

    public List<WorkOrder> getAssociateAndNonAssociateWorkOrders(String workOrderId) {
        WorkOrder workOrder = findById(workOrderId);
        List<String> associateWorkOrderNumbers = workOrder.associateWorkOrders.stream().map(associateWorkOrder -> associateWorkOrder.workOrderNumber).collect(Collectors.toList());
        Query<WorkOrder> query = getQuery();
        query.or(
                query.and(
                        createDomainQueryCriteria(query, EMaintenanceDomain.REAL_PROPERTY),
                        query.criteria(FACILITY_REF_ID).equal(workOrder.facilityRef.id),
                        query.criteria(WORK_ORDER_NUMBER).notEqual(workOrder.workOrderNumber),
                        query.criteria(WORKFLOW_STATE_CURRENT_STEP_NAME).exists(),
                        query.criteria(WORKFLOW_STATE_CURRENT_STEP_NAME).hasNoneOf(Arrays.asList(EWorkflowStepName.SCHEDULED.displayText, EWorkflowStepName.CLOSED.displayText, "", null))
                ),
                query.field(WORK_ORDER_NUMBER).in(associateWorkOrderNumbers)
        );
        return query.asList();
    }

    public WorkOrder findByWorkOrderNumber(String workOrderNumber) {
        Query<WorkOrder> query = getQuery();
        query.field(WORK_ORDER_NUMBER).equal(workOrderNumber);
        return query.get();
    }

    public WorkOrder updateWorkOrderProject(String id, RealPropertyProjectRef projectRef) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.set("projectRef", projectRef);

        return findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder addQualityEvent(String id, QualityEvent qualityEvent) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        qualityEvent.id = stringUtil.getUUID();
        updateOperations.push("qualityEvents", qualityEvent);

        return findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder updateQuality(WorkOrder workOrder) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrder.getId()));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.set("isQualityControlRequired", workOrder.isQualityControlRequired);
        updateOperations.set("isQualityAssuranceRequired", workOrder.isQualityAssuranceRequired);
        updateOperations.set("qualityControlSelection", workOrder.qualityControlSelection);
        updateOperations.set("qualityAssuranceSelection", workOrder.qualityAssuranceSelection);

        return findOneAndUpdate(query, updateOperations);
    }

    public List<WorkOrder> getWorkOrdersForPrioritization(String priorityGroupId, String classificationTypeId, String facilityId) {
        Query<WorkOrder> query = getQuery();
        includeDomainQueryFilter(query, EMaintenanceDomain.REAL_PROPERTY);
        query.field(PRIORITY_GROUP_REF_ID).equal(priorityGroupId);
        query.field(CLASSIFICATION_TYPE_REF_ID).equal(classificationTypeId);
        query.field(FACILITY_REF_ID).equal(facilityId);
        query.field(WORKFLOW_STATE_CURRENT_POSITION).equal(EWorkflowStepName.IN_PROGRESS.position);
        query.order("priorityNumber");
        return query.asList();
    }

    public int updateWorkOrderPriorityOrder(List<WorkOrder> workOrders) {
        List<WriteModel<WorkOrder>> writes = new ArrayList<>();

        for (WorkOrder workOrder : workOrders) {
            writes.add(
                    new UpdateOneModel<>(
                            new Document("_id", new ObjectId(workOrder.getId())),
                            new Document("$set", new Document("priorityNumber", workOrder.priorityNumber))
                    )
            );
        }

        return this.bulkUpdate(writes);
    }

    public long getOpenWorkOrderCountByFacilityId(String facilityId) {
        Query<WorkOrder> query = getQuery();
        includeDomainQueryFilter(query, EMaintenanceDomain.REAL_PROPERTY);
        query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).exists();
        query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).hasNoneOf(Arrays.asList(EWorkflowStepName.CLOSED.displayText, "", null));
        query.field(FACILITY_REF_ID).equal(facilityId);
        return query.count();
    }

    public long getClosedWorkOrderCountByFacilityId(String facilityId) {
        Query<WorkOrder> query = getQuery();
        includeDomainQueryFilter(query, EMaintenanceDomain.REAL_PROPERTY);
        query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).equal(EWorkflowStepName.CLOSED.displayText);
        query.field(FACILITY_REF_ID).equal(facilityId);
        return query.count();
    }

    public long getActiveWorkOrderCountByAssetId(String assetId) {
        Query<WorkOrder> query = getQuery();
        query.field(ASSET_REF_ID).equal(assetId);
        query.and(
          query.criteria(WORKFLOW_STATE_CURRENT_STEP_NAME)
                .hasNoneOf(Arrays.asList(EWorkflowStepName.SCHEDULED.displayText, EWorkflowStepName.CLOSED.displayText)),
          query.field(WORKFLOW_STATE).exists()
        );
        return query.count();
    }

    public int getNextPriorityNumber(String priorityGroupId, String classificationTypeId, String facilityId) {
        Query<WorkOrder> query = getQuery();
        query.field(PRIORITY_GROUP_REF_ID).equal(priorityGroupId);
        query.field(CLASSIFICATION_TYPE_REF_ID).equal(classificationTypeId);
        query.field(FACILITY_REF_ID).equal(facilityId);
        query.field(WORKFLOW_STATE_CURRENT_POSITION).equal(EWorkflowStepName.IN_PROGRESS.position);
        return (int) query.count() + 1;
    }

    public List<WorkOrder> getByExternalWorkOrderId(String externalWorkOrderId, String managedByOrgId) {
        Query<WorkOrder> query = getQuery();
        query.field("externalWorkOrderId").equal(externalWorkOrderId);
        query.field(MANAGED_BY_REF_ID).equal(managedByOrgId);
        return query.asList();
    }

    public void addMaximoEventHistory(String workOrderId, MaximoEventHistory maximoEventHistory) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.push("maximoEventHistories", maximoEventHistory);

        update(query, updateOperations);
    }

    public void updateWorkOrderCompletionDate(String workOrderId, Date completionDate) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.set("completionDate", completionDate);

        update(query, updateOperations);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        updateRefs(MAINTENANCE_PROCEDURE_REF_FREQUENCY_REF_MANAGED_BY_NODE_REF, organizationRef);
        updateRefs(MEDICAL_EQUIPMENT_WRAPPER_CUSTOMER_REF, organizationRef);
        updateRefs(WORKFLOW_STATE_ORGANIZATION_REF, organizationRef);

        updateDeepOrgRef(organizationRef,
                NOMENCLATURE_REF_MANAGED_BY_NODE_REF_ID, NOMENCLATURE_REF_MANAGED_BY_NODE_REF,
                ELEMENT_NOMENCLATURE_REF_MANAGED_BY_NODE_REF_ID_FILTER);

        updateDeepOrgRef(organizationRef,
                ACTUAL_COSTS_ASSET_REF_NOMENCLATURE_REF_MANAGED_BY_NODE_REF_ID,
                ACTUAL_COSTS_ASSET_REF_NOMENCLATURE_REF_MANAGED_BY_NODE_REF,
                ELEMENT_ASSET_REF_NOMENCLATURE_REF_MANAGED_BY_NODE_REF_ID_FILTER);

        updateDeepOrgRef(organizationRef,
                ACTUAL_COSTS_LABOR_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_ID,
                ACTUAL_COSTS_LABOR_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG, ELEMENT_OWNING_ORG_ID_FILTER);

        updateDeepOrgRef(organizationRef,
                ACTUAL_COSTS_LABOR_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_ID,
                ACTUAL_COSTS_LABOR_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG, ELEMENT_OWNING_ORG_ID_FILTER);

        updateDeepOrgRef(organizationRef,
                ACTUAL_COSTS_MATERIAL_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_ID,
                ACTUAL_COSTS_MATERIAL_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG, ELEMENT_OWNING_ORG_ID_FILTER);

        updateDeepOrgRef(organizationRef,
                ACTUAL_COSTS_MATERIAL_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_ID,
                ACTUAL_COSTS_MATERIAL_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG, ELEMENT_OWNING_ORG_ID_FILTER);

        updateDeepOrgRef(organizationRef,
                ACTUAL_COSTS_PARTS_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_ID,
                ACTUAL_COSTS_PARTS_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG, ELEMENT_OWNING_ORG_ID_FILTER);

        updateDeepOrgRef(organizationRef,
                ACTUAL_COSTS_PARTS_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_ID,
                ACTUAL_COSTS_PARTS_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG, ELEMENT_OWNING_ORG_ID_FILTER);

        updateDeepOrgRef(organizationRef,
                MAXIMO_EVENT_HISTORIES_CURRENT_USER_BT_REF_ORGANIZATION_REF_ID,
                MAXIMO_EVENT_HISTORIES_CURRENT_USER_BT_REF_ORGANIZATION_REF, ELEMENT_CURRENT_USER_BT_REF_ID_FILTER);

        updateDeepOrgRef(organizationRef,
                STANDARDS_REGULATORY_COMPLIANCE_CODE_REF_ID,
                STANDARDS_REGULATORY_COMPLIANCE_CODE_REF, ELEMENT_REGULATORY_COMPLIANCE_CODE_REF_ID_FILTER);

        updateDeepOrgRef(organizationRef, WORKFLOW_STATE_WORKFLOW_STEP_HISTORIES_CURRENT_USER_BT_REF_ORGANIZATION_REF_ID,
                WORKFLOW_STATE_WORKFLOW_STEP_HISTORIES_CURRENT_USER_BT_REF_ORGANIZATION_REF,
                ELEMENT_CURRENT_USER_BT_REF_ID_FILTER);

        updateDeepOrgRef(organizationRef,
                ESTIMATED_COSTS_LABOR_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_ID,
                ESTIMATED_COSTS_LABOR_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG, ELEMENT_OWNING_ORG_ID_FILTER);

        updateDeepOrgRef(organizationRef,
                ESTIMATED_COSTS_LABOR_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_ID,
                ESTIMATED_COSTS_LABOR_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG, ELEMENT_OWNING_ORG_ID_FILTER);

        updateDeepOrgRef(organizationRef,
                ESTIMATED_COSTS_MATERIAL_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_ID,
                ESTIMATED_COSTS_MATERIAL_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG, ELEMENT_OWNING_ORG_ID_FILTER);

        updateDeepOrgRef(organizationRef,
                ESTIMATED_COSTS_MATERIAL_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_ID,
                ESTIMATED_COSTS_MATERIAL_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG, ELEMENT_OWNING_ORG_ID_FILTER);

        updateDeepOrgRef(organizationRef,
                ESTIMATED_COSTS_PARTS_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_ID,
                ESTIMATED_COSTS_PARTS_FUNDING_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG, ELEMENT_OWNING_ORG_ID_FILTER);

        updateDeepOrgRef(organizationRef,
                ESTIMATED_COSTS_PARTS_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_ID,
                ESTIMATED_COSTS_PARTS_FUNDING_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG, ELEMENT_OWNING_ORG_ID_FILTER);

        return updateRefs(MANAGED_BY_REF, organizationRef);
    }

    public int updateSpaceRef(SpaceRef spaceRef, EDataReferenceEventType dataReferenceEventType) {
        Query<WorkOrder> query = getQuery();
        query.field(SPACE_REF_ID).equal(spaceRef.id);

        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        if (EDataReferenceEventType.DELETE.equals(dataReferenceEventType)) {
            updateOperations.set(SPACE_REF_ELEMENT, null);
        } else if (EDataReferenceEventType.UPDATE.equals(dataReferenceEventType)) {
            updateOperations.set(SPACE_REF_ELEMENT, spaceRef);
        } else {
            return 0;
        }

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(
                Collections.singletonList(Filters.eq("element.id", spaceRef.getId())));

        return this.update(query, updateOperations, options);
    }

    public WorkOrder addReplaceLegacyWorkRequestStatusHistories(String workOrderId,
                                                                List<LegacyWorkRequestStatusHistory> statusHistories) {
        Query<WorkOrder> query = this.getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));
        UpdateOperations<WorkOrder> op = getDatabaseOperation();
        op.set("legacyWorkRequestStatusHistory", statusHistories);
        update(query, op);
        return findById(workOrderId);
    }

    public List<WorkOrder> getWorkOrdersByRequirementId(String requirementId) {
        Query<WorkOrder> query = this.getQuery();
        query.field("requirementRef.id").equal(requirementId);
        return query.asList();
    }

    public WorkOrder updateRequirementRef(String workOrderId, RequirementRef requirementRef) {
        Query<WorkOrder> query = this.getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));
        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.set("requirementRef", requirementRef);
        return findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder updateWorkOrderSurvey(String workOrderId, WorkOrderSurvey survey) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));
        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.set("workOrderSurvey", survey);
        updateOperations.set(IS_SURVEY_COMPLETED, true);
        return findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder addSurveyComment(String id, Comment comment) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(id));
        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        comment.id = stringUtil.getUUID();
        updateOperations.push("workOrderSurvey.comments", comment);
        updateOperations.set(IS_SURVEY_COMPLETED, true);
        return findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder removeSurveyComment(String id, Comment comment) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(id));
        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.pull("workOrderSurvey.comments", comment);
        return findOneAndUpdate(query, updateOperations);
    }

    public WorkOrder saveSurveyComment(String id, Comment comment) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(id));
        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        query.field("workOrderSurvey.comments.id").equal(comment.id);
        updateOperations.set("workOrderSurvey.comments.$.text", comment.text);
        updateOperations.set(IS_SURVEY_COMPLETED, true);
        return findOneAndUpdate(query, updateOperations);
    }

    public void saveWorkOrderAttachment(String workOrderId, Attachment attachment) {
        if (StringUtil.isBlankOrNull(workOrderId) || attachment == null || attachment.fileRef == null || attachment.fileRef.getId() == null) {
            throw new ValidationException("Invalid file attachment parameters");
        }

        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrderId));
        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        
        WorkOrder workOrder = findById(workOrderId);

        if (attachmentAlreadyExistsInWorkorder(workOrderId, attachment, workOrder)) {
            updateOperations.set("attachments", workOrder.attachments);
        } else {
            updateOperations.push("attachments", attachment);
        }
        findOneAndUpdate(query, updateOperations);
    }

    private boolean attachmentAlreadyExistsInWorkorder(String workOrderId, Attachment attachment, WorkOrder workOrder) {
        if (workOrder == null) {
            throw new ValidationException(String.format("WorkOrder %s not found", workOrderId));
        }

        if (!ListUtil.isEmpty(workOrder.attachments)) {
            for (Attachment a : workOrder.attachments) {
                if (a.fileRef != null && StringUtil.safeEquals(a.fileRef.getId(), attachment.fileRef.getId())) {
                	a.category = attachment.category;
                	a.description = attachment.description;
                	a.section = attachment.section;
                    return true;
                }
            }
        }
        return false;
    }

    public int updateDeepOrgRef(OrganizationRef organizationRef, String orgId, String orgRef, String orgIdFilter) {
        String refId = organizationRef.getId();

        Query<WorkOrder> query = getQuery();
        query.field(orgId).equal(refId);

        UpdateOperations<WorkOrder> operations = getDatabaseOperation();
        operations.set(orgRef, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(orgIdFilter, refId)));

        return this.update(query, operations, options);
    }

}
