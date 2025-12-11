package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;

public enum EInventoryRecordStatus {
    ACTIVE("Active"),
    INACTIVE("Inactive");

    public final String displayText;

    EInventoryRecordStatus(String displayText) {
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
        for (EInventoryRecordStatus item : EInventoryRecordStatus.values()) {
            returnList.add(item.getDisplayText());
        }
        return returnList;
    }
}
