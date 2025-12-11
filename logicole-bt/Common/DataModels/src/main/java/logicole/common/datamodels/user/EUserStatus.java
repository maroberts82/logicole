package logicole.common.datamodels.user;

public enum EUserStatus {

    ACTIVE("ACTIVE"),
    DELETED("DELETED"),
    DENIED("DENIED"),
    EXPIRED("EXPIRED"),
    INACTIVE("INACTIVE"),
    LOCKED("LOCKED"),
    RELOCKED("RELOCKED"),
    PENDING("PENDING"),
    REJECTED("REJECTED"),
    CANCELLED("CANCELLED"),
    SUSPENDED("SUSPENDED");

    public final String displayText;

    EUserStatus(String displayText) {
        this.displayText = displayText;
    }
}
