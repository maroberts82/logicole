package logicole.gateway.services.workorder.workflow.util;

import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.workflow.WorkflowStep;
import logicole.common.datamodels.workorder.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import org.apache.commons.collections4.iterators.ReverseListIterator;
import org.apache.commons.lang3.builder.CompareToBuilder;

import javax.enterprise.context.ApplicationScoped;
import java.util.*;

@ApplicationScoped
public class WorkOrderLegacyWorkflowUtil {

    // Legacy Work Request overall State
    public static final String LEGACY_WR_STATE_OPEN = "OPEN";
    public static final String LEGACY_WR_STATE_CLOSED = "CLOSED";

    // Legacy WR Statuses---Stage 0
    public static final String LEGACY_STATUS_CS_REQUESTED = "CS REQUESTED";

    // Legacy WR Statuses---Stage 1
    public static final String LEGACY_STATUS_OPEN = "OPEN";

    // Legacy WR Statuses---Stage 2
    public static final String LEGACY_STATUS_CANCELLED = "CANCELLED";
    public static final String LEGACY_STATUS_COMPLETED = "COMPLETED";
    public static final String LEGACY_STATUS_ASSIGNED_TO_PROJECT = "ASSIGNED TO PROJECT";
    public static final String LEGACY_STATUS_CONVERTED_TO_REQUIREMENT = "CONVERTED TO RQMT";

    // Legacy WR Statuses---Stage 3
    public static final String LEGACY_STATUS_AWAITING_QC = "AWAITING QC";
    public static final String LEGACY_STATUS_QC_FAILED = "QC FAILED";
    public static final String LEGACY_STATUS_QC_PASSED = "QC PASSED";

    // Legacy WR Statuses---Stage 4
    public static final String LEGACY_STATUS_AWAITING_QA = "AWAITING QA";
    public static final String LEGACY_STATUS_QA_FAILED = "QA FAILED";
    public static final String LEGACY_STATUS_QA_PASSED = "QA PASSED";

    // Legacy WR Statuses---Stage 5
    public static final String LEGACY_STATUS_REWORK = "REWORK";
    public static final String LEGACY_STATUS_AWAITING_COR_ACCEPTANCE = "AWAITING COR ACCEPTANCE";

    // Legacy WR Statuses---Stage 6
    public static final String LEGACY_STATUS_CLOSED = "CLOSED";

    // Error Messages
    public static final String ERR_INVALID_QUALITY_EVENT = "Invalid Quality Event";

    // QC, QC Events
    public static final String QUALITY_CONTROL = "Quality Control";
    public static final String QUALITY_ASSURANCE = "Quality Assurance";

    // Comments for Workflow steps
    public static final String COMMENT_LEGACY_ASSIGNED_TO_PROJECT = "Assigned to Project";
    public static final String COMMENT_LEGACY_CONVERTED_TO_REQUIREMENT = "Converted to Requirement";
    public static final String COMMENT_LEGACY_CANCELLED = "Cancelled";
    public static final String COMMENT_LEGACY_QC_PASSED = "QC Passed";
    public static final String COMMENT_LEGACY_QC_FAILED = "QC Failed";
    public static final String COMMENT_LEGACY_QA_PASSED = "QA Passed";
    public static final String COMMENT_LEGACY_QA_FAILED = "QA Failed";
    public static final String COMMENT_LEGACY_REJECTED = "Rejected";
    public static final String COMMENT_LEGACY_ACCEPTED = "Accepted";

    // Comments for dummy workflow
    public static final String COMMENT_DUMMY_WORKFLOW_CLOSED = "Simple workflow created (could not build accurate workflow from legacy status history)";
    public static final String COMMENT_DUMMY_WORKFLOW_OPEN = "Workflow started (could not find valid info in legacy status history)";

