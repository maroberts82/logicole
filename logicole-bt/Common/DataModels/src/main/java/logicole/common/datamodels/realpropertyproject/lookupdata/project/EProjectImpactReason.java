package logicole.common.datamodels.realpropertyproject.lookupdata.project;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EProjectImpactReason {
    OTHER("Other"),
    PERFORMANCEOFWORK("Performance of Work"),
    RELOCATION("Relocation"),
    UTILITYOUTAGE("Utility Outage");

    public final String displayText;

    EProjectImpactReason(String displayText) {
        this.displayText = displayText;
    }

    @Override
    public String toString() {
        return this.displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }
}
