package logicole.common.datamodels.realpropertyproject.lookupdata;

import com.fasterxml.jackson.annotation.JsonValue;

public enum ERequirementCriticality {
    IMMINENT("1 - Imminent - Likely to occur immediately, may cause death and/or major property damage."),
    SERIOUS("2 - Serious - Moderate property damage probably will occur in time, may cause severe injury and/or property damage."),
    MODERATE("3 - Moderate - Failure is likely to occur within 1 year."),
    MINOR("4 - Minor - Failure is likely to occur within 1-5 years."),
    NEGLIGIBLE("5 - Negligible - Property damage unlikely to occur, will not cause injury, illness, or property damage, and/or is an improvement initiative."),
    MC_IMMINENT("6 - MC-Imminent - Mission change is likely to occur immediately or within 1-6 months."),
    MC_SERIOUS("7 - MC-Serious - Mission change is likely to occur within 6 months to 1 year."),
    MC_MODERATE("8 - MC-Moderate - Mission change is likely to occur within 1-2 years."),
    MC_MINOR("9 - MC-Minor - Mission change is likely to occur within 2-5 years."),
    MC_NEGLIGIBLE("10 - MC-Negligible - Mission change is likely to occur within 5 or more years.");

    public final String displayText;

    ERequirementCriticality(String displayText) {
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
