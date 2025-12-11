package logicole.common.datamodels.space.lookupdata;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EFillPattern {
    NONE(""),
	PATTERN1("Pattern-1"),
	PATTERN2("Pattern-2"),
	PATTERN3("Pattern-3"),
	PATTERN4("Pattern-4"),
    PATTERN5("Pattern-5"),
    PATTERN6("Pattern-6"),
    PATTERN7("Pattern-7"),
    PATTERN8("Pattern-8");

    public final String displayText;

    EFillPattern(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }
}
