package logicole.common.datamodels.equipment.workflow.process;

import java.util.Arrays;

public enum EWorkflowLevelStatus {
    NEW("New"),
    ACTIVE("Active"),
    APPROVED("Approved"),
    CANCELLED("Cancelled"),
    RETRACTED("Retracted"),
    FORCEDUP("ForcedUp"),
    HOLD("Hold"),
    REACTIVATED("Reactivated"),
    REJECTED("Rejected"),
    RESUBMITTED("Resubmitted"),
    REWORK("Rework"),
    SKIPPED("Skipped");

    public final String displayText;

    EWorkflowLevelStatus(String displayText) {
        this.displayText = displayText;
    }

    public String toString() {
        return this.displayText;
    }

    public static EWorkflowLevelStatus fromString(String displayText){
        return Arrays.stream(values()).filter((v)->v.displayText.equals(displayText)).findFirst().get();
    }
}