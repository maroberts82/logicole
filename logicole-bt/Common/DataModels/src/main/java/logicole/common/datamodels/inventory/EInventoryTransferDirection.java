package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;

public enum EInventoryTransferDirection {

    IN("In"),
    OUT("Out"),
    IN_AND_OUT("In and Out");

    public final String displayText;

    EInventoryTransferDirection(String displayText) {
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
        for (EInventoryTransferDirection item : EInventoryTransferDirection.values()) {
            returnList.add(item.getDisplayText());
        }
        return returnList;
    }
}
