package logicole.common.datamodels.communications.translationrequests;

import logicole.common.general.util.string.StringUtil;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum ERequestSubtype {
    ORDER_850("Order 850", "850"),
    ORDER_860("Order 860", "860"),
    ORDER_511("Order 511", "511"),
    ORDER_ECAT("Order ECAT", "ECAT"),
    ORDER_INQUIRY_869("Order Inquiry 869", "869"),
    ORDER_INQUIRY_869A("Order Inquiry 869A", "869A"),
    ORDER_INQUIRY_869C("Order Inquiry 869C", "869C"),
    ORDER_INQUIRY_869F("Order Inquiry 869F", "869F"),
    ORDER_REACHBACK("Order Reachback", "REACHBACK"),
    EXPENSE_812("Expense 812", "812"),
    OBLIGATION_821("Obligation 821", "821"),
    RECEIPT_527("Receipt 527", "527"),
    CMMS_WORKREQUEST("Work Request", "WORKREQUEST"),
    CMMS_WORKORDER("Work Order", "WORKORDER"),
    FACILITY("Facility", "FACILITY"),
    FACILITY_ALLOCATION("Facility Allocation", "FAC_ALLOC"),
    FACILITY_CONFIGURATION("Facility Configuration","FAC_CONFIG"),
    FACILITY_PERMIT("Facility Permit", "FAC_PERMIT"),
    FACILITY_REVIEW("Facility Review", "FAC_REVIEW"),
    FACILITY_OCCUPANCY("Facility Occupancy", "FAC_OCCUPANCY"),
    FACILITY_FUNCTION("Facility Function", "FAC_FUNCTION"),
    FACILITY_MEASUREMENT_PRIMARY("Facility Primary Measurement", "FAC_MEAS_PRI"),
    FACILITY_MEASUREMENT_SECONDARY("Facility Secondary Measurement", "FAC_MEAS_SEC"),
    INSTALLATION("Installation", "INSTALLATION"),
    SITE("Site", "SITE"),
    GFEBS_FUNDING_SOURCE_2494("GFEBS 2494", "2494"),
    GFEBS_OBLIGATION_2128("GFEBS 2128", "2128"),
    GFEBS_COST_ALLOCATION_2064("GFEBS 2064", "2064"),
    GFEBS_PURCHASE_REQUISITION_2090("GFEBS 2090", "2090"),
    GFEBS_PURCHASE_ORDER_2091("GFEBS 2091", "2091"),
    GFEBS_ASSET_MASTER_2503("GFEBS 2503", "2503"),
    GFEBS_ACKNOWLEDGEMENT_40XX("GFEBS 40XX", "40XX"),
    STATUS_870("Status 870", "870"),
    STATUS_856("Status 856", "856"),
    STATUS_527("Status 527", "527"),
    STATUS_517("Status 517", "517"),
    STATUS_865("Status 865", "865"),
    STATUS_855("Status 855", "855"),
    STATUS_ECAT("Status ECAT", "ECAT"),
    STATUS_REACHBACK("Status Reachback", "REACHBACK");

    private static List<String> displayTextList = null;

    public final String displayText;
    public final String legacyValue;

    ERequestSubtype(String displayText, String legacyValue) {
        this.displayText = displayText;
        this.legacyValue = legacyValue;
    }

    // Get a list of displayText values but filter out Real Property related values
    public static List<String> getDisplayTextList() {
        if (displayTextList == null) {
            displayTextList = Arrays.stream(values())
                    .map(v -> v.displayText)
                    .collect(Collectors.toList())
                    .stream()
                    .sorted()
                    .filter(s -> !s.startsWith(FACILITY.displayText)
                        && !StringUtil.safeEqualsIgnoreCase(s, INSTALLATION.displayText)
                        && !StringUtil.safeEqualsIgnoreCase(s, SITE.displayText))
                    .collect(Collectors.toUnmodifiableList());
        }
        return displayTextList;
    }

    public static ERequestSubtype fromString(String displayText) {
        for (ERequestSubtype item : ERequestSubtype.values()) {
            if (item.displayText.equalsIgnoreCase(displayText)) {
                return item;
            }
        }
        throw new IllegalArgumentException("No constant with text " + displayText + " found");
    }

    public boolean equalsName(String otherName) {
        return displayText.equals(otherName);
    }

    @Override
    public String toString() {
        return this.displayText;
    }

    public String getDisplayText() {
        return toString();
    }

    private boolean filterDisplayTextList(String displayText) {
        boolean filtered = true;

        return filtered;
    }
}
