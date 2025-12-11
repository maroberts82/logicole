package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonValue;

public enum ECalendarType {
    DAYS("Days"),
    MONTHS("Months"),
    YEARS("Years");

    public final String displayText;

    ECalendarType(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }
}
