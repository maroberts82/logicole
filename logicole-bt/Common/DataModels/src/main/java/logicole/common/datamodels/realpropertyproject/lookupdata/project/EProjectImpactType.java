package logicole.common.datamodels.realpropertyproject.lookupdata.project;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EProjectImpactType {
    COMMUNICATION("Communication"),
    CONSTALTER("CONST/ALTER"),
    ELECTRICAL("Electrical"),
    HVAC("HVAC"),
    MEDICALGAS("Medical Gas"),
    OTHER("Other"),
    RELOCATION("Relocation"),
    UTILITYOUTAGE("Utility Outage"),
    WATER("Water");

    public final String displayText;

    EProjectImpactType(String displayText) {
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
