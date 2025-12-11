package logicole.common.datamodels.realpropertyproject.lookupdata.project;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EProjectAssignmentReason {
    COORDINATION("Coordination"),
    DESIGN("Design"),
    FUNDABLEESTIMATE("Fundable Estimate"),
    OBTAINCOSTESTIMATE("Obtain Cost Estimate"),
    PERFORMANCEOFWORK("Performance of Work"),
    PROJECTDOCUMENTATION("Project Documentation");

    public final String displayText;

    EProjectAssignmentReason(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }
}
