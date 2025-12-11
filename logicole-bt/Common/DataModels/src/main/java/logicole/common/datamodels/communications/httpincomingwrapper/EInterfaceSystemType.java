package logicole.common.datamodels.communications.httpincomingwrapper;

public enum EInterfaceSystemType {
    ECAT("ECAT", "ECAT"),
    EDI("EDI", "EDI"),
    GFEBS("GFEBS", "GFEBS"),
    NERP("NERP", "NERP"),
    SABRS("SABRS", "SABRS"),
    VA_HC("VA HC", "VA HC"),
    REACHBACK("REACHBACK", "REACHBACK");

    private final String displayText;
    public final String legacyValue;

    EInterfaceSystemType(String displayText, String legacyValue) {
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

