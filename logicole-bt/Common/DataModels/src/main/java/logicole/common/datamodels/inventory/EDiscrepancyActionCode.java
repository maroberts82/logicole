package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;

public enum EDiscrepancyActionCode {
    DISPOSITION_INSTRUCTIONS_REQUESTED("1A Disposition instructions requested (Reply on reverse)"),
    MATERIAL_BEING_RETAINED("1B Material being retained"),
    SUPPORTING_SUPPLY_DOCUMENTATION_REQUESTED("1C Supporting supply documentation requested"),
    MATERIAL_STILL_REQUIRED_EXPEDITE_SHIPMENT("1D Material still required expedite shipment"),
    LOCAL_PURCHASE_MATERIAL_RETURNED_AT_SUPPLIERS_EXPENSE("1E Local purchase material to be returned at supplier's expense unless disposition instructions to the contrary are received within 15 days (Reply on Reverse)"),
    REPLACEMENT_SHIPMENT_REQUESTED("1F Replacement shipment requested"),
    RESHIPMENT_NOT_REQUIRED_ITEM_REREQUISITIONED("1G Reshipment not required.  Item to be re-requisitioned"),
    NO_ACTION_REQUIRED("1H No action required.  Information only"),
    OTHER_ACTION_REQUIRED("1Z Other action requested (See remarks)");

    public final String displayText;

    EDiscrepancyActionCode(String displayText){
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }

    public String getDisplayText() {
        return displayText;
    }

    public static List<String> getDisplayTextList() {
        List<String> returnList = new ArrayList<>();
        for (EDiscrepancyActionCode item : EDiscrepancyActionCode.values()) {
            returnList.add(item.getDisplayText());
        }
        return returnList;
    }
}
