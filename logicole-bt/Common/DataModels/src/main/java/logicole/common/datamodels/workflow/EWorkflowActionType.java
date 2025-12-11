package logicole.common.datamodels.workflow;

public enum EWorkflowActionType {
    SUCCESS("Success"),
    ERROR("Error"),
    COMPLETE("Complete"),
    CANCEL("Cancel");

    public final String displayText;

    EWorkflowActionType(String displayText) {
        this.displayText = displayText;
    }

}
