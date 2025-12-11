package logicole.common.datamodels.communications.realpropertywrapper;

public enum ERealPropertyAction {
    CREATE("Create", "CREATE"),
    UPDATE("Update", "UPDATE"),
    DELETE("Delete", "DELETE"),
    NONE("None", "NONE");

    public final String displayText;
    public final String dmlssValue;

    ERealPropertyAction(String displayText, String dmlssValue) {
        this.displayText = displayText;
        this.dmlssValue = dmlssValue;
    }

    @Override
    public String toString() {
        return this.displayText;
    }
}
