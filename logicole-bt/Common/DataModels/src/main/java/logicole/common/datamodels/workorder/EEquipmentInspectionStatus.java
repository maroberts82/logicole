package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public enum EEquipmentInspectionStatus {

    PASSED("Passed"),
    FAILED("Failed"),
    UNDETERMINED("Undetermined");

    public final String displayText;

    private static List<String> displayTextList = new ArrayList<>();

    EEquipmentInspectionStatus(String displayText) {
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
