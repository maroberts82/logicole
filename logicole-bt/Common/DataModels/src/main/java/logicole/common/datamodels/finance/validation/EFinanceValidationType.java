package logicole.common.datamodels.finance.validation;

public enum EFinanceValidationType {
    GROUP("Group"),
    ITEM("Item");

    public final String displayText;

    EFinanceValidationType(String displayText) {
        this.displayText = displayText;
    }

    @Override
    public String toString() {
        return this.displayText;
    }

}
