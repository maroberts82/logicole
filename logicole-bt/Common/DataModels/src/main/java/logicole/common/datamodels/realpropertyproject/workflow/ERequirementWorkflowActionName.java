package logicole.common.datamodels.realpropertyproject.workflow;

import com.fasterxml.jackson.annotation.JsonValue;

public enum ERequirementWorkflowActionName {
	APPROVE("Approve"),
    CANCEL("Cancel Requirement"),
    DENY ("Deny"),
	HIGHER_APPROVAL("Higher Level Approval Needed"),
    HOLD("Hold"),
	RESUME("Resume"),
	RETRACT("Retract"),
	REWORK("Rework"),
	SUBMIT("Submit for Approval"),
	ACCEPT("Accept"),
	REJECT("Reject"),
	CREATE ("Requirement Created"),
	CREATE_FROM_WORKORDER("Requirement Created From Work Order"),
	UNLINK_FROM_WORKORDER("Unlink from Work Order"),

	ASSIGN_TO_PACKAGE("Assign to Package"),
	ASSIGN_TO_PROJECT("Assign to Project"),
	ASSIGN_TO_WORKORDER("Assign to Work Order"),
	UNASSIGN_FROM_PACKAGE("Unassign from Package"),
	UNASSIGN_FROM_PROJECT("Unassign from Project"),
	UNASSIGN_FROM_WORKORDER("Unassign from Work Order"),
	CLOSED_BY_PACKAGE("Closed by Package"),
	CLOSED_BY_PROJECT("Closed by Project"),
	CLOSED_BY_WORKORDER("Closed by Work Order"),
	
	SME_REVIEW("SME Coordination Review"),
	SRM_REVIEW("SRM Program Manager Review"),
	LOCAL_FAC_SUSTAINMENT("Local Facility Sustainment Board"),
	FAC_SUSTAINMENT("Facility Sustainment Board"),
	WORK_INDUCTION("Work Induction Board"),
	DEFERRED("Deferred"),
	CONCUR("Concur"),
	PROJECT_MGT_PLANNING("Project Management Planning"),
	FUNDS_REQUESTED("Funds Requested"),
	FUNDS_PROGRAMMED("Funds Programmed"),
	CONTRACTING("Contracting"),
	AWARDED("Awarded");
	    
    public final String displayText;

    ERequirementWorkflowActionName(String displayText) {
        this.displayText = displayText;
    }

	@JsonValue
    public String getJsonValue() {
        return displayText;
    }
}
