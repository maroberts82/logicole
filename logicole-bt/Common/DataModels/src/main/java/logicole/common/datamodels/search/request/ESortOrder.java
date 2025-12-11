package logicole.common.datamodels.search.request;

public enum ESortOrder {
    ASC("asc"),
    DESC("desc");

    public final String displayText;

    ESortOrder(String displayText) {
        this.displayText = displayText;
    }

    @Override
    public String toString() {
        return this.displayText;
    }
}
