package logicole.common.datamodels.finance.purchasecard;

public enum EPurchaseCardCategoryCode {
    // TODO: Does G mean GENERAL_LEDGER?  Are there any other Codes
    GENERAL_LEDGER("G");

    public final String displayText;
    EPurchaseCardCategoryCode(String displayText) {
        this.displayText = displayText;
    }
}
