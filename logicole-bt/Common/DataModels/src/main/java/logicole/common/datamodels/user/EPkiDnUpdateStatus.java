package logicole.common.datamodels.user;

public enum EPkiDnUpdateStatus {
    ACTIVE("Active"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    public final String displayText;

    EPkiDnUpdateStatus(String displayText) {
        this.displayText = displayText;
    }

    @Override
    public String toString() {
        return this.displayText;
    }

}
