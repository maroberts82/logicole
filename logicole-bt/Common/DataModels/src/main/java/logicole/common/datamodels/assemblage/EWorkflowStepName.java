package logicole.common.datamodels.assemblage;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EWorkflowStepName {
    DRAFT("Draft", 0),
    PENDING_APPROVAL("Pending Approval", 1),
    APPROVED("Approved", 2),
    PUBLISH("Publish", 3);

    public final String displayText;
    public final Integer position;

    EWorkflowStepName(String displayText, Integer position) {
        this.displayText = displayText;
        this.position = position;
    }
    
	@JsonValue
    public String getJsonValue() {
        return displayText;
    }
}
