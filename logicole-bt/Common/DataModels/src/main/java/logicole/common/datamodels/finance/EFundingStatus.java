package logicole.common.datamodels.finance;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EFundingStatus {
    ACTIVE("Active"),
    CLOSED("Closed"),
    EXPIRED("Expired"),
    RETIRED("Retired");

    public final String displayText;

    EFundingStatus(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }

}
