package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public enum EWorkOrderCostType {

    ACTUAL("Actual"),
    QUALITY_CONTROL_REWORK("Quality Control Rework"),
    QUALITY_ASSURANCE_REWORK("Quality Assurance Rework"),
    FINAL_ACCEPTANCE_REWORK("Final Acceptance Rework");

    private static List<String> displayTextList = new ArrayList<>();

    public final String displayText;

    EWorkOrderCostType(String displayText) {
        this.displayText = displayText;
    }

    public static List<String> getDisplayTextList() {
        if (displayTextList.isEmpty()) {
            displayTextList = java.util.Arrays.stream(values())
                                              .map(v -> v.displayText)
                                              .collect(Collectors.toUnmodifiableList());
        }
        return displayTextList;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }

}
