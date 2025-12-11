package logicole.common.datamodels.asset.businesscontact;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public enum EBusinessContactType {
    CONTRACTOR("Contractor"),
    ENVIRONMENTAL_SERVICE_IN_HOUSE("Environmental Service In-house"),
    ENVIRONMENTAL_SERVICE_OUTSOURCED("Environmental Service Outsourced"),
    GOVERNMENT_AGENCY("Government Agency"),
    MAINTENANCE_ACTIVITY_IN_HOUSE("Maintenance Activity In-house"),
    MAINTENANCE_ACTIVITY_OUTSOURCED("Maintenance Activity Outsourced"),
    MANUFACTURER("Manufacturer"),
    VENDOR("Vendor"),
    OTHER("Other");

    public final String displayText;

    private static List<String> displayTextList = new ArrayList<>();

    EBusinessContactType(String displayText) {
        this.displayText = displayText;
    }

    public static List<String> getDisplayTextList() {
        if (displayTextList.isEmpty()){
            displayTextList = java.util.Arrays.stream(values())
                        .map(v -> v.displayText)
                        .collect(Collectors.toList());
            }
        return displayTextList;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }
}
