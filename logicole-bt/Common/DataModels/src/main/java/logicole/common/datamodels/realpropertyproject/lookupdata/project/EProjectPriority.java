package logicole.common.datamodels.realpropertyproject.lookupdata.project;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EProjectPriority {
    PRIORITY_1("1 (< 1 YR)"),
    PRIORITY_2("2 (1-2 YRS)"),
    PRIORITY_3("3 (2-5 YRS)"),
    PRIORITY_4("4 (5-10 YRS)"),
    PRIORITY_5("5 (10+ YRS)");

    public final String displayText;

    EProjectPriority(String displayText) { this.displayText = displayText; }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }
}
