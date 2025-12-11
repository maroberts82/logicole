package logicole.common.datamodels.realpropertyproject.workflow;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;

public enum EReviewStatus {
    NEW("New"),
    PENDING("Pending"),
    HOLD("Hold"),
    RECALLED("Recalled"),
    REWORK("Rework"),
    SKIPPED("Skipped"),
    SUBMITTED("Submitted");

    public final String displayText;

    EReviewStatus(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }

}
