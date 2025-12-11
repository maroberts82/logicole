package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.List;
import java.util.stream.Collectors;

public enum EAssignmentReason {
    OBTAIN_COST_ESTIMATE("Obtain Cost Estimate"),
    PROJECT_DOCUMENTATION("Project Documentation"),
    PERFORMANCE_OF_WORK("Performance Of Work"),
    COORDINATION("Coordination"),
    DESIGN("Design"),
    FUNDABLE_ESTIMATE("Fundable Estimate"),
    REASON_REQUIRED("Reason Required");

    public final String displayText;

    private static List<String> displayTextList = null;

    EAssignmentReason(String displayText) {
        this.displayText = displayText;
    }

    public static List<String> getDisplayTextList() {
        if (displayTextList == null) {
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
