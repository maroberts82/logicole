package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public enum ERelatedCause {

    COMPONENT_EXCEED_USEFUL_LIFE("Component exceeded useful life"),
    DESIGN_OR_PRODUCTION_PROBLEM("Design or production problem"),
    DOES_NOT_MEET_CLINICAL_REQUIRED("Does not meet a clinical required"),
    INSUFFICIENT_PM("Insufficient p.m."),
    INSUFFICIENT_UTILITY_OR_ENVIRONMENT("Insufficient utility or environment"),
    NO_CAUSE_IDENTIFIABLE("No cause identifiable"),
    OPERATOR_MISUSE("Operator misuse"),
    OTHER("Other"),
    SAFETY("Safety"),
    SERVICED_IMPROPERLY("Serviced improperly");

    private static List<String> displayTextList = null;

    public final String displayText;

    ERelatedCause(String displayText) {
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
                                              .collect(Collectors.toList());
        }
        return displayTextList;
    }
}
