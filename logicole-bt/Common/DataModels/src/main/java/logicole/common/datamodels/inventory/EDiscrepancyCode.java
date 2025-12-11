package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;

public enum EDiscrepancyCode {
    CONDITION_OTHER_THAN_INDICATED("C1 In condition other than that indicated on release/receipt document"),
    EXPIRED_SHELF_LIFE("C2 Expired shelf life"),
    DAMAGED_PARCEL_POST_SHIPMENT("C3 Damaged parcel post shipment"),
    NOT_RECEIVED("D1 Not received"),
    INCOMPLETE_IMPROPER_OR_WITHOUT_AUTHORITY("D3 Incomplete, improper or without authority"),
    ADDRESSED_TO_WRONG_ACTIVITY("M1 Addressed to wrong activity"),
    QUANTITY_IN_EXCESS_OF_THAT_ON_RECEIPT("O1 Quantity in excess of that on receipt document"),
    QUANTITY_IN_EXCESS_OF_THAT_REQUESTED("O2 Quantity in excess of that requested (Other than unit of issue pack)"),
    QUANTITY_DUPLICATES_SHIPMENT("O3 Quantity duplicates shipment"),
    IMPROPER_PRESERVATION("P1 Improper preservation"),
    IMPROPER_PACKING("P2 Improper packing"),
    IMPROPER_MARKING("P3 Improper marking"),
    IMPROPER_UNITIZATION("P4 Improper unitization"),
    DEFICIENT_MATERIAL("Q1 Deficient Material"),
    QUANTITY_LESS_THAN_THAT_ON_RECEIPT("S1 Quantity less than that on receipt document"),
    QUANTITY_LESS_THAN_THAT_REQUESTED("S2 Quantity less than that requested (Other than unit of issue pack)"),
    NON_RECEIPT_OF_PARCEL_POST_SHIPMENTS("S3 Non-receipt of parcel post shipments"),
    MISSING("T1 Missing"),
    ILLEGIBLE_OR_MUTILATED("T2 Illegible or mutilated"),
    PRECAUTIONARY_OPERATIONAL_MARKINGS_MISSING("T3 Precautionary operational markings missing"),
    INSPECTION_DATA_MISSING_OR_INCOMPLETE("T4 Inspection data missing or incomplete"),
    SERVICEABILITY_OPERATING_DATA_MISSING("T5 Serviceability operating data missing or incomplete"),
    WARRANTY_DATA_MISSING("T6 Warranty data missing"),
    INCORRECT_ITEM_RECEIVED("W1 Incorrect item received"),
    UNACCEPTABLE_SUBSTITUTE("W2 Unacceptable substitute"),
    SEE_REMARKS("Z1 See remarks");

    public final String displayText;

    EDiscrepancyCode(String displayText){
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
        for (EDiscrepancyCode item : EDiscrepancyCode.values()) {
            returnList.add(item.getDisplayText());
        }
        return returnList;
    }
}
