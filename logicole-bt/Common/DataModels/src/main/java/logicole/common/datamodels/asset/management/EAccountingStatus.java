package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum EAccountingStatus {
    AWAITING_ACCEPTANCE("Awaiting Acceptance"),
    AWAITING_INSTALLATION("Awaiting Installation"),
    IN_SERVICE("In Service"),
    RECEIVED("Received"),
    REMOVED_FROM_SERVICE("Removed From Service"),
    TRANSFERRED_OUT("Transferred Out");

    public final String displayText;

    EAccountingStatus(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getDisplayText() {
        return displayText;
    }

    public static List<String> getDisplayTextList() {
        return Arrays.stream(values())
                .map(EAccountingStatus::getDisplayText)
                .collect(Collectors.toList());
    }
}
