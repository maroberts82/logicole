package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EPickListStatus {
    GENERATED("Generated"),
    PARTIALLY_CONFIRMED("PartiallyConfirmed"),
    CONFIRMED("Confirmed");

    public final String displayText;

    EPickListStatus(String displayText) {this.displayText = displayText; }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }

    public String getDisplayText() {
        return displayText;
    }
}
