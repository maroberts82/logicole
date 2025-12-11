package logicole.common.datamodels.maintenance;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public enum EMaintenanceDomain {
    REAL_PROPERTY("Real Property"),
    MEDICAL_EQUIPMENT("Medical Equipment");

    private static List<String> displayTextList = new ArrayList<>();

    public final String displayText;

    EMaintenanceDomain(String displayText) {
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
