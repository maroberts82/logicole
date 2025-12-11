package logicole.common.crossservice.sync;

public enum EDataReferenceEventType {
    UPDATE("Update"),
    DELETE("Delete");

    public final String displayText;

    EDataReferenceEventType(String displayText) {
        this.displayText = displayText;
    }
}
