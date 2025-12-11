package logicole.common.datamodels.finance;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EFundingNodeType {
    PROJECT("Project"),
    EXPENSE("Expnese");

    public final String displayText;

    EFundingNodeType(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }

}
