package logicole.common.datamodels.realpropertyproject.lookupdata;

import com.fasterxml.jackson.annotation.JsonValue;

public enum ERequirementProgramType {
    LOCAL("Local"),
    MILCON("Milcon"),
    REGIONAL("Regional"),
    SPECIALPROJECTS("Special Projects"),
    EMERGENCY("Local Facilities Sustainment Board"),
    ROUTINE("Work Induction Board"),
    URGENT_COMPELLING("Facilities Sustainment Board"),
    STUDIESANDSURVEYS("Studies & Surveys Board");

    public final String displayText;

    ERequirementProgramType(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }

    @Override
    public String toString() {
        return this.displayText;
    }
}
