package logicole.common.datamodels.realpropertyproject.lookupdata;

import com.fasterxml.jackson.annotation.JsonValue;

public enum ERequirementProgramDesignStatus {
    PERCENT35("35%"),
    PERCENT50("50%"),
    PERCENT100("100%"),
    FINAL("Final"),
    OTHER("Other"),
    NONE("None");

    public final String displayText;

    ERequirementProgramDesignStatus(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }

    @Override
    public String toString() {
        return this.displayText;
    }
}
