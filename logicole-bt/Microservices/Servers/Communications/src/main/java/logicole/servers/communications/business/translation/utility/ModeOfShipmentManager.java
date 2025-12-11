package logicole.servers.communications.business.translation.utility;


import logicole.common.servers.business.BaseManager;

import javax.enterprise.context.ApplicationScoped;
import java.util.HashMap;

@ApplicationScoped
public class ModeOfShipmentManager extends BaseManager {
    private static HashMap<String, String> modeOfShipmentMap;
    static {
        modeOfShipmentMap = new HashMap<>();
        modeOfShipmentMap.put("2", "B");
        modeOfShipmentMap.put("3", "X");
        modeOfShipmentMap.put("4", "AR");
        modeOfShipmentMap.put("5", "MP");
        modeOfShipmentMap.put("6", "6");
        modeOfShipmentMap.put("7", "7");
        modeOfShipmentMap.put("8", "PL");
        modeOfShipmentMap.put("9", "T");
        modeOfShipmentMap.put("A", "J");
        modeOfShipmentMap.put("B", "LT");
        modeOfShipmentMap.put("C", "VA");
        modeOfShipmentMap.put("D", "DW");
        modeOfShipmentMap.put("E", "BU");
        modeOfShipmentMap.put("F", "AC");
        modeOfShipmentMap.put("G", "D");
        modeOfShipmentMap.put("H", "AE");
        modeOfShipmentMap.put("I", "SR");
        modeOfShipmentMap.put("J", "AF");
        modeOfShipmentMap.put("K", "R");
        modeOfShipmentMap.put("L", "RC");
        modeOfShipmentMap.put("M", "I");
        modeOfShipmentMap.put("O", "LA");
        modeOfShipmentMap.put("P", "Q");
        modeOfShipmentMap.put("Q", "A");
        modeOfShipmentMap.put("S", "L");
        modeOfShipmentMap.put("T", "FA");
        modeOfShipmentMap.put("V", "O");
        modeOfShipmentMap.put("W", "W");
        modeOfShipmentMap.put("X", "CE");
        modeOfShipmentMap.put("Y", "Y");
        modeOfShipmentMap.put("Z", "S");
    }

    private static final HashMap<String, String> dodModeOfShipmentLookup;
    static {
        dodModeOfShipmentLookup = new HashMap<>();
        dodModeOfShipmentLookup.put("6", "6");
        dodModeOfShipmentLookup.put("7", "7");
        dodModeOfShipmentLookup.put("A", "Q");
        dodModeOfShipmentLookup.put("AC", "F");
        dodModeOfShipmentLookup.put("AE", "H");
        dodModeOfShipmentLookup.put("AF", "J");
        dodModeOfShipmentLookup.put("AR", "4");
        dodModeOfShipmentLookup.put("B", "2");
        dodModeOfShipmentLookup.put("BU", "E");
        dodModeOfShipmentLookup.put("VA", "C");
        dodModeOfShipmentLookup.put("CE", "X");
        dodModeOfShipmentLookup.put("D", "G");
        dodModeOfShipmentLookup.put("DW", "D");
        dodModeOfShipmentLookup.put("FA", "T");
        dodModeOfShipmentLookup.put("I", "M");
        dodModeOfShipmentLookup.put("J", "A");
        dodModeOfShipmentLookup.put("L", "S");
        dodModeOfShipmentLookup.put("LT", "B");
        dodModeOfShipmentLookup.put("O", "V");
        dodModeOfShipmentLookup.put("LA", "O");
        dodModeOfShipmentLookup.put("PL", "8");
        dodModeOfShipmentLookup.put("Q", "P");
        dodModeOfShipmentLookup.put("R", "K");
        dodModeOfShipmentLookup.put("RC", "L");
        dodModeOfShipmentLookup.put("S", "Z");
        dodModeOfShipmentLookup.put("SR", "I");
        dodModeOfShipmentLookup.put("T", "9");
        dodModeOfShipmentLookup.put("MP", "5");
        dodModeOfShipmentLookup.put("W", "W");
        dodModeOfShipmentLookup.put("X", "3");
        dodModeOfShipmentLookup.put("Y", "Y");
    }

    public String convertModeOfShipment(String mode) {
        if (modeOfShipmentMap.containsKey(mode)) {
            return modeOfShipmentMap.get(mode);
        } else {
            return "";
        }
    }

    public String convertToDodModeOfShipment(String mode) {
        if (dodModeOfShipmentLookup.containsKey(mode)) {
            return dodModeOfShipmentLookup.get(mode);
        } else {
            return "";
        }
    }
}
