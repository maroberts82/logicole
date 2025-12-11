package logicole.common.datamodels.general.customfield;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public enum ECustomFieldType {
    STRING("String"),
    DATE("Date"),
    INTEGER("Integer"),
    CURRENCY("Currency");

    private static List<String> displayTextList = null;

    public final String displayText;

    ECustomFieldType(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }

    public static List<String> getDisplayTextList() {
        if (displayTextList == null) {
            displayTextList = java.util.Arrays.stream(values())
                                              .map(v -> v.displayText)
                                              .collect(Collectors.toList());
        }
        return displayTextList;
    }

}
