package logicole.common.datamodels.finance.purchasecard;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EReconciliationState {
    OPEN("Open"),
    PARTIAL("Partial"),
    DISPUTE("Dispute"),
    COMPLETE("Complete"),
    ;

    public final String displayText;

    EReconciliationState(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getDisplayText() {
        return displayText;
    }
}