    // Custom Instructions for Workflow Processing
    public static final String DO_NOT_CREATE_PROJECT_REF = "Do not create Project Ref";
    public static final String DO_NOT_CREATE_REQUIREMENT_REF = "Do not create Requirement Ref";
    public static final String DO_NOT_CLOSE_ASSOCIATED_REQUIREMENTS = "Do not close associated Requirements";
    public static final String DO_NOT_UNLINK_ASSOCIATED_REQUIREMENTS = "Do not unlink associated Requirements";
    public static final String DO_NOT_CREATE_QC_EVENT = "Do not create QC Event";
    public static final String DO_NOT_CREATE_QA_EVENT = "Do not create QA Event";

    // Static Map to validate legacy WR Status sequence/progression
    private static final Map<String, LegacyWorkRequestStatus> legacyStatusMap = new HashMap<>();

    static {
        // Stage 0
        legacyStatusMap.put(LEGACY_STATUS_CS_REQUESTED, new LegacyWorkRequestStatus(new ArrayList<>()));

        // Stage 1
        legacyStatusMap.put(LEGACY_STATUS_OPEN, new LegacyWorkRequestStatus(
                Arrays.asList(LEGACY_STATUS_QA_FAILED, LEGACY_STATUS_QC_FAILED, LEGACY_STATUS_REWORK, LEGACY_STATUS_CS_REQUESTED)));

        // Stage 2
        legacyStatusMap.put(LEGACY_STATUS_COMPLETED, new LegacyWorkRequestStatus(
                Arrays.asList(LEGACY_STATUS_OPEN, LEGACY_STATUS_REWORK)));

        legacyStatusMap.put(LEGACY_STATUS_CANCELLED, new LegacyWorkRequestStatus(
                Arrays.asList(LEGACY_STATUS_OPEN, LEGACY_STATUS_REWORK)));

        legacyStatusMap.put(LEGACY_STATUS_ASSIGNED_TO_PROJECT, new LegacyWorkRequestStatus(
                Arrays.asList(LEGACY_STATUS_OPEN, LEGACY_STATUS_REWORK)));

        legacyStatusMap.put(LEGACY_STATUS_CONVERTED_TO_REQUIREMENT, new LegacyWorkRequestStatus(
                Arrays.asList(LEGACY_STATUS_OPEN, LEGACY_STATUS_REWORK)));

        legacyStatusMap.put(LEGACY_STATUS_AWAITING_QC, new LegacyWorkRequestStatus(
                Arrays.asList(LEGACY_STATUS_COMPLETED)));

        // Stage 3
        legacyStatusMap.put(LEGACY_STATUS_QC_PASSED, new LegacyWorkRequestStatus(
                Arrays.asList(LEGACY_STATUS_AWAITING_QC)));

        legacyStatusMap.put(LEGACY_STATUS_QC_FAILED, new LegacyWorkRequestStatus(
                Arrays.asList(LEGACY_STATUS_AWAITING_QC)));

        // Stage 4
        legacyStatusMap.put(LEGACY_STATUS_AWAITING_QA, new LegacyWorkRequestStatus(
                Arrays.asList(LEGACY_STATUS_COMPLETED, LEGACY_STATUS_QC_PASSED)));

        legacyStatusMap.put(LEGACY_STATUS_QA_PASSED, new LegacyWorkRequestStatus(
                Arrays.asList(LEGACY_STATUS_AWAITING_QA)));

        legacyStatusMap.put(LEGACY_STATUS_QA_FAILED, new LegacyWorkRequestStatus(
                Arrays.asList(LEGACY_STATUS_AWAITING_QA)));

        legacyStatusMap.put(LEGACY_STATUS_REWORK, new LegacyWorkRequestStatus(
                Arrays.asList(LEGACY_STATUS_AWAITING_COR_ACCEPTANCE, LEGACY_STATUS_QC_FAILED, LEGACY_STATUS_QA_FAILED, LEGACY_STATUS_QA_PASSED)));

        // Stage 5
        legacyStatusMap.put(LEGACY_STATUS_AWAITING_COR_ACCEPTANCE, new LegacyWorkRequestStatus(
                Arrays.asList(LEGACY_STATUS_CANCELLED, LEGACY_STATUS_COMPLETED, LEGACY_STATUS_QC_PASSED, LEGACY_STATUS_QA_PASSED)));

        // Stage 6
        legacyStatusMap.put(LEGACY_STATUS_CLOSED, new LegacyWorkRequestStatus(
                Arrays.asList(LEGACY_STATUS_COMPLETED, LEGACY_STATUS_AWAITING_COR_ACCEPTANCE)));
    }

