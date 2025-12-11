package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum EOwnership {
    CAPITAL_LEASED("Capital Leased"),
    NON_GOVERNMENT_OWNED("Non-Government Owned"),
    OPERATING_LEASED("Operating Leased"),
    ORGANIZATIONAL("Organizational"),
    OTHER_GOVERNMENT_OWNED("Other Government Owned"),
    TRANSFERRED_OUT("Transferred Out");

    public final String displayText;

    EOwnership(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getDisplayText() {
        return displayText;
    }

    public static List<String> getDisplayTextList() {
        return Arrays.stream(values())
                .map(EOwnership::getDisplayText)
                .collect(Collectors.toList());
    }
}
