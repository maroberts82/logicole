package logicole.common.datamodels.order.order;

public enum EOrderStatus {
    OPEN("Open"),
    RECEIVED("Received"),
    CANCELLED("Canceled"),
    UNKNOWN("Unknown");

    public final String displayText;

    EOrderStatus(String displayText) {
        this.displayText = displayText;
    }
}
