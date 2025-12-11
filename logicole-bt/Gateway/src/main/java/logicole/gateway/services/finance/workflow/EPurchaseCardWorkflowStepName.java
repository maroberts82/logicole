package logicole.gateway.services.finance.workflow;
import com.fasterxml.jackson.annotation.JsonValue;
public enum EPurchaseCardWorkflowStepName {
    CREATED("Created"),
    VERIFICATION("Verification"),
    REVALIDATION("Re-Validation"),
    APPROVED("Approved");

    public final String displayText;
    EPurchaseCardWorkflowStepName(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }

}
