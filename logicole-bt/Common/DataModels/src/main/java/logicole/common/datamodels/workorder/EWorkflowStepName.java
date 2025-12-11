package logicole.common.datamodels.workorder;

public enum EWorkflowStepName {
    START("Start", 0),
    SCHEDULED("Scheduled", 0),
    IN_PROGRESS("In Progress", 1),
    REVIEW("Review", 2),
    QUALITY_CONTROL("Quality Control", 3),
    QUALITY_ASSURANCE("Quality Assurance", 4),
    FINAL_ACCEPTANCE("Final Acceptance", 5),
    CLOSED("Closed", 6),
    SUBMITTED("Submitted", 0),
    COMPLETE("Complete", 2);

    public final String displayText;
    public final Integer position;

    EWorkflowStepName(String displayText, Integer position) {
        this.displayText = displayText;
        this.position = position;
    }
}
