package logicole.servers.spacemanagement.business.conversion;

import logicole.servers.spacemanagement.business.conversion.models.DxfDocument;

public class SvgUtility {
    private static final String UNKNOWN = "Unknown";


    public boolean drawingUnitIsImperialUnits(DxfDocument dxfDoc) {
        int drawingUnit = (int) dxfDoc.headerSection.variables.get("$INSUNITS").value;
        boolean isImperialUnits = true;
        switch(drawingUnit) {
            case 0:
            case 1:
            case 2:
            case 3:
            case 8:
            case 10:
                isImperialUnits = true;
                break;
            default:
                isImperialUnits = false;
                break;
        }
        return isImperialUnits;
    }

    public String getDrawingUnitType(DxfDocument doc) {
        String varStr = doc.headerSection.variables.get("$MEASUREMENT").value.toString();
        int unit = Integer.parseInt(varStr);
        String result = "";
        switch (unit) {
            case 0:
                result = "English";
                break;
            case 1:
                result = "Metric";
                break;
            default:
                result = UNKNOWN;
                break;
        }
        return result;
    }

    public String getDrawingUnit(DxfDocument doc) {
        String varStr = doc.headerSection.variables.get("$INSUNITS").value.toString();
        int unit = Integer.parseInt(varStr);
        String result = "";
        switch (unit) {
            case 0:
                result = "Unitless";
                break;
            case 1:
                result = "Inches";
                break;
            case 2:
                result = "Feet";
                break;
            case 3:
                result = "Miles";
                break;
            case 4:
                result = "Millimeters";
                break;
            case 5:
                result = "Centimeters";
                break;
            case 6:
                result = "Meters";
                break;
            case 7:
                result = "Kilometers";
                break;
            case 8:
                result = "Microinches";
                break;
            case 9:
                result = "Mils";
                break;
            case 10:
                result = "Yards";
                break;
            case 11:
                result = "Angstroms";
                break;
            case 12:
                result = "Nanometers";
                break;
            case 13:
                result = "Microns";
                break;
            case 14:
                result = "Decimeters";
                break;
            case 15:
                result = "Decameters";
                break;
            case 16:
                result = "Hectometers";
                break;
            case 17:
                result = "Gigameters";
                break;
            case 18:
                result = "Astronomical units";
                break;
            case 19:
                result = "Light years";
                break;
            case 20:
                result = "Parsecs";
                break;
            default:
                result = UNKNOWN;
                break;
        }
        return result;
    }

    public String getLinearFormat(DxfDocument doc) {
        String varStr = doc.headerSection.variables.get("$LUNITS").value.toString();
        int unit = Integer.parseInt(varStr);
        String result = "";
        switch (unit) {
            case 1:
                result = "Scientific";
                break;
            case 2:
                result = "Decimal";
                break;
            case 3:
                result = "Engineering";
                break;
            case 4:
                result = "Architectural";
                break;
            case 5:
                result = "Fractional";
                break;
            case 6:
                result = "Architectural Metric";
                break;
            case 7:
                result = "Fractional Metric";
                break;
            default:
                result = UNKNOWN;
                break;
        }
        return result;
    }

    public String getLinearPrecision(DxfDocument doc) {
        String fmtStr = doc.headerSection.variables.get("$LUNITS").value.toString();
        String precisionVarStr = doc.headerSection.variables.get("$LUPREC").value.toString();
        int precision = Integer.parseInt(precisionVarStr);
        String result = "";

        int format = Integer.parseInt(fmtStr);
        switch (format) {
            case 1:
                // Scientific Format
                result = "0." + createCharString('0', precision) + "E +01";
                break;
            case 2:
                //  Decimal Format
                result = "0." + createCharString('0', precision);
                break;
            case 3:
                // Engineering Format
                result = "0'-" + "0." + createCharString('0', precision) + "\"";
                break;
            case 4:
                // Architectural Format
                result = "0'-1/" + Math.pow(2, precision) + "\"";
                break;
            case 5:
                // Fractional Format
                result = "0 1/" + Math.pow(2, precision);
                break;
            case 6:
                // Architectural Metric Format
                result = "0." + createCharString('0', precision);
                break;
            case 7:
                // Fractional Metric Format
                result = "0 " + createCharString('0', precision);
                break;
            default:
                result = UNKNOWN;
                break;
        }
        return result;
    }

    protected static String createCharString(char c, int precision) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < precision; i++) {
            sb.append(c);
        }
        return sb.toString();
    }
}