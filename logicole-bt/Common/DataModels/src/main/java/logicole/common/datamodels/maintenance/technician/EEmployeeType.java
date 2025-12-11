package logicole.common.datamodels.maintenance.technician;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EEmployeeType {
    LOCAL_NATIONAL("Local National"),
    CIVILIAN("Civilian"),
    MILITARY("Military"),
    CONTRACTOR("Contractor");

    public final String displayText;

    EEmployeeType(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }
}