    public HistorySummary validateAndSummarizeHistories(WorkOrder workOrder) {
        List<LegacyWorkRequestStatusHistory> validatedHistories = new ArrayList<>();
        String lastValidStatus = null;
        Integer lastValidSerial = null;
        boolean dummyWorkflowNeeded = false;

        if (workOrderContainsAtLeastOneValidStatus(workOrder)) {
            List<LegacyWorkRequestStatusHistory> histories = workOrder.legacyWorkRequestStatusHistory;
            sortLegacyWorkflowHistories(histories);

            for (LegacyWorkRequestStatusHistory history : histories) {
                if (isNextStatusValid(workOrder, history.statusName, history.userChangedDateUTC, lastValidStatus)) {
                    lastValidStatus = history.statusName;
                    lastValidSerial = history.statusHistorySerial;
                    validatedHistories.add(history);
                }
            }
            // WO is Closed, but last valid legacy status NOT closed...therefore build dummy workflow
            if (isWorkOrderClosed(workOrder) && !StringUtil.safeEquals(lastValidStatus, LEGACY_STATUS_CLOSED)) {
                dummyWorkflowNeeded = true;
            }
        } else { // Should never happen unless data is quite bad...
            dummyWorkflowNeeded = true;
        }

        return new HistorySummary(
                workOrder.getId(), validatedHistories, lastValidStatus, lastValidSerial, dummyWorkflowNeeded, isWorkOrderClosed(workOrder));
    }

    protected boolean workOrderContainsAtLeastOneValidStatus(WorkOrder workOrder) {
        // protected access for unit testing
        boolean atLeastOneValidCentrallyManagedStatusFound = false;

        if (!ListUtil.isEmpty(workOrder.legacyWorkRequestStatusHistory)) {
            for (LegacyWorkRequestStatusHistory history : workOrder.legacyWorkRequestStatusHistory) {
                if (isLegacyStatusMapped(history.statusName) && history.userChangedDateUTC != null) {
                    atLeastOneValidCentrallyManagedStatusFound = true;
                    break;
                }
            }
        }
        return atLeastOneValidCentrallyManagedStatusFound;
    }

    protected void validateUseOfStatusCsSubmitted(WorkOrder workOrder) {
        // protected access for unit testing, utility method, keep in case needed
        LegacyWorkRequestStatusHistory cssStatusHistory = workOrder.legacyWorkRequestStatusHistory.stream()
                .filter(s -> s.statusName.trim().equals(LEGACY_STATUS_CS_REQUESTED))
                .findAny()
                .orElse(null);

        if (cssStatusHistory != null && !workOrder.isServiceRequest) {
            throw new ApplicationException(String.format("%s legacy status used even though this is not a Service Request",
                    LEGACY_STATUS_CS_REQUESTED));
        }
    }

    protected void sortLegacyWorkflowHistories(List<LegacyWorkRequestStatusHistory> histories) {
        // protected access for unit testing
        Collections.sort(histories, new LegacyWorkRequestHistoryComparator());
    }

    private boolean isLegacyStatusMapped(String legacyStatusName) {
        return (!StringUtil.isBlankOrNull(legacyStatusName) && legacyStatusMap.containsKey(legacyStatusName));
    }

    private boolean isNextStatusValid(WorkOrder workOrder, String nextStatusName, Date nextStatusUserChangedUTC, String previousStatusName) {
        boolean retVal = false;

        if (isLegacyStatusMapped(nextStatusName) && nextStatusUserChangedUTC != null) {
            // if next status is indeed a valid status, compare to previous step to ensure sequence is OK
            if (isStartOfLegacyWorkflow(workOrder, nextStatusName) && StringUtil.isBlankOrNull(previousStatusName)) {
                // This is the first status in the legacy workflow, and the previous status is null...good!
                retVal = true;
            } else if (!StringUtil.isBlankOrNull(previousStatusName)) {
                // based on current step, if prev step populated, see if prev step is in the list of allowed previous steps. If so, good!
                String validatedPreviousStep = legacyStatusMap.get(nextStatusName).getAllowedPreviousStatuses().stream()
                        .filter(ps -> ps.equalsIgnoreCase(previousStatusName.trim()))
                        .findAny()
                        .orElse(null);
                if (validatedPreviousStep != null) {
                    retVal = true;
                }
            }
        }
        return retVal;
    }

    private boolean isWorkOrderClosed(WorkOrder workOrder) {
        return (workOrder.dmlssWorkRequestState != null && workOrder.dmlssWorkRequestState.equals(LEGACY_WR_STATE_CLOSED));
    }

    public boolean legacyQualityControlHasOccurred(List<LegacyWorkRequestStatusHistory> histories, int latestRelevantSerial) {
        return legacyQcOrQaHasOccurred(histories, latestRelevantSerial, QUALITY_CONTROL);
    }

    public boolean legacyQualityAssuranceHasOccurred(List<LegacyWorkRequestStatusHistory> histories, int latestRelevantSerial) {
        return legacyQcOrQaHasOccurred(histories, latestRelevantSerial, QUALITY_ASSURANCE);
    }

    private boolean legacyQcOrQaHasOccurred(List<LegacyWorkRequestStatusHistory> histories, int latestRelevantSerial, String qualityEventType) {
        boolean retVal = false;
        String passedStatus;
        String failedStatus;

        if (qualityEventType.equals(QUALITY_CONTROL)) {
            passedStatus = LEGACY_STATUS_QC_PASSED;
            failedStatus = LEGACY_STATUS_QC_FAILED;
        } else if (qualityEventType.equals(QUALITY_ASSURANCE)) {
            passedStatus = LEGACY_STATUS_QA_PASSED;
            failedStatus = LEGACY_STATUS_QA_FAILED;
        } else {
            throw new ApplicationException(ERR_INVALID_QUALITY_EVENT);
        }

        // Use a reverse iterator to look at them in descending order (they should've been sorted already in ascending)
        ReverseListIterator reverseIterator = new ReverseListIterator(histories);
        boolean keepChecking = true;

        while (reverseIterator.hasNext() && keepChecking) {
            LegacyWorkRequestStatusHistory historyEntry = (LegacyWorkRequestStatusHistory) reverseIterator.next();
            if (historyEntry.statusHistorySerial <= latestRelevantSerial && historyEntry.userChangedDateUTC != null) {
                if (historyEntry.statusName.equals(passedStatus) || historyEntry.statusName.equals(failedStatus)) {
                    retVal = true;
                    keepChecking = false;
                } else if (historyEntry.statusName.equals(LEGACY_STATUS_REWORK) || historyEntry.statusName.equals(LEGACY_STATUS_OPEN)) {
                    // as soon as you encounter a "REWORK" or "OPEN", it is either very first entry, or start of rework cycle
                    keepChecking = false;
                }
            }
        }

        return retVal;
    }

    public boolean qualityControlHasBeenMarkedAsNotRequired(WorkOrder workOrder) {
        return qcOrQaHasBeenMarkedAsNotRequired(workOrder, QUALITY_CONTROL);
    }

    public boolean qualityAssuranceHasBeenMarkedAsNotRequired(WorkOrder workOrder) {
        return qcOrQaHasBeenMarkedAsNotRequired(workOrder, QUALITY_ASSURANCE);
    }

