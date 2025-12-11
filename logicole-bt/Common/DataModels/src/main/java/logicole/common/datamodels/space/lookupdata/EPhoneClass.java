package logicole.common.datamodels.space.lookupdata;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EPhoneClass {

    NONE(""),
    CLASS_A1("A-1 / Long Distance/DSN/FTS 2000"),
    CLASS_A2("A-2 / Long Distance/Routine DSN"),
    CLASS_A3("A-3 / PBX/Local Commercial Area Only"),
    CLASS_C("C / On-Base Lines Only"),
    CLASS_D("D / Fire/Guard/Crash Alarm Only");

    public final String displayText;

    EPhoneClass(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }
}
