package logicole.common.datamodels.equipment.workflow.process;

public enum EReviewStatus {
    NEW("New"),
    PENDING("Pending"),
    HOLD("Hold"),
    RECALLED("Recalled"),
    REWORK("Rework"),
    SKIPPED("Skipped"),
    SUBMITTED("Submitted");

    public final String displayText;

    EReviewStatus(String displayText) {
        this.displayText = displayText;
    }

    @Override
    public String toString() {
        return this.displayText;
    }
}