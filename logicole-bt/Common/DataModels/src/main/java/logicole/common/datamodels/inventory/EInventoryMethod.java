package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;

public enum EInventoryMethod {
    ORDER_QTY("Order Qty"),
    SHELF_COUNT("Shelf Count");

    public final String displayText;

    EInventoryMethod(String displayText) {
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
        for (EInventoryMethod item : EInventoryMethod.values()) {
            returnList.add(item.getDisplayText());
        }
        return returnList;
    }
}
