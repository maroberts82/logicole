package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;

public enum ERating {

    SATISFACTORY("Satisfactory"),
    UNSATISFACTORY("Unsatisfactory");

    public final String friendlyName;

    ERating(String friendlyName) {
        this.friendlyName = friendlyName;
    }

    @JsonValue
    public String getFriendlyName() {
        return friendlyName;
    }

    public static List<String> getFriendlyNames(){
        List<String> returnList = new ArrayList<>();
        for(ERating relatedCause : ERating.values()) {
            returnList.add(relatedCause.getFriendlyName());
        }
        return returnList;
    }
}