    private boolean qcOrQaHasBeenMarkedAsNotRequired(WorkOrder workOrder, String qualityEventType) {
        boolean retVal = false;
        String actionName;

        if (qualityEventType.equals(QUALITY_CONTROL)) {
            actionName = EWorkflowActionName.QUALITY_CONTROL_NOT_REQUIRED.displayText;
        } else if (qualityEventType.equals(QUALITY_ASSURANCE)) {
            actionName = EWorkflowActionName.QUALITY_ASSURANCE_NOT_REQUIRED.displayText;
        } else {
            throw new ApplicationException(ERR_INVALID_QUALITY_EVENT);
        }

        if (workOrder.workflowState != null && !ListUtil.isEmpty(workOrder.workflowState.workflowStepHistories)) {
            List<WorkflowStep> stepHistories = workOrder.workflowState.workflowStepHistories;
            // reverse order, to examine them in descending order
            ReverseListIterator reverseIterator = new ReverseListIterator(stepHistories);
            boolean keepChecking = true;

            while (reverseIterator.hasNext() && keepChecking) {
                WorkflowStep step = (WorkflowStep) reverseIterator.next();
                if (step.name.equals(qualityEventType) && step.workflowActionName.equals(actionName)) {
                    retVal = true;
                    keepChecking = false;
                } else if (step.name.equals(EWorkflowStepName.IN_PROGRESS.displayText)) {
                    // back to start of workflow or a rework cycle...no need to look more
                    keepChecking = false;
                }
            }
        }
        return retVal;
    }

    public boolean workRequestWasCancelled(List<LegacyWorkRequestStatusHistory> histories, int latestRelevantSerial) {
        boolean retVal = false;

        // Use a reverse iterator to look at them in descending order (they should've been sorted already in ascending)
        ReverseListIterator reverseIterator = new ReverseListIterator(histories);
        boolean keepChecking = true;

        while (reverseIterator.hasNext() && keepChecking) {
            LegacyWorkRequestStatusHistory historyEntry = (LegacyWorkRequestStatusHistory) reverseIterator.next();
            if (historyEntry.statusHistorySerial <= latestRelevantSerial && historyEntry.userChangedDateUTC != null) {
                if (historyEntry.statusName.equals(LEGACY_STATUS_CANCELLED)) {
                    retVal = true;
                    keepChecking = false;
                } else if (historyEntry.statusName.equals(LEGACY_STATUS_REWORK) || historyEntry.statusName.equals(LEGACY_STATUS_OPEN)) {
                    // as soon as you encounter a "REWORK" or "OPEN", it is either very first entry, or start of rework cycle
                    keepChecking = false;
                }
            }
        }

        return retVal;
    }

    public void clearNewCommentAndQualityEvent(WorkOrder workOrder) {
        workOrder.newComment = null;
        workOrder.newQualityEvent = null;
    }

    public void addNewComment(WorkOrder workOrder, Date commentDate, String commentText) {
        workOrder.newComment = new Comment();
        workOrder.newComment.created = commentDate;
        workOrder.newComment.text = commentText;
    }

    public void addDummyWorkflowComment(WorkOrder workOrder, CurrentUserBT currentUserBt, boolean workOrderClosed) {
        if (ListUtil.isEmpty(workOrder.comments)) {
            workOrder.comments = new ArrayList<>();
        }
        Comment comment = new Comment();
        comment.created = new Date();
        comment.text = (workOrderClosed ? COMMENT_DUMMY_WORKFLOW_CLOSED : COMMENT_DUMMY_WORKFLOW_OPEN);
        comment.userId = currentUserBt.getProfileId();
        comment.firstName = currentUserBt.getCurrentUser().profile.firstName;
        comment.lastName = currentUserBt.getCurrentUser().profile.lastName;
        workOrder.comments.add(comment);
    }

