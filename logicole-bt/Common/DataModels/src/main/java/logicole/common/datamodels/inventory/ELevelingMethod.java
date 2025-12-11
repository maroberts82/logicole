package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;

public enum ELevelingMethod {
    DAYS_OF_STOCK("Days of Stock"),
    WILSON_EOQ("Wilson EOQ"),
    STD_ALGORITHM("STD Algorithm");

    public final String displayText;

    ELevelingMethod(String displayText) {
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
        for (ELevelingMethod item : ELevelingMethod.values()) {
            returnList.add(item.getDisplayText());
        }
        return returnList;
    }
}
