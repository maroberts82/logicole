package logicole.common.datamodels.realpropertyproject.lookupdata;

import com.fasterxml.jackson.annotation.JsonValue;

public enum ERequirementHazardSeverity {
    CATEGORY_1("Category I - Catastrophic"),
    CATEGORY_2("Category II - Critical"),
    CATEGORY_3("Category III - Marginal"),
    CATEGORY_4("Category IV - Negligible");

    public final String displayText;

    ERequirementHazardSeverity(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }
}