package logicole.common.datamodels.realpropertyproject.workflow;

public enum EProjectWorkflowStepName {
    CREATION("Creation", 0),
    IN_PROGRESS("In Progress", 1),
    COMPLETION("Completion", 2),
    CANCELLATION("Cancellation", 3),
    CLOSE("Closed", 4);

    public final String displayText;
    public final Integer position;

    EProjectWorkflowStepName(String displayText, Integer position) {
        this.displayText = displayText;
        this.position = position;
    }
}
