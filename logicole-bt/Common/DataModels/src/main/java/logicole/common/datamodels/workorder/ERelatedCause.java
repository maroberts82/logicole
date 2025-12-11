package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;

public enum ERelatedCause {

    COMPONENT_EXCEED_USEFUL_LIFE("Component exceeded useful life"),
    DESIGN_OR_PRODUCTION_PROBLEM("Design or production problem"),
    DOES_NOT_MEET_CLINICAL_REQUIRED("Does not meet a clinical required"),
    INSUFFICIENT_PM("Insufficient preventative maintenance"),
    INSUFFICIENT_UTILITY_OR_ENVIRONMENT("Insufficient utility or environment"),
    NO_CAUSE_IDENTIFIABLE("No cause identifiable"),
    OPERATOR_MISUSE("Operator misuse"),
    OTHER("Other"),
    SAFETY("Safety"),
    SERVICED_IMPROPERLY("Serviced improperly");

    public final String friendlyName;

    ERelatedCause(String friendlyName) {
        this.friendlyName = friendlyName;
    }

    @JsonValue
    public String getFriendlyName() {
        return friendlyName;
    }

    public static List<String> getFriendlyNames(){
        List<String> returnList = new ArrayList<>();
        for(ERelatedCause relatedCause : ERelatedCause.values()) {
            returnList.add(relatedCause.getFriendlyName());
        }
        return returnList;
    }
}
