package logicole.servers.abi.business.barcodes;

public class LengthDataType {
    private final int minLength;
    private final int length;
    private final EElementDataType dataType;

    public LengthDataType(int length, EElementDataType dataType) {
        this.minLength = 1;
        this.length = length;
        this.dataType = dataType;
    }

    public LengthDataType(int minLength, int length, EElementDataType dataType) {
        this.minLength = minLength;
        this.length = length;
        this.dataType = dataType;
    }

    public int getLength() {
        return length;
    }

    public EElementDataType getDataType() {
        return dataType;
    }

    public int getMinLength() {
        return minLength;
    }
}
