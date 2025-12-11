package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum ECustodianType {
    CUSTODIAN("Custodian"),
    SUBCUSTODIAN("Subcustodian");

    public final String displayText;

    ECustodianType(String displayText) {
        this.displayText = displayText;
    }

    public static List<String> getDisplayTextList() {
        return Arrays.stream(values())
                .map(v -> v.displayText)
                .collect(Collectors.toList());
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }
}
