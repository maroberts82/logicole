package logicole.gateway.services.finance.workflow;
import com.fasterxml.jackson.annotation.JsonValue;
public enum EPurchaseCardWorkflowActionName {
    APPROVE("Approve"),
    CANCEL("Cancel"),
    CLOSE("Close"),
    EXPIRE("Expire"),
    REJECT("Reject"),
    RESET("Reset"),
    VALIDATE("Validate"),
    VERIFY("Verify"),
    FAIL("Fail");

    public final String displayText;

    EPurchaseCardWorkflowActionName(String displayText) {
        this.displayText = displayText;
    }

	@JsonValue
    public String getJsonValue() {
        return displayText;
    }
}
