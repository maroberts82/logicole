package logicole.common.datamodels.maintenance.procedure;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public enum ETaskType {
    INSPECTION("Inspection"),
    PREVENTIVE_MAINTENANCE("Preventive Maintenance"),
    CALIBRATION("Calibration"),
    SCHEDULED_PARTS_REPLACEMENT("Scheduled Parts Replacement"),
    ACCEPTANCE_INSPECTION("Acceptance Inspection"),
    ACCEPTANCE_CALIBRATION("Acceptance Calibration");

    private static List<String> displayTextList = new ArrayList<>();

    public final String displayText;

    ETaskType(String displayText) {
        this.displayText = displayText;
    }

    public static List<String> getDisplayTextList() {
        if (displayTextList.isEmpty()) {
            displayTextList = java.util.Arrays.stream(values())
                    .map(v -> v.displayText)
                    .collect(Collectors.toList());
        }
        return displayTextList;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }
}
