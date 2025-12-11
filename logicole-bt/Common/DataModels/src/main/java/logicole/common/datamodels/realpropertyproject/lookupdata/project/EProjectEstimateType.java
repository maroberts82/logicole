package logicole.common.datamodels.realpropertyproject.lookupdata.project;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EProjectEstimateType {
    FMESTIMATE("FM Estimate"),
    ENGINEERESTIMATE("Engineer Estimate"),
    CURRENTWORKINGESTIMATE("Current Working Estimate");

    public final String displayText;

    EProjectEstimateType(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }
}

