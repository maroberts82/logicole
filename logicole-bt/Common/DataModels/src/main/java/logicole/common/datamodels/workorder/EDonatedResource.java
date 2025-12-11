package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public enum EDonatedResource {
    CONTRACT_BY_REQUESTER("Contract by Requester"),
    MATERIAL("Material"),
    FUNDS("Funds"),
    LABOR("Labor");

    private static List<String> displayTextList = null;

    public final String displayText;

    EDonatedResource(String displayText) {
        this.displayText = displayText;
    }

    public static List<String> getDisplayTextList() {
        if (displayTextList == null) {
            displayTextList = java.util.Arrays.stream(values())
                                              .map(v -> v.displayText)
                                              .collect(Collectors.toList());
        }
        return displayTextList;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }

}
