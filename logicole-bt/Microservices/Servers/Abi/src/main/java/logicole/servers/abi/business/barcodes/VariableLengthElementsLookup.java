package logicole.servers.abi.business.barcodes;

public class VariableLengthElementsLookup extends ElementsLookup {

    public VariableLengthElementsLookup() {
        super();
        elements.put("10", new LengthDataType(20, EElementDataType.GS1_CHARACTER));
        elements.put("21", new LengthDataType(20, EElementDataType.GS1_CHARACTER));
        elements.put("30", new LengthDataType(8, EElementDataType.NUMERIC_DIGIT));
        elements.put("90", new LengthDataType(30, EElementDataType.GS1_CHARACTER));
        elements.put("91", new LengthDataType(30, EElementDataType.GS1_CHARACTER));
        elements.put("92", new LengthDataType(30, EElementDataType.GS1_CHARACTER));
        elements.put("93", new LengthDataType(30, EElementDataType.GS1_CHARACTER));
        elements.put("94", new LengthDataType(30, EElementDataType.GS1_CHARACTER));
        elements.put("95", new LengthDataType(30, EElementDataType.GS1_CHARACTER));
        elements.put("96", new LengthDataType(30, EElementDataType.GS1_CHARACTER));
        elements.put("97", new LengthDataType(30, EElementDataType.GS1_CHARACTER));
        elements.put("98", new LengthDataType(30, EElementDataType.GS1_CHARACTER));
        elements.put("99", new LengthDataType(30, EElementDataType.GS1_CHARACTER));
    }

    public int getMaxLengthForAppId(String appId) {
        return super.getLengthForAppId(appId);
    }
}
