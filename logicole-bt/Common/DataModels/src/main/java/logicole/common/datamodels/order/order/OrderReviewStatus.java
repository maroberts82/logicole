package logicole.common.datamodels.order.order;

public enum OrderReviewStatus {
    SUBMITTED("Submitted"),
    PENDING("Pending"),
    REJECTED("Rejected"),
    CANCELLED("Cancelled");

    public final String displayText;

    OrderReviewStatus(String displayText) {
        this.displayText = displayText;
    }
}
