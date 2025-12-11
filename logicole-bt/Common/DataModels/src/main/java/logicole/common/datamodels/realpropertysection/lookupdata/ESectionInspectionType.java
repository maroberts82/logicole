package logicole.common.datamodels.realpropertysection.lookupdata;

import com.fasterxml.jackson.annotation.JsonValue;

public enum ESectionInspectionType{
    DIRECTRATING("Direct Rating"),
    DISTRESSSURVEY("Distress Survey");

    public final String displayText;

    ESectionInspectionType(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }

}

