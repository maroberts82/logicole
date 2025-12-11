package logicole.common.datamodels.realpropertyproject.workflow;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EProjectWorkflowActionName {
	START("Project Created"),
	SEND_FOR_FUNDS_APPROVAL("Begin Project"),
    CANCEL("Cancel Project"),
    COMPLETE("Send for completion"),
    HOLD("Hold"),
    RESUME("Resume"),
    ACCEPT("Accept"),
    REJECT("Reject"),
	FUNDS_REQUESTED("Funds Requested"),
	FUNDS_PROGRAMMED("Funds Programmed");

    public final String displayText;

    EProjectWorkflowActionName(String displayText) {
        this.displayText = displayText;
    }

	@JsonValue
    public String getJsonValue() {
        return displayText;
    }
}
