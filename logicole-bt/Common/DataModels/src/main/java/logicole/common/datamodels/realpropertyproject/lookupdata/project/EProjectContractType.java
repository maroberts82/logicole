package logicole.common.datamodels.realpropertyproject.lookupdata.project;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EProjectContractType {
    DESIGN("Design"),
    CONSTRUCTION("Construction");

    public final String displayText;

    EProjectContractType(String displayText) {
        this.displayText = displayText;
    }

    public static EProjectContractType fromString(String text) {
        for (EProjectContractType contractType : EProjectContractType.values()) {
            if (contractType.displayText.equalsIgnoreCase(text)) {
                return contractType;
            }
        }
        return null;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }
}

