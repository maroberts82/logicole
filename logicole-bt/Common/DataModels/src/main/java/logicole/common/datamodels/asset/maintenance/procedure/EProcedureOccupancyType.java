package logicole.common.datamodels.asset.maintenance.procedure;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public enum EProcedureOccupancyType {

    AMBULATORY_HEALTHCARE("Ambulatory Healthcare"),
    BUSINESS("Business"),
    HEALTHCARE("Healthcare"),
    NONE("None");

    private static List<String> displayTextList = new ArrayList<>();

    public final String displayText;

    EProcedureOccupancyType(String displayText) {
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

    public static EProcedureOccupancyType fromValue(String v) {
        for (EProcedureOccupancyType e : EProcedureOccupancyType.values()) {
            if (e.displayText.equals(v)) {
                return e;
            }
        }
        throw new IllegalArgumentException(String.format("Invalid value %s cannot be converted into EProcedureOccupancyType", v));
    }

}
