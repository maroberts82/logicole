package logicole.common.datamodels.asset.management.dropDownFeeders;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.List;
import java.util.stream.Collectors;

public enum EMedicalEquipmentLoanToType {
    EXTERNAL_ORGANIZATION("External Organization", true),
    GFE("Government-Furnished Equipment", true),
    INDIVIDUAL("Individual", true),
    INTERNAL_ORGANIZATION("Internal Organization", true);

    public final String displayText;
    public final boolean isActive;

    private static List<String> displayTextList = null;

    EMedicalEquipmentLoanToType(String displayText, boolean isActive) {
        this.isActive = isActive;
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

    public static List<String> getActiveDisplayTextList() {
        if (displayTextList == null) {
            displayTextList = java.util.Arrays.stream(values())
                    .filter(i -> i.isActive)
                    .map(v -> v.displayText)
                    .collect(Collectors.toUnmodifiableList());
        }
        return displayTextList;
    }
}
