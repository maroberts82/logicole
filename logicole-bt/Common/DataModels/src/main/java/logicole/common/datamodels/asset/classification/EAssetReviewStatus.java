package logicole.common.datamodels.asset.classification;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EAssetReviewStatus {
    NEW("New"),
    PENDING("Pending"),
    HOLD("Hold"),
    RECALLED("Recalled"),
    REWORK("Rework"),
    SKIPPED("Skipped"),
    SUBMITTED("Submitted");

    public final String displayText;

    EAssetReviewStatus(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }
}
