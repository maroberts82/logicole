package logicole.common.datamodels.maintenance.plan;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EMaintenanceIntervalType {
    INSPECTION("Inspection"),
    PREVENTATIVE_MAINTENANCE("Preventative Maintenance"),
    CALIBRATION("Calibration"),
    SCHEDULED_PARTS_REPLACEMENT("Scheduled Parts Replacement");

    public final String displayText;

    EMaintenanceIntervalType(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }
}
