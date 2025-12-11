package logicole.common.datamodels.finance.purchasecard;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EPurchaseCardType {
    PURCHASE_CARD("Purchase Card"),
    PURCHASE_REQUEST_CARD("Purchase Request Card");
    public final String displayText;

    EPurchaseCardType(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }
}
