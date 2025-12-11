package logicole.common.datamodels.finance;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EFundingNodeUsage {
    ASSEMBLAGE("Assemblage"),
    PURCHASE_CARD("Purchase Card"),
    PHARMACY("Pharmacy"),
    NON_PHARMACY("Non-Pharmacy");

    public final String displayText;

    EFundingNodeUsage(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }

}
