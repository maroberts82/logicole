package logicole.common.datamodels.equipment.workflow.state;

public enum EStateNameEnum {
    UNSUBMITTED("UNSUBMITTED"),
    ACTIVE("ACTIVE"),
    HOLD("HOLD"),
    COMPLETED("COMPLETED");

    public final String displayText;

    EStateNameEnum(String displayText) {
        this.displayText = displayText;
    }

    @Override
    public String toString() {
        return this.displayText;
    }
}
