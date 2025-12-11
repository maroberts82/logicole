package logicole.common.datamodels.assemblage;

public enum EWorkflowActionName {
    SENT_FOR_APPROVAL("Sent for Approval"),
    APPROVED("Approved"),
    REJECTED("Rejected");

    public final String displayText;

    EWorkflowActionName(String displayText) {
        this.displayText = displayText;
    }
}
