package logicole.common.datamodels.communications.httpincomingwrapper;

import logicole.common.general.util.string.StringUtil;

public enum EInterfaceTransactionType {
    ECAT_ORDER_RESPONSE("Order Response", "Order Response"),
    ECAT_ORDER_REQUEST("Order Request", "Order Request"),
    EDI_511("511", "511"),
    EDI_517("517", "517"),
    EDI_527("527", "527"),
    EDI_824("824", "824"),
    EDI_846("846", "846"),
    EDI_855("855", "855"),
    EDI_856("856", "856"),
    EDI_861("861", "861"),
    EDI_865("865", "865"),
    EDI_870("870", "870"),
    EDI_945("945", "945"),
    EDI_947("947", "947"),
    GFEBS_2128("2128", "2128"),
    GFEBS_2494("2494", "2494"),
    GFEBS_4008("4008", "4008"),
    GFEBS_4011("4011", "4011"),
    GFEBS_2091("2091", "2091"),
    GFEBS_2064("2064", "2064"),
    GFEBS_2090("2090", "2090"),
    GFEBS_2503("2503", "2503"),
    SABRS_821("821", "821"),
    SABRS_ACKNCK("ACK", "ACK"),
    UNKNOWN("UNKNOWN", "UNKNOWN");

    private final String displayText;
    public final String legacyValue;

    EInterfaceTransactionType(String displayText, String legacyValue) {
        this.displayText = displayText;
        this.legacyValue = legacyValue;
    }

    public boolean equalsName(String otherName) {
        return displayText.equals(otherName);
    }

    @Override
    public String toString() {
        return this.displayText;
    }

    public static EInterfaceTransactionType convert(String transactionType) {
        EInterfaceTransactionType returnType = null;

        if (!StringUtil.isEmptyOrNull(transactionType)) {
            if (transactionType.contains("511")) {
                returnType = EInterfaceTransactionType.EDI_511;
            } else if ( transactionType.contains("517")) {
                returnType = EInterfaceTransactionType.EDI_517;
            } else if (transactionType.contains("527")) {
                returnType = EInterfaceTransactionType.EDI_527;
            } else if (transactionType.contains("824")) {
                returnType = EInterfaceTransactionType.EDI_824;
            } else if (transactionType.contains("846")) {
                returnType = EInterfaceTransactionType.EDI_846;
            } else if (transactionType.contains("855")) {
                returnType = EInterfaceTransactionType.EDI_855;
            } else if (transactionType.contains("856")) {
                returnType = EInterfaceTransactionType.EDI_856;
            } else if (transactionType.contains("861")) {
                returnType = EInterfaceTransactionType.EDI_861;
            } else if (transactionType.contains("865")) {
                returnType = EInterfaceTransactionType.EDI_865;
            } else if (transactionType.contains("870")) {
                returnType = EInterfaceTransactionType.EDI_870;
            } else if (transactionType.contains("945")) {
                returnType = EInterfaceTransactionType.EDI_945;
            } else if (transactionType.contains("947")) {
                returnType = EInterfaceTransactionType.EDI_947;
            } else if (transactionType.contains("2128")) {
                returnType = EInterfaceTransactionType.GFEBS_2128;
            } else if (transactionType.contains("2494")) {
                returnType = EInterfaceTransactionType.GFEBS_2494;
            } else if (transactionType.contains("4008")) {
                returnType = EInterfaceTransactionType.GFEBS_4008;
            } else if (transactionType.contains("4011")) {
                returnType = EInterfaceTransactionType.GFEBS_4011;
            } else if (transactionType.contains("2091")) {
                returnType = EInterfaceTransactionType.GFEBS_2091;
            } else if (transactionType.contains("2064")) {
                returnType = EInterfaceTransactionType.GFEBS_2064;
            } else if (transactionType.contains("2090")) {
                returnType = EInterfaceTransactionType.GFEBS_2090;
            } else if (transactionType.contains("2503")) {
                returnType = EInterfaceTransactionType.GFEBS_2503;
            } else if (transactionType.contains("821")) {
                returnType = EInterfaceTransactionType.SABRS_821;
            } else if (transactionType.contains("ACK")) {
                returnType = EInterfaceTransactionType.SABRS_ACKNCK;
            } else if (transactionType.contains("Order Response")) {
                returnType = EInterfaceTransactionType.ECAT_ORDER_RESPONSE;
            } else if (transactionType.contains("Order Request")) {
                returnType = EInterfaceTransactionType.ECAT_ORDER_REQUEST;
            } else {
                returnType = EInterfaceTransactionType.UNKNOWN;
            }
        }

        return returnType;
    }

}
