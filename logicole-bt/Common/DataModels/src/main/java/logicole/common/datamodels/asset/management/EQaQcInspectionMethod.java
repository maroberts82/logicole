package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public enum EQaQcInspectionMethod {
    AUTOMATIC("Automatic"),
    RANDOM("Random");

    private static List<String> displayTextList = null;

    public final String displayText;

    EQaQcInspectionMethod(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }

    public static List<String> getDisplayTextList() {
        if (displayTextList == null) {
            displayTextList = java.util.Arrays.stream(values())
                                              .map(v -> v.displayText)
                                              .collect(Collectors.toUnmodifiableList());
        }
        return displayTextList;
    }
}