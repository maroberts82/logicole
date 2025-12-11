package logicole.common.datamodels.asset.classification;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public enum EManufacturerContactType {
    PARTS("Parts"),
    SALES("Sales"),
    SERVICE("Service"),
    OTHER("Other");

    public final String displayText;

    private static List<String> displayTextList = new ArrayList<>();

    EManufacturerContactType(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }

    public static List<String> getDisplayTextList() {
        if (displayTextList.isEmpty()){
            displayTextList = java.util.Arrays.stream(values())
                    .map(v -> v.displayText)
                    .collect(Collectors.toList());
        }
        return displayTextList;
    }
}
