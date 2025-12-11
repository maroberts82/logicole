package logicole.common.datamodels.finance;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EFundingCategoryStatus {
    ACTIVE("Active"),
    INACTIVE("Inactive");

    public final String displayText;

    EFundingCategoryStatus(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getDisplayText() {
        return displayText;
    }
}
