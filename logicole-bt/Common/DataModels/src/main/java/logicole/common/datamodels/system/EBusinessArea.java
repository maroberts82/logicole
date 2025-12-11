package logicole.common.datamodels.system;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public enum EBusinessArea {
    ANY("Any"),
    EQUIP_MNG("Equipment Management"),
    REAL_PROPERTY_PROJECTS("Real Property Projects"),
    REAL_PROPERTY_REQUIREMENTS("Real Property Requirements"),
    REAL_PROPERTY_SECTIONS("Real Property Sections"),
    SPACE_ROOMS("Rooms and Spaces"),
    WORK_ORDERS("Work Orders");

    private static List displayTextList = null;

    public final String displayText;

    EBusinessArea(String displayText) {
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

    //TODO:  The use of this method should be investigated and most likely removed such that the entire method can be removed.  We should
    // not be relying on the displayText of an enumeration to identify the enumeration.
    public static EBusinessArea fromString(String displayText) {
        for (EBusinessArea item : EBusinessArea.values()) {
            if (item.displayText.equalsIgnoreCase(displayText)) {
                return item;
            }
        }
        throw new IllegalArgumentException("No constant with text " + displayText + " found");
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }
}
