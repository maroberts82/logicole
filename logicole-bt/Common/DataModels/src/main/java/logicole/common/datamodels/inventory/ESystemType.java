package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;

public enum ESystemType {
    STORAGE("Storage"),
    LOG("Log"),
    CUSTOMER("Customer");

    public final String displayText;

    ESystemType(String displayText) {this.displayText = displayText;}

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }

    public String getDisplayText() {
        return displayText;
    }

    public static List<String> getDisplayTextList() {
        List<String> returnList = new ArrayList<>();
        for (ESystemType item : ESystemType.values()) {
            returnList.add(item.getDisplayText());
        }
        return returnList;
    }


}
