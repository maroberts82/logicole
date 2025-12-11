package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.List;
import java.util.stream.Collectors;

public enum EWorkLocation {

    IN_SHOP("In Shop"),
    ON_SITE("On Site"),
    WITH_VENDOR("With Vendor");

    protected static List<String> displayTextList = null;

    public final String displayText;

    EWorkLocation(String displayText) {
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
