package logicole.common.datamodels.finance;
import com.fasterxml.jackson.annotation.JsonValue;
public enum EColumnType {
    TEXT("text"),
    TEXTAREA("textArea"),
    NUMBER("number"),
    BOOLEAN("boolean"),
    DROPDOWN("dropdown"),
    ORGREF("orgRef"),
    REFERENCE("reference"),
    STRINGARRAY("stringArray"),
    REFARRAY("refArray");

    public final String displayText;

    EColumnType(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }
}
