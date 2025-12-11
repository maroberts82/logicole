package logicole.common.datamodels.communications;

import java.util.Arrays;

public class EdiConstants {
    private EdiConstants() {
        throw new IllegalStateException("Utility class");
    }

    public static final String ISA_SEGMENT = "ISA";
    public static final String GS_SEGMENT = "GS";
    public static final String ST_SEGMENT = "ST";
    public static final String BEG_SEGMENT = "BEG";
    public static final String BR_SEGMENT = "BR";
    public static final String BRA_SEGMENT = "BRA";
    public static final String REF_SEGMENT = "REF";
    public static final String PER_SEGMENT = "PER";
    public static final String PRF_SEGMENT = "PRF";
    public static final String CSH_SEGMENT = "CSH";
    public static final String DTM_SEGMENT = "DTM";
    public static final String BFR_SEGMENT = "BFR";
    public static final String N9_SEGMENT = "N9";
    public static final String N1_SEGMENT = "N1";
    public static final String N2_SEGMENT = "N2";
    public static final String N3_SEGMENT = "N3";
    public static final String N4_SEGMENT = "N4";
    public static final String BCD_SEGMENT = "BCD";

    public static final String W15_SEGMENT = "W15";
    public static final String W05_SEGMENT = "W05";
    public static final String W01_SEGMENT = "W01";
    public static final String W06_SEGMENT = "W06";
    public static final String W12_SEGMENT = "W12";

    public static final String PO1_SEGMENT = "PO1";
    public static final String PO3_SEGMENT = "PO3";
    public static final String PID_SEGMENT = "PID";
    public static final String PO4_SEGMENT = "PO4";
    public static final String LM_SEGMENT = "LM";
    public static final String LQ_SEGMENT = "LQ";
    public static final String LS_SEGMENT = "LS";
    public static final String LE_SEGMENT = "LE";

    public static final String W19_SEGMENT = "W19";
    public static final String NM1_SEGMENT = "NM1";
    public static final String NTE_SEGMENT = "NTE";

    public static final String LIN_SEGMENT = "LIN";
    public static final String FST_SEGMENT = "FST";
    public static final String SDQ_SEGMENT = "SDQ";
    public static final String RCD_SEGMENT = "RCD";
    public static final String G62_SEGMENT = "G62";
    public static final String G66_SEGMENT = "G66";
    public static final String AMT_SEGMENT = "AMT";
    public static final String FA1_SEGMENT = "FA1";
    public static final String FA2_SEGMENT = "FA2";
    public static final String MAN_SEGMENT = "MAN";
    public static final String LX_SEGMENT = "LX";
    public static final String DD_SEGMENT = "DD";
    public static final String CDD_SEGMENT = "CDD";

    public static final String BCH_SEGMENT = "BCH";
    public static final String POC_SEGMENT = "POC";
    public static final String BGN_SEGMENT = "BGN";

    public static final String BCA_SEGMENT = "BCA";
    public static final String BCT_SEGMENT = "BCT";
    public static final String CTP_SEGMENT = "CTP";

    public static final String BSR_SEGMENT = "BSR";
    public static final String HL_SEGMENT = "HL";
    public static final String CS_SEGMENT = "CS";
    public static final String ISR_SEGMENT = "ISR";
    public static final String BSI_SEGMENT = "BSI";

    public static final String BSN_SEGMENT = "BSN";
    public static final String SN1_SEGMENT = "SN1";
    public static final String TDS_SEGMENT = "TDS";
    public static final String TRN_SEGMENT = "TRN";
    public static final String B2A_SEGMENT = "B2A";
    public static final String ENT_SEGMENT = "ENT";
    public static final String ACT_SEGMENT = "ACT";
    public static final String TSU_SEGMENT = "TSU";
    public static final String FIR_SEGMENT = "FIR";
    public static final String BPT_SEGMENT = "BPT";
    public static final String PTD_SEGMENT = "PTD";
    public static final String SLN_SEGMENT = "SLN";
    public static final String BMG_SEGMENT = "BMG";
    public static final String MIT_SEGMENT = "MIT";
    public static final String MSG_SEGMENT = "MSG";

    public static final String BAK_SEGMENT = "BAK";
    public static final String ACK_SEGMENT = "ACK";
    public static final String BIA_SEGMENT = "BIA";
    public static final String QTY_SEGMENT = "QTY";
    public static final String BIG_SEGMENT = "BIG";
    public static final String IT1_SEGMENT = "IT1";
    public static final String TD5_SEGMENT = "TD5";

    public static final String AK1_SEGMENT = "AK1";
    public static final String AK2_SEGMENT = "AK2";
    public static final String AK5_SEGMENT = "AK5";
    public static final String AK9_SEGMENT = "AK9";
    public static final String OTI_SEGMENT = "OTI";

    public static final String CTT_SEGMENT = "CTT";
    public static final String SE_SEGMENT = "SE";
    public static final String GE_SEGMENT = "GE";
    public static final String IEA_SEGMENT = "IEA";

