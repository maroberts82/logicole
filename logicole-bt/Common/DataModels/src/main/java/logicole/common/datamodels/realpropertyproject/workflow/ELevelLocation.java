package logicole.common.datamodels.realpropertyproject.workflow;

public enum ELevelLocation {
    BELOW("BELOW"),
    AT("AT"),
    ABOVE("ABOVE");

    public final String displayText;

    ELevelLocation(String displayText) {
        this.displayText = displayText;
    }

    @Override
    public String toString() {
        return this.displayText;
    }
}
