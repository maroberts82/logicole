package logicole.common.datamodels.finance.output.request;

import java.util.List;

public enum EFinanceOutputRequestType {
    OBLIGATION("Obligation"),
    EXPENSE("Expense"),
    DUE_IN_RECEIPT("Receipt");

    private static List<String> displayTextList = null;

    public final String displayText;

    EFinanceOutputRequestType(String displayText) {
        this.displayText = displayText;
    }


    public static EFinanceOutputRequestType fromString(String displayText) {
        for (EFinanceOutputRequestType item : EFinanceOutputRequestType.values()) {
            if (item.displayText.equalsIgnoreCase(displayText)) {
                return item;
            }
        }
        throw new IllegalArgumentException("No constant with text " + displayText + " found");
    }


    @Override
    public String toString() {
        return this.displayText;
    }
}