package logicole.servers.equipment.datamodel;

public enum ELevelNameEnum {
    BELOW("BELOW"),
    AT("AT"),
    ABOVE("ABOVE");

    public final String displayText;

    ELevelNameEnum(String displayText) {
        this.displayText = displayText;
    }

    @Override
    public String toString() {
        return this.displayText;
    }
}
