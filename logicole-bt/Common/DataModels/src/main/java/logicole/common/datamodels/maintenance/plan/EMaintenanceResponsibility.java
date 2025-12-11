package logicole.common.datamodels.maintenance.plan;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EMaintenanceResponsibility {
    CALIBRATION_LAB("Calibration Lab"),
    CONTRACT("Contract"),
    DEPOT("Depot"),
    GENERAL_SUPPORT("General Support"),
    INTERMEDIATE_DS("Intermediate DS"),
    OPERATOR("Operator"),
    ORGANIZATIONAL_UNIT("Organizational/Unit"),
    OTHER("Other");

    public final String displayText;

    EMaintenanceResponsibility(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }
}
