package logicole.common.datamodels.realpropertyproject.workflow;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public enum EReviewOptions {
    RECOMMEND_APPROVE("Recommend Approve"),
    NOT_APPLICABLE("Not Applicable"),
    NOTE_CONCERN("Note Concern");

    private static List<String> displayTextList = null;

    public final String displayText;

    EReviewOptions(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }

    public static List<String> getDisplayTextList() {
        if (displayTextList == null) {
            displayTextList = java.util.Arrays.stream(values())
                                              .map(v -> v.displayText)
                                              .collect(Collectors.toUnmodifiableList());
        }
        return displayTextList;
    }
}