    public static final String ISA_X12_VERSION = "00401";
    public static final String GS_X12_VERSION = "004010";

    public static final String DOCUMENT_TYPE_180 = "180";
    public static final String DOCUMENT_TYPE_511 = "511";
    public static final String DOCUMENT_TYPE_517 = "517";
    public static final String DOCUMENT_TYPE_527 = "527";
    public static final String DOCUMENT_TYPE_810 = "810";
    public static final String DOCUMENT_TYPE_812 = "812";
    public static final String DOCUMENT_TYPE_814 = "814";
    public static final String DOCUMENT_TYPE_821 = "821";
    public static final String DOCUMENT_TYPE_821P = "821";
    public static final String DOCUMENT_TYPE_824 = "824";
    public static final String DOCUMENT_TYPE_830 = "830";
    public static final String DOCUMENT_TYPE_832 = "832";
    public static final String DOCUMENT_TYPE_846 = "846";
    public static final String DOCUMENT_TYPE_850 = "850";
    public static final String DOCUMENT_TYPE_855 = "855";
    public static final String DOCUMENT_TYPE_856 = "856";
    public static final String DOCUMENT_TYPE_860 = "860";
    public static final String DOCUMENT_TYPE_861 = "861";
    public static final String DOCUMENT_TYPE_864 = "864";
    public static final String DOCUMENT_TYPE_865 = "865";
    public static final String DOCUMENT_TYPE_867 = "867";
    public static final String DOCUMENT_TYPE_869 = "869";
    public static final String DOCUMENT_TYPE_870 = "870";
    public static final String DOCUMENT_TYPE_940 = "940";
    public static final String DOCUMENT_TYPE_945 = "945";
    public static final String DOCUMENT_TYPE_947 = "947";
    public static final String DOCUMENT_TYPE_997 = "997";

    public static final int DATA_ELEMENT_SEPARATOR_POSITION = 3;
    public static final int COMPONENT_ELEMENT_SEPARATOR_POSITION = 104;
    public static final int SEGMENT_TERMINATOR_POSITION = 105;

    public static final String DEFAULT_DATA_ELEMENT_SEPARATOR = "^";
    public static final String DEFAULT_COMPONENT_ELEMENT_SEPARATOR = ">";
    public static final String DEFAULT_SEGMENT_TERMINATOR = "~";
    public static final String DEFAULT_UNICODE_DATA_ELEMENT_SEPARATOR = "\u001D";
    public static final String DEFAULT_UNICODE_COMPONENT_ELEMENT_SEPARATOR = "\u001F";
    public static final String DEFAULT_UNICODE_SEGMENT_TERMINATOR = "\u001C";

    public static final String ESTIMATED_RELEASE_DATE_QUALIFIER = "068";
    public static final String DAPA_NUMBER_QUALIFIER = "PL";

    public static final String TRANSLATION_SUCCESS = "SUCCESS";
    public static final String TRANSLATION_FAILURE = "FAILURE";
    public static final String TRANSLATION_IN_PROGRESS = "IN PROGRESS";

    protected static final String[] OUTBOUND_HEX_TYPES = {
            EdiConstants.DOCUMENT_TYPE_511,
            EdiConstants.DOCUMENT_TYPE_517,
            EdiConstants.DOCUMENT_TYPE_527,
            EdiConstants.DOCUMENT_TYPE_810,
            EdiConstants.DOCUMENT_TYPE_812,
            EdiConstants.DOCUMENT_TYPE_814,
            EdiConstants.DOCUMENT_TYPE_821,
            EdiConstants.DOCUMENT_TYPE_832,
            EdiConstants.DOCUMENT_TYPE_846,
            EdiConstants.DOCUMENT_TYPE_856,
            EdiConstants.DOCUMENT_TYPE_861,
            EdiConstants.DOCUMENT_TYPE_864,
            EdiConstants.DOCUMENT_TYPE_867,
            EdiConstants.DOCUMENT_TYPE_869,
            EdiConstants.DOCUMENT_TYPE_947
    };

    public static String getSeparatorSetForOutboundTransaction(String documentType) {
        String unicodeSet = String.format("%s,%s,%s",
                DEFAULT_UNICODE_DATA_ELEMENT_SEPARATOR,
                DEFAULT_UNICODE_COMPONENT_ELEMENT_SEPARATOR,
                DEFAULT_UNICODE_SEGMENT_TERMINATOR);
        String readableSet = String.format("%s,%s,%s",
                DEFAULT_DATA_ELEMENT_SEPARATOR,
                DEFAULT_COMPONENT_ELEMENT_SEPARATOR,
                DEFAULT_SEGMENT_TERMINATOR);
        if (Arrays.asList(EdiConstants.OUTBOUND_HEX_TYPES).contains(documentType)) {
            return unicodeSet;
        } else {
            return readableSet;
        }
    }
}
