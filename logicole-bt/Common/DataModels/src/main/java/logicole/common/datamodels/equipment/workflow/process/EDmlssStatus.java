package logicole.common.datamodels.equipment.workflow.process;

public enum EDmlssStatus {
    SENT_TO_DMLSS("Sending to DMLSS"),
    SENT_TO_PRIORITIZATION("Awaiting Prioritization"),
    CANCELLED_AT_PRIORITIZATION("Cancelled at Prioritization"),
    REJECTED_BY_DMLSS("Rejected by DMLSS"),
    FAILED_BY_DMLSS("Failed to reach DMLSS"),
    RECEIVED_BY_DMLSS("Accepted by DMLSS"),
    UNKNOWN("Unknown response from DMLSS");

    public final String displayText;

    EDmlssStatus(String displayText) {
        this.displayText = displayText;
    }

    @Override
    public String toString() {
        return displayText;
    }
}
