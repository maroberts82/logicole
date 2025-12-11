package logicole.common.datamodels.communications.translationrequests;

import logicole.common.general.util.string.StringUtil;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum ERequestType {
    ORDER("Order", "ORDER"),
    OBLIGATION("Obligation", "Obligation"),
    EXPENSE("Expense", "Expense"),
    GFEBS("GFEBS", "GFEBS"),
    STATUS("Status", "Status"),
    DUE_IN_RECEIPT("Receipt", "Due-In"),
    CMMS("CMMS", "CMMS"),
    REAL_PROPERTY("Real Property", "Real Property");

    private static List<String> displayTextList = null;

    public final String displayText;
    public final String legacyValue;

    ERequestType(String displayText, String legacyValue) {
        this.displayText = displayText;
        this.legacyValue = legacyValue;
    }

    // Get a list of displayText values but filter out Real Property.
    public static List<String> getDisplayTextList() {
        if (displayTextList == null) {
            displayTextList = Arrays.stream(values())
                    .map(v -> v.displayText)
                    .collect(Collectors.toList())
                    .stream()
                    .sorted()
                    .filter(s -> !StringUtil.safeEqualsIgnoreCase(s, REAL_PROPERTY.displayText))
                    .collect(Collectors.toUnmodifiableList());
        }
        return displayTextList;
    }

    public static ERequestType fromString(String displayText) {
        for (ERequestType item : ERequestType.values()) {
            if (item.displayText.equalsIgnoreCase(displayText)) {
                return item;
            }
        }
        throw new IllegalArgumentException("No constant with text " + displayText + " found");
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