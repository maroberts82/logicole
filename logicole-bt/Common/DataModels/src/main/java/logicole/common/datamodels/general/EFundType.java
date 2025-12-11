package logicole.common.datamodels.general;

public enum EFundType {
    PROJECT("Project"),
    EXPENSE("Expense");

    public final String displayText;

    EFundType(String displayText) {
        this.displayText = displayText;
    }

}
