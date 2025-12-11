package logicole.common.datamodels.receipt;

import java.util.ArrayList;
import java.util.List;

public enum EDueInProcessStatus {

    FISCAM_COMPLIANCE_ERROR_STATUS ("Cannot Order and Receive using same User"),
    GOOD_FOR_PROCESSING("Good To Process"),
    EIGHT_FIFTY_FIVE_ERROR_STATUS("855 Status Message Not Received"),
    EIGHT_FIFTY_SIX_ERROR_STATUS("856 Status Message Not Received");


    public final String displayText;
    EDueInProcessStatus(String displayText) { this.displayText = displayText; }

    public String getDisplayText() {
        return displayText;
    }

    public static List<String> getDisplayTextList() {
        List<String> returnList = new ArrayList<>();
        for (EDueInProcessStatus processStatus : EDueInProcessStatus.values()) {
            returnList.add(processStatus.getDisplayText());
        }
        return returnList;
    }



}
