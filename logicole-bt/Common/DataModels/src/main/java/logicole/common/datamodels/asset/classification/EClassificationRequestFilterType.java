package logicole.common.datamodels.asset.classification;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public enum EClassificationRequestFilterType {
    ALL_REQUESTS("allRequests"),
    MY_REQUESTS("myRequests"),
    MY_ACTION_REQUIRED("myActionRequired"),
    MY_ORG_REQUESTS("myOrgRequests");

    public final String displayText;

    private static List<String> displayTextList = new ArrayList<>();

    EClassificationRequestFilterType(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }

    public static List<String> getDisplayTextList() {
        if (displayTextList.isEmpty()){
            displayTextList = java.util.Arrays.stream(values())
                    .map(v -> v.displayText)
                    .collect(Collectors.toList());
        }
        return displayTextList;
    }
}
