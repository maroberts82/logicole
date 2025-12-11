package logicole.common.datamodels.communications.audit;

import java.util.ArrayList;
import java.util.List;

public enum EDirectionType {
    INBOUND("Inbound"),
    OUTBOUND("Outbound");

    private final String displayText;

    EDirectionType(String displayText) {
        this.displayText = displayText;
    }

    public static List<String> getDisplayTextList() {
        List<String> returnList = new ArrayList<>();
        for (EDirectionType item : EDirectionType.values()) {
            returnList.add(item.getDisplayText());
        }
        return returnList;
    }

    public static EDirectionType fromString(String diplayText) {
        for (EDirectionType item : EDirectionType.values()) {
            if (item.displayText.equalsIgnoreCase(diplayText)) {
                return item;
            }
        }
        throw new IllegalArgumentException("No constant with text " + diplayText + " found");
    }

    public boolean equalsName(String otherName) {
        return displayText.equals(otherName);
    }

    @Override
    public String toString() {
        return this.displayText;
    }

    public String getDisplayText() {
        return toString();
    }
}
