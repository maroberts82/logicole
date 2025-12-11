package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;

public enum EQualitySelectionCriteria {

    MANUAL("Manual"),
    AUTOMATIC("Automatic"),
    SAMPLED("Sampled");

    public final String displayText;

    EQualitySelectionCriteria(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }

}
