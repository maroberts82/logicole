package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonValue;

public enum ERiskLevel {
    HIGH_RISK(1, "High Risk"),
    MEDIUM_RISK(2, "Medium Risk"),
    LOW_RISK(3, "Low Risk"),
    NO_SIGNIFICANT_RISK(4, "No Significant Risk");

    public final String displayText;
    public final Integer code;

    ERiskLevel(Integer code, String displayText) {
        this.code = code;
        this.displayText = displayText;
    }

    @JsonValue
    public String getDisplayText() {
        return displayText;
    }
}
