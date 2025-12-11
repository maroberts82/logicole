package logicole.common.datamodels.workorder;

public enum EWorkflowActionName {
    OPEN("Open"),
    SEND_FOR_REVIEW("Send for Review"),
    COMPLETE("Complete"),
    CANCEL("Cancel"),
    ACCEPT("Accept"),
    ASSIGN("Assign"),
    SEND_FOR_APPROVAL("Send for Approval"),
    APPROVE("Approve"),
    SEND_FOR_FUNDS_APPROVAL("Send for Funds Approval"),
    FUNDS_APPROVED("Funds Approved"),
    SEND_FOR_VALIDATION("Send for Validation"),
    VALIDATED("Validated"),
    DEFER("Defer"),
    UNDEFER("Un-Defer"),
    CONVERT_TO_REQUIREMENT("Convert to Requirement"),
    ASSIGN_TO_PROJECT("Assign to Project"),
    REJECT("Reject"),
    QUALITY_CONTROL_PASS("Pass"),
    QUALITY_CONTROL_FAIL("Fail"),
    QUALITY_CONTROL_NOT_PERFORMED("Not Performed"),
    QUALITY_CONTROL_NOT_REQUIRED("Not Required"),
    QUALITY_ASSURANCE_PASS("Pass"),
    QUALITY_ASSURANCE_FAIL("Fail"),
    QUALITY_ASSURANCE_NOT_PERFORMED("Not Performed"),
    QUALITY_ASSURANCE_NOT_REQUIRED("Not Required"),
    ELEVATE_PRIORITY("Elevate Priority"),
    DOWNGRADE_PRIORITY("Downgrade Priority"),
    AWAITING_PARTS("Awaiting Parts"),
    PARTS_RECEIVED("Parts Received"),
    PARTS_CANCELLED("Parts Cancelled"),
    PREVENTATIVE_MAINTENANCE_DEFERRED("Preventative Maintenance Deferred"),
    UNABLE_TO_LOCATE("Unable To Locate"),
    SEND_TO_WORK_CONTROL("Send to Work Control"),
    SEND_FOR_SCHEDULING("Send For Scheduling"),
    SEND_FOR_SERVICE_ORDER("Send For Service Order"),
    SEND_FOR_CONTRACT_AGENCY_APPROVAL("Send For Contract Agency Approval"),
    NOTICE_TO_PROCEED("Notice To Proceed"),
    REWORK("Rework"),
    HOLD("Hold"),
    RESUME("Resume"),
    APPROVE_WORK("Approve Work"),
    REQUEST_CANCEL("Request Cancel"),
    CANCEL_WORK("Cancel Work"),
    CANCEL_SERVICE_REQUEST("Cancel Service Request"),
    UNASSIGN("Unassign"),
    CLOSE("Close"),
    SET_WORK_IN_PROGRESS("Set Work In Progress");

    public final String displayText;

    EWorkflowActionName(String displayText) {
        this.displayText = displayText;
    }
}
