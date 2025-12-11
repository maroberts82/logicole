package logicole.common.datamodels.realpropertyproject.workflow;

import com.fasterxml.jackson.annotation.JsonValue;

public enum ERequirementWorkflowStepName {
    CREATION("Creation", 0),
    SITE("Site", 1),
    SERVICE("Service", 2),
    AGENCY("Agency", 3),
    APPROVED("Approved", 4),
    ASSIGNED("Assigned", 5),
    CLOSED("Closed", 6);

    public final String displayText;
    public final Integer position;

    ERequirementWorkflowStepName(String displayText, Integer position) {
        this.displayText = displayText;
        this.position = position;
    }
    
	@JsonValue
    public String getJsonValue() {
        return displayText;
    }
}
