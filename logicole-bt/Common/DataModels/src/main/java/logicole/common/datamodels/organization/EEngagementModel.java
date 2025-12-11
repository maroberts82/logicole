package logicole.common.datamodels.organization;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public enum EEngagementModel {
    SELF_SERVICE("Self Service"),
    CONSUMER("Consumer"),
    PROVIDER("Provider");


    public final String displayText;

    private static List<String> displayTextList = new ArrayList<>();

    EEngagementModel(String displayText) {
        this.displayText = displayText;
    }

    public static List<String> getDisplayTextList() {
        if (displayTextList.isEmpty()){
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
