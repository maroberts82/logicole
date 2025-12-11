package logicole.servers.abi.business.barcodes;

public class FixedLengthElementsLookup extends ElementsLookup {
    public FixedLengthElementsLookup() {
        super();
        elements.put("00", new LengthDataType(20, 20, EElementDataType.NUMERIC_DIGIT));
        elements.put("01", new LengthDataType(14, 14, EElementDataType.NUMERIC_DIGIT));
        elements.put("02", new LengthDataType(14, 14, EElementDataType.NUMERIC_DIGIT));
        elements.put("11", new LengthDataType(6, 6, EElementDataType.NUMERIC_DIGIT));
        elements.put("12", new LengthDataType(6, 6, EElementDataType.NUMERIC_DIGIT));
        elements.put("13", new LengthDataType(6, 6, EElementDataType.NUMERIC_DIGIT));
        elements.put("15", new LengthDataType(6, 6, EElementDataType.NUMERIC_DIGIT));
        elements.put("16", new LengthDataType(6, 6, EElementDataType.NUMERIC_DIGIT));
        elements.put("17", new LengthDataType(6, 6, EElementDataType.NUMERIC_DIGIT));
        elements.put("20", new LengthDataType(2, 2, EElementDataType.NUMERIC_DIGIT));
        elements.put("31", new LengthDataType(8, 8, EElementDataType.NUMERIC_DIGIT));
        elements.put("32", new LengthDataType(8, 8, EElementDataType.NUMERIC_DIGIT));
        elements.put("33", new LengthDataType(8, 8, EElementDataType.NUMERIC_DIGIT));
        elements.put("34", new LengthDataType(8, 8, EElementDataType.NUMERIC_DIGIT));
        elements.put("35", new LengthDataType(8, 8, EElementDataType.NUMERIC_DIGIT));
        elements.put("36", new LengthDataType(8, 8, EElementDataType.NUMERIC_DIGIT));
        elements.put("41", new LengthDataType(14, 14, EElementDataType.NUMERIC_DIGIT));
        elements.put("03", new LengthDataType(14, 14, EElementDataType.GS1_CHARACTER));
        elements.put("04", new LengthDataType(16, 16, EElementDataType.GS1_CHARACTER));
        elements.put("14", new LengthDataType(6, 6, EElementDataType.GS1_CHARACTER));
        elements.put("19", new LengthDataType(6, 6, EElementDataType.GS1_CHARACTER));
    }
}
