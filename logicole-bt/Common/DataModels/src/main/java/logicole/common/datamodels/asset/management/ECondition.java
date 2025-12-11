package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonValue;

public enum ECondition {
    UNKNOWN("0 - Unknown", "The system has not yet been assigned a Condition Code."),
    INOPERABLE("1 - Inoperable", "Major repair or replacement required to restore function."),
    POOR("2 - Poor", "Significant repairs required, the system is not fully functional or is now obsolete."),
    FAIR("3 - Fair", "Minor repairs required, the system is not fully functional or is now obsolete."),
    GOOD("4 - Good", "Some minor repairs needed. System normally functions as intended."),
    EXCELLENT("5 - Excellent", "Only normal scheduled maintenance required."),
    GREEN("6 - Green", "No defect found"),
    AMBER("7 - Amber", "An anomaly exists within the CBM data.  Pending further analysis."),
    RED("8 - Red", "A defect has been identified within the asset/component");

    public final String displayText;
    public final String conditionText;

    ECondition(String displayText, String conditionText){
        this.displayText = displayText;
        this.conditionText = conditionText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }
}
