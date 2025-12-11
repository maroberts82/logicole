package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;

public enum EValuationMethod {
    MAC("Moving Average Cost"),
    NAC("Next Acquisition Cost");

    public final String displayText;

    EValuationMethod(String displayText) {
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
        for (EValuationMethod item : EValuationMethod.values()) {
            returnList.add(item.getDisplayText());
        }
        return returnList;
    }

}
