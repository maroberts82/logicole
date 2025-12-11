package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum ELossFormNumber {
    DD_FORM_1149("DD FORM 1149"),
    DD_FORM_1348_1A("DD FORM 1348-1A"),
    MANUAL("MANUAL");

    public final String displayText;

    ELossFormNumber(String displayText) {
        this.displayText = displayText;
    }

    public static List<String> getDisplayTextList() {
        return Arrays.stream(values())
                .map(ELossFormNumber::getDisplayText)
                .collect(Collectors.toList());
    }

    @JsonValue
    public String getDisplayText() {
        return displayText;
    }
}