    public LegacyWorkRequestStatusHistory getPreviousStatusHistory(List<LegacyWorkRequestStatusHistory> histories,
                                                                   int relevantHistorySerial) {
        // Will ignore invalid, unmapped status histores, or any with null userChangedDateUTC
        LegacyWorkRequestStatusHistory retVal = null;

        // Use a reverse iterator to look at them in descending order (they should've been sorted already in ascending)
        ReverseListIterator reverseIterator = new ReverseListIterator(histories);
        while (reverseIterator.hasNext()) {
            LegacyWorkRequestStatusHistory historyEntry = (LegacyWorkRequestStatusHistory) reverseIterator.next();
            if (historyEntry.statusHistorySerial < relevantHistorySerial &&
                    isLegacyStatusMapped(historyEntry.statusName) &&
                    historyEntry.userChangedDateUTC != null) {
                retVal = historyEntry;
                break;
            }
        }
        return retVal;
    }

    private boolean isStartOfLegacyWorkflow(WorkOrder workOrder, String status) {
        boolean retVal = false;
        if (workOrder.isServiceRequest) {
            if (status.equals(LEGACY_STATUS_CS_REQUESTED)) {
                retVal = true;
            }
        } else if (status.equals(LEGACY_STATUS_OPEN)) {
            retVal = true;
        }
        return retVal;
    }

    public boolean previousStatusEquals(String statusName,
                                        List<LegacyWorkRequestStatusHistory> histories,
                                        int relevantHistorySerial) {
        LegacyWorkRequestStatusHistory history = getPreviousStatusHistory(histories, relevantHistorySerial);
        return (history != null && StringUtil.safeEquals(history.statusName, statusName));
    }


    // Inner Class for holding the validated history info and metadata
    public static class HistorySummary {
        private String workOrderId;
        private List<LegacyWorkRequestStatusHistory> validatedHistories;
        private String lastValidStatus;
        private Integer lastValidSerial;
        private boolean dummyWorkflowNeeded;
        private boolean closed;

        public HistorySummary(String workOrderId,
                              List<LegacyWorkRequestStatusHistory> validatedHistories,
                              String lastValidStatus,
                              Integer lastValidSerial,
                              boolean dummyWorkflowNeeded,
                              boolean closed) {
            this.workOrderId = workOrderId;
            this.dummyWorkflowNeeded = dummyWorkflowNeeded;
            this.validatedHistories = validatedHistories;
            this.lastValidStatus = lastValidStatus;
            this.lastValidSerial = lastValidSerial;
            this.closed = closed;
        }

        public String getWorkOrderId() {
            return this.workOrderId;
        }

        public boolean isDummyWorkflowNeeded() {
            return this.dummyWorkflowNeeded;
        }

        public boolean isClosed() {
            return this.closed;
        }

        public List<LegacyWorkRequestStatusHistory> getValidatedHistories() {
            return this.validatedHistories;
        }

        public String getLastValidStatus() {
            return this.lastValidStatus;
        }

        public Integer getLastValidSerial() {
            return this.lastValidSerial;
        }

    }


    // Inner Class (Comparator) for sorting
    private static class LegacyWorkRequestHistoryComparator implements Comparator<LegacyWorkRequestStatusHistory> {
        public int compare(LegacyWorkRequestStatusHistory h1, LegacyWorkRequestStatusHistory h2) {
            return new CompareToBuilder()
                    .append(h1.isCurrentStatus, h2.isCurrentStatus)
                    .append(h1.statusHistorySerial, h2.statusHistorySerial).toComparison();
        }
    }


    // Inner Static Class for Legacy Work Request Status (used in static map)
    private static class LegacyWorkRequestStatus {
        private List<String> allowedPreviousStatuses;

        public LegacyWorkRequestStatus(List<String> allowedPreviousStatuses) {
            this.allowedPreviousStatuses = allowedPreviousStatuses;
        }

        public List<String> getAllowedPreviousStatuses() {
            return this.allowedPreviousStatuses;
        }

    }

}
