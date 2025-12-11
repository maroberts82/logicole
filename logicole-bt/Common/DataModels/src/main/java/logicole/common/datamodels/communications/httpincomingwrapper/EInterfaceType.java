package logicole.common.datamodels.communications.httpincomingwrapper;

public enum EInterfaceType {
    EDI("EDI", "EDI"),
    XML("XML", "XML"),
    UDF("UDF", "UDF");

    private final String displayText;
    public final String legacyValue;

    EInterfaceType(String displayText, String legacyValue) {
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
}
