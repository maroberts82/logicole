package logicole.servers.workorder.dao;

import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.management.CustodianRef;
import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.workflow.WorkflowStep;
import logicole.common.datamodels.workflow.WorkflowStepDuration;
import logicole.common.datamodels.workorder.CalendarDays;
import logicole.common.datamodels.workorder.DownTime;
import logicole.common.datamodels.workorder.EWorkflowStepName;
import logicole.common.datamodels.workorder.MedicalEquipmentWorkOrderSearchCriteria;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderRef;
import logicole.common.general.util.CalendarDaySpan;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;

@Dependent
public class MedicalEquipmentWorkOrderDao extends BaseWorkOrderDao<WorkOrder> {

    private static final String COLLECTION_NAME = "WorkOrder";
    private static final boolean ALLOW_DELETE = true;
    private static final String MANGED_BY_ORGANIZATION_REF_ANCESTRY = "managedByOrganizationRef.ancestry";
    private static final String WORKFLOW_STATE_WORKFLOW_DEFINITION_REF_NAME = "workflowState.workflowDefinitionRef.name";
    private static final String WORKFLOW_STATE_CURRENT_STEP = "workflowState.currentStep.name";
    private static final String WORK_ORDER_TYPE = "workOrderTypeRef.name";
    private static final String ACCEPTANCE_INSPECTION_WORK_ORDER_TYPE = "Acceptance Inspection";
    private static final String CUSTODIAN_REF = "medicalEquipmentWrapper.custodianRef";
    private static final String CUSTODIAN_REF_ID = CUSTODIAN_REF + ".id";
    private static final String REQUESTER_CONTACT_NUMBER = "requesterContactNumber";
    private static final String REQUESTER_NAME = "requesterName";
    private static final String CUSTOMER_REF_ID = "medicalEquipmentWrapper.customerRef.id";
    private static final String WORKFLOW_IS_END_OF_WORKFLOW = "workflowState.currentStep.workflowStepDefinition.isEndOfWorkflow";
    private static final String ASSET_REF_IDENTIFIER = "assetRef.identifier";

    @Inject
    private StringUtil stringUtil;

    public MedicalEquipmentWorkOrderDao() {
        super(WorkOrder.class, COLLECTION_NAME, WorkOrderRef.class, ALLOW_DELETE);
    }

    @Override
    public WorkOrder findById(String id) {
        WorkOrder workOrder = super.findById(id);
        addCurrentStepDuration(workOrder);
        calculateDownTime(workOrder);
        addResponseTime(workOrder);
        return workOrder;
    }

    private void addCurrentStepDuration(WorkOrder workOrder) {
        if (workOrder != null && workOrder.workflowState != null && workOrder.workflowState.currentStep != null &&
                workOrder.workflowState.currentPosition != EWorkflowStepName.COMPLETE.position) {
            WorkflowStep currentStep = workOrder.workflowState.currentStep;
            Date today = new Date();
            CalendarDaySpan calendarDaySpan = DateUtil.calculateCalendarDaysBetweenDates(currentStep.stepEntryDate, today);
            currentStep.workflowStepDuration = new WorkflowStepDuration();
            currentStep.workflowStepDuration.calendarDays = calendarDaySpan.days;
            currentStep.workflowStepDuration.calendarHours = calendarDaySpan.hours;
            currentStep.workflowStepDuration.calendarMinutes = calendarDaySpan.minutes;
            currentStep.workflowStepDuration.businessDays = DateUtil.calculateBusinessDays(currentStep.stepEntryDate, today);
        }
    }

    private void calculateDownTime(WorkOrder workOrder) {
        workOrder.downTime = new CalendarDays();

        if (workOrder.downTimes != null && !workOrder.downTimes.isEmpty()) {
            for (DownTime downTime : workOrder.downTimes) {
                if (downTime.calendarDays != null) {
                    workOrder.downTime.days += downTime.calendarDays.days;
                    workOrder.downTime.hours += downTime.calendarDays.hours;
                    workOrder.downTime.minutes += downTime.calendarDays.minutes;
                } else if (downTime.startTime != null) {
                    CalendarDaySpan calendarDaySpan = DateUtil.calculateCalendarDaysBetweenDates(downTime.startTime, new Date());
                    workOrder.downTime.days += calendarDaySpan.days;
                    workOrder.downTime.hours += calendarDaySpan.hours;
                    workOrder.downTime.minutes += calendarDaySpan.minutes;
                }
            }
        }

        workOrder.downTime.hours += workOrder.downTime.minutes / 60;
        workOrder.downTime.minutes = workOrder.downTime.minutes % 60;
        workOrder.downTime.days += workOrder.downTime.hours / 24;
        workOrder.downTime.hours = workOrder.downTime.hours % 24;
    }

    public CalendarDays calculateDownTimeCalendarDays(DownTime downTime) {
        Date fromDate = downTime != null && downTime.startTime != null ? downTime.startTime : new Date();
        Date toDate = downTime != null && downTime.endTime != null ? downTime.endTime : new Date();
        CalendarDaySpan calendarDaySpan = DateUtil.calculateCalendarDaysBetweenDates(fromDate, toDate);
        CalendarDays calendarDays = new CalendarDays();
        calendarDays.days = calendarDaySpan.days;
        calendarDays.hours = calendarDaySpan.hours;
        calendarDays.minutes = calendarDaySpan.minutes;
        return calendarDays;
    }

    private void addResponseTime(WorkOrder workOrder) {
        // TODO - set to 0 until the actual source of the response time is flushed out
        workOrder.responseTime = new CalendarDays();
    }

    public long getNumberOfAcceptanceWorkOrders(MedicalEquipmentWorkOrderSearchCriteria workOrderSearchCriteria) {
        Query<WorkOrder> query = getQuery();
        query.field(MANGED_BY_ORGANIZATION_REF_ANCESTRY).contains(workOrderSearchCriteria.orgId);
        query.field(WORKFLOW_STATE_WORKFLOW_DEFINITION_REF_NAME).hasAnyOf(workOrderSearchCriteria.workflowDefinitionNames);
        query.field(WORKFLOW_STATE_CURRENT_STEP).hasAnyOf(workOrderSearchCriteria.workflowStepNames);
        query.field(WORK_ORDER_TYPE).equal(ACCEPTANCE_INSPECTION_WORK_ORDER_TYPE);
        return query.count();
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

    public int updateCustodianRef(CustodianRef custodianRef) {
        Query<WorkOrder> query = getQuery();
        query.field(CUSTODIAN_REF_ID).equal(custodianRef.getId());
        UpdateOperations<WorkOrder> op = getDatabaseOperation();
        op.set(CUSTODIAN_REF, custodianRef);

        if (custodianRef.profileRef != null) {
            op.set(REQUESTER_NAME, custodianRef.profileRef.fullName);
        }

        op.set(REQUESTER_CONTACT_NUMBER, custodianRef.phoneNumber);
        return update(query, op);
    }

    public List<WorkOrder> getOpenWorkOrders(String customerId, String ecn) {
        Query<WorkOrder> query = getQuery();
        includeDomainQueryFilter(query, EMaintenanceDomain.MEDICAL_EQUIPMENT);

        if (!StringUtil.isEmptyOrNull(customerId)) {
            query.field(CUSTOMER_REF_ID).equal(customerId);
        }

        if (!StringUtil.isEmptyOrNull(ecn)) {
            query.field(ASSET_REF_IDENTIFIER).equal(ecn);
        }

        query.field(WORKFLOW_IS_END_OF_WORKFLOW).equal(false);
        return query.asList();
    }
}
