package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;

public enum ELevelingType {
    SYSTEM("System"),
    MANUAL("Manual"),
    NON_STOCKED("Non-Stocked");

    public final String displayText;

    ELevelingType(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }

    public String getDisplayText() {
        return displayText;
    }

    public static List<String> getDisplayTextList() {
        List<String> returnList = new ArrayList<>();
        for (ELevelingType item : ELevelingType.values()) {
            returnList.add(item.getDisplayText());
        }
        return returnList;
    }
}
