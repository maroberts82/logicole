package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;

public enum EStockOwnership {
    CUSTOMER("Customer"),
    LOGISTICS("Logistics"),
    OTHER("Other");

    public final String displayText;

    EStockOwnership(String displayText) {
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
        for (EStockOwnership item : EStockOwnership.values()) {
            returnList.add(item.getDisplayText());
        }
        return returnList;
    }
}
