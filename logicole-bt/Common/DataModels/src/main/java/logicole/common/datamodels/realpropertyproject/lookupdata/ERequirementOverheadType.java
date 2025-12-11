package logicole.common.datamodels.realpropertyproject.lookupdata;

import com.fasterxml.jackson.annotation.JsonValue;

public enum ERequirementOverheadType {
    CONTINGENCY("Contingency"),
    PLANNING("Planning and Design"),
    SUPERVISION("Supervision, Inspection & Overhead");

    public final String displayText;

    ERequirementOverheadType(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }
}