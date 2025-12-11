package logicole.common.datamodels.realpropertyproject.lookupdata.project;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EProjectPriorityType {
    MTF("MTF"),
    BUMED("BUMED"),
    HSO("HSO"),
    HSSA("HSSA"),
    LEADAGENT("Lead Agent"),
    MAJCOM("MAJCOM"),
    MEDCOM("MEDCOM");

    public final String displayText;

    EProjectPriorityType(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }
}

